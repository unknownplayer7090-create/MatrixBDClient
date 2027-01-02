package me.matrixbd.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Looks at the version in the public GitHub project once per game start. Nothing is downloaded. */
final class UpdateCheck {
    static final String CURRENT = "1.15.0";
    static volatile String newer = "";

    static void start() {
        HttpRequest request = HttpRequest.newBuilder(URI.create(
                "https://raw.githubusercontent.com/unknownplayer7090-create/MatrixBDClient/main/build.gradle")).build();
        HttpClient.newHttpClient().sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
            if (response.statusCode() != 200) return;
            Matcher m = Pattern.compile("version = '(\\d+)\\.(\\d+)\\.(\\d+)'").matcher(response.body());
            if (!m.find()) return;
            String[] mine = CURRENT.split("\\.");
            for (int i = 0; i < 3; i++) {
                int difference = Integer.parseInt(m.group(i + 1)) - Integer.parseInt(mine[i]);
                if (difference > 0) newer = m.group(1) + "." + m.group(2) + "." + m.group(3);
                if (difference != 0) return;
            }
        });
    }
}
