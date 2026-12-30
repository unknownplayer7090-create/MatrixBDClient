package me.matrixbd.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Live likes and chat, read with the official YouTube Data API and the user's own API key. */
final class YouTube {
    private static final String CODE_HASH = "a866c18171867b2eae4ae665a0993e215ac81951d0f2e461976654555932e543";
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private static final Pattern LINK = Pattern.compile("(?:v=|live/|youtu\\.be/|shorts/|^)([A-Za-z0-9_-]{11})(?:[?&#/]|$)");

    static volatile String likes = "-";
    static volatile String status = "Not connected";
    static volatile List<String> chat = List.of();
    private static volatile String chatId = "", pageToken = "";
    private static volatile long nextVideo, nextChat;
    private static volatile boolean busyVideo, busyChat;

    static boolean checkCode(String code) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(code.trim().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash).equals(CODE_HASH);
        } catch (Exception e) {
            return false;
        }
    }

    static String videoId(String text) {
        Matcher m = LINK.matcher(text.trim());
        return m.find() ? m.group(1) : "";
    }

    static void restart() {
        likes = "-";
        status = "Connecting...";
        chat = List.of();
        chatId = "";
        pageToken = "";
        nextVideo = nextChat = 0;
    }

    static void tick() {
        if (!Settings.youtubeUnlocked || !(Mod.YT_LIKES.on || Mod.YT_CHAT.on)) return;
        if (Settings.apiKey.isEmpty() || Settings.videoId.isEmpty()) {
            status = "Add API key and live link";
            return;
        }
        long now = System.currentTimeMillis();
        if (!busyVideo && now >= nextVideo) {
            busyVideo = true;
            nextVideo = now + 30_000;
            get("videos?part=statistics,liveStreamingDetails&id=" + Settings.videoId, YouTube::readVideo,
                    () -> busyVideo = false);
        }
        if (Mod.YT_CHAT.on && !chatId.isEmpty() && !busyChat && now >= nextChat) {
            busyChat = true;
            nextChat = now + 10_000; // slow on purpose: the free daily quota is small
            String page = pageToken.isEmpty() ? "" : "&pageToken=" + pageToken;
            get("liveChat/messages?part=snippet,authorDetails&liveChatId="
                    + URLEncoder.encode(chatId, StandardCharsets.UTF_8) + page, YouTube::readChat,
                    () -> busyChat = false);
        }
    }

    private static void get(String path, Consumer<JsonObject> reader, Runnable done) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://www.googleapis.com/youtube/v3/" + path))
                    .header("X-goog-api-key", Settings.apiKey).timeout(Duration.ofSeconds(10)).build();
            HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString()).whenComplete((response, error) -> {
                try {
                    if (error != null) {
                        status = "No connection";
                    } else if (response.statusCode() != 200) {
                        status = "YouTube error " + response.statusCode();
                        nextVideo = nextChat = System.currentTimeMillis() + 60_000;
                    } else {
                        reader.accept(JsonParser.parseString(response.body()).getAsJsonObject());
                    }
                } catch (Exception e) {
                    status = "Bad answer from YouTube";
                } finally {
                    done.run();
                }
            });
        } catch (Exception e) {
            status = "Check the API key";
            done.run();
        }
    }

    private static void readVideo(JsonObject json) {
        if (json.getAsJsonArray("items").isEmpty()) {
            status = "Video not found";
            return;
        }
        JsonObject video = json.getAsJsonArray("items").get(0).getAsJsonObject();
        JsonObject stats = video.getAsJsonObject("statistics");
        likes = stats.has("likeCount") ? stats.get("likeCount").getAsString() : "hidden";
        JsonObject live = video.getAsJsonObject("liveStreamingDetails");
        chatId = live != null && live.has("activeLiveChatId") ? live.get("activeLiveChatId").getAsString() : "";
        status = chatId.isEmpty() ? "Connected (no live chat now)" : "Connected";
    }

    private static void readChat(JsonObject json) {
        List<String> lines = new ArrayList<>(chat);
        for (JsonElement element : json.getAsJsonArray("items")) {
            JsonObject item = element.getAsJsonObject();
            JsonObject snippet = item.getAsJsonObject("snippet");
            if (!snippet.has("displayMessage")) continue;
            String name = item.getAsJsonObject("authorDetails").get("displayName").getAsString();
            lines.add((name + ": " + snippet.get("displayMessage").getAsString()).replace("\u00A7", ""));
        }
        chat = List.copyOf(lines.subList(Math.max(0, lines.size() - 8), lines.size()));
        if (json.has("nextPageToken")) pageToken = json.get("nextPageToken").getAsString();
    }
}
