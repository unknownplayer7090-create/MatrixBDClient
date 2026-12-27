package me.matrixbd.client;

import java.util.Properties;

final class Settings {
    static final String[] COLOR_NAMES = {"Cyan", "Purple", "Red", "Gold", "Green"};
    private static final int[] COLORS = {0xFF00E5FF, 0xFFB050FF, 0xFFFF3050, 0xFFFFC928, 0xFF40E080};

    static boolean titleScreen = true;
    static boolean rainbowTitle = true;
    static boolean showName = true;
    static int menuDim = 40;       // percent
    static int hudOpacity = 60;    // percent
    static int color = 0;
    static int hudX = 0;
    static int hudY = 0;

    static int accent() {
        return COLORS[color];
    }

    static int hudBackground() {
        return ((hudOpacity * 255 / 100) << 24) | 0x101020;
    }

    static void reset() {
        titleScreen = true;
        rainbowTitle = true;
        showName = true;
        menuDim = 40;
        hudOpacity = 60;
        color = 0;
        hudX = 0;
        hudY = 0;
    }

    private static int number(Properties p, String key, int fallback, int max) {
        try {
            return Math.max(0, Math.min(max, Integer.parseInt(p.getProperty(key))));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    static void read(Properties p) {
        titleScreen = Boolean.parseBoolean(p.getProperty("titleScreen", "true"));
        rainbowTitle = Boolean.parseBoolean(p.getProperty("rainbowTitle", "true"));
        showName = Boolean.parseBoolean(p.getProperty("showName", "true"));
        menuDim = number(p, "menuDim", menuDim, 100);
        hudOpacity = number(p, "hudOpacity", hudOpacity, 100);
        color = number(p, "color", color, COLORS.length - 1);
        hudX = number(p, "hudX", 0, 10000);
        hudY = number(p, "hudY", 0, 10000);
    }

    static void write(Properties p) {
        p.setProperty("titleScreen", String.valueOf(titleScreen));
        p.setProperty("rainbowTitle", String.valueOf(rainbowTitle));
        p.setProperty("showName", String.valueOf(showName));
        p.setProperty("menuDim", String.valueOf(menuDim));
        p.setProperty("hudOpacity", String.valueOf(hudOpacity));
        p.setProperty("color", String.valueOf(color));
        p.setProperty("hudX", String.valueOf(hudX));
        p.setProperty("hudY", String.valueOf(hudY));
    }
}
