package me.matrixbd.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayDeque;

/** Stopwatch, timer, chat history, popups, Auto GG and death counter. */
final class Tools {
    static final ArrayDeque<String> CHAT = new ArrayDeque<>();
    static int deaths;
    private static long watchStart, watchSaved, timerEnd, lastGg, popupTime;
    private static String popup = "";
    private static final boolean[] wasOn = new boolean[Mod.values().length];
    private static boolean ready;

    static void toggleWatch() {
        if (watchStart == 0) watchStart = System.currentTimeMillis();
        else {
            watchSaved += System.currentTimeMillis() - watchStart;
            watchStart = 0;
        }
    }

    static void reset() {
        watchStart = watchSaved = timerEnd = 0;
    }

    static void addMinute() {
        timerEnd = Math.max(timerEnd, System.currentTimeMillis()) + 60_000;
    }

    static String clock(long millis) {
        return String.format("%d:%02d", millis / 60000, millis / 1000 % 60);
    }

    static String stopwatch() {
        return clock(watchSaved + (watchStart == 0 ? 0 : System.currentTimeMillis() - watchStart));
    }

    static String timer() {
        return clock(Math.max(0, timerEnd - System.currentTimeMillis()));
    }

    static void popup(String text) {
        popup = text;
        popupTime = System.currentTimeMillis();
    }

    static void message(String text) {
        CHAT.addFirst(text);
        while (CHAT.size() > 200) CHAT.removeLast();

        // Auto GG: off by default, at most once every 30 seconds
        Minecraft mc = Minecraft.getInstance();
        String lower = text.toLowerCase();
        if (Mod.AUTO_GG.on && mc.player != null && System.currentTimeMillis() - lastGg > 30_000
                && (lower.contains("victory") || lower.contains("game over") || lower.contains("wins the game"))) {
            lastGg = System.currentTimeMillis();
            mc.player.connection.sendChat("gg");
        }
    }

    static void tick() {
        for (Mod m : Mod.values()) {
            if (ready && m.on != wasOn[m.ordinal()] && Mod.POPUPS.on) popup(m.label + (m.on ? " enabled" : " disabled"));
            wasOn[m.ordinal()] = m.on;
        }
        ready = true;
        if (timerEnd != 0 && System.currentTimeMillis() >= timerEnd) {
            timerEnd = 0;
            popup("Timer finished!");
        }
    }

    // Slides in from the right, waits, and slides out again
    static void drawPopup(GuiGraphicsExtractor g, Minecraft mc) {
        long age = System.currentTimeMillis() - popupTime;
        if (age > 2500) return;
        float out = age < 250 ? 1 - age / 250f : age > 2200 ? (age - 2200) / 300f : 0;
        int w = mc.font.width(popup) + 20;
        int x = g.guiWidth() - w - 6 + Math.round(out * out * (w + 10));
        int y = g.guiHeight() - 54;
        Ui.round(g, x, y, w, 20, 0xE8121219);
        g.fill(x + 2, y + 18, x + 2 + (int) ((w - 4) * (1 - age / 2500f)), y + 19, Settings.accent());
        g.text(mc.font, popup, x + 10, y + 6, Ui.WHITE);
    }
}
