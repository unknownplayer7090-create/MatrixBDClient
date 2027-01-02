package me.matrixbd.client;

import java.util.Properties;

final class Settings {
    static final String[] COLOR_NAMES = {"Cyan", "Purple", "Red", "Gold", "Green"};
    private static final int[] COLORS = {0xFF00E5FF, 0xFFB050FF, 0xFFFF3050, 0xFFFFC928, 0xFF40E080};

    static boolean titleScreen = true;
    static boolean rainbowTitle = true;
    static int menuDim = 40;       // percent
    static int hudOpacity = 60;    // percent
    static int color = 0;
    static int cosmetic = 0;
    static int crosshair = 0;
    static boolean customFont = true;
    static boolean seenGuide = false;
    static boolean textShadow = true;
    static final String[] presets = {"", "", ""};
    static final java.util.Properties serverPresets = new java.util.Properties();
    static boolean youtubeUnlocked = false;
    static String apiKey = "";
    static String videoId = "";
    static int likeGoal = 100;
    static final String[] THEMES = {"Dark", "Midnight", "Purple", "Forest", "Crimson"};
    private static final int[] PANELS = {0xF0121219, 0xF00C1430, 0xF01C0E30, 0xF00C2018, 0xF02A0C12};
    static int theme = 0, cosmeticSpeed = 1, cosmeticSize = 100;
    static long blocksMined, stoneMined, woodMined;
    static final int[] macroKeys = {0, 0};
    static final String[] macroCommands = {"", ""};

    static int panel() {
        return PANELS[theme];
    }

    private static long total(Properties p, String key) {
        try {
            return Long.parseLong(p.getProperty(key, "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    static int menuKey = 344;  // Right Shift
    static int zoomKey = 67;   // C
    static int freelookKey = 86; // V

    static int colorAt(int index) {
        return COLORS[index];
    }

    static int accent() {
        return COLORS[color];
    }

    static int hudBackground() {
        return ((hudOpacity * 255 / 100) << 24) | 0x101020;
    }

    static void reset() {
        titleScreen = true;
        rainbowTitle = true;
        menuDim = 40;
        hudOpacity = 60;
        color = 0;
        menuKey = 344;
        zoomKey = 67;
        freelookKey = 86;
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
        menuDim = number(p, "menuDim", menuDim, 100);
        hudOpacity = number(p, "hudOpacity", hudOpacity, 100);
        color = number(p, "color", color, COLORS.length - 1);
        cosmetic = number(p, "cosmetic", 0, 20);
        crosshair = number(p, "crosshair", 0, 3);
        seenGuide = Boolean.parseBoolean(p.getProperty("seenGuide", "false"));
        textShadow = Boolean.parseBoolean(p.getProperty("textShadow", "true"));
        customFont = Boolean.parseBoolean(p.getProperty("customFont", "true"));
        for (int i = 0; i < 3; i++) presets[i] = p.getProperty("preset" + i, "");
        for (String key : p.stringPropertyNames()) {
            if (key.startsWith("server.")) serverPresets.setProperty(key.substring(7), p.getProperty(key));
        }
        youtubeUnlocked = Boolean.parseBoolean(p.getProperty("youtubeUnlocked", "false"));
        apiKey = p.getProperty("apiKey", "");
        videoId = p.getProperty("videoId", "");
        likeGoal = number(p, "likeGoal", 100, 100000);
        theme = number(p, "theme", 0, PANELS.length - 1);
        cosmeticSpeed = Math.max(1, number(p, "cosmeticSpeed", 1, 3));
        cosmeticSize = Math.max(50, number(p, "cosmeticSize", 100, 150));
        blocksMined = total(p, "blocksMined");
        stoneMined = total(p, "stoneMined");
        woodMined = total(p, "woodMined");
        for (int i = 0; i < 2; i++) {
            macroKeys[i] = number(p, "macroKey" + i, 0, 348);
            macroCommands[i] = p.getProperty("macro" + i, "");
        }
        menuKey = number(p, "menuKey", menuKey, 348);
        zoomKey = number(p, "zoomKey", zoomKey, 348);
        freelookKey = number(p, "freelookKey", freelookKey, 348);
    }

    static void write(Properties p) {
        p.setProperty("titleScreen", String.valueOf(titleScreen));
        p.setProperty("rainbowTitle", String.valueOf(rainbowTitle));
        p.setProperty("menuDim", String.valueOf(menuDim));
        p.setProperty("hudOpacity", String.valueOf(hudOpacity));
        p.setProperty("color", String.valueOf(color));
        p.setProperty("cosmetic", String.valueOf(cosmetic));
        p.setProperty("crosshair", String.valueOf(crosshair));
        p.setProperty("seenGuide", String.valueOf(seenGuide));
        p.setProperty("textShadow", String.valueOf(textShadow));
        p.setProperty("customFont", String.valueOf(customFont));
        for (int i = 0; i < 3; i++) p.setProperty("preset" + i, presets[i]);
        for (String ip : serverPresets.stringPropertyNames()) p.setProperty("server." + ip, serverPresets.getProperty(ip));
        p.setProperty("youtubeUnlocked", String.valueOf(youtubeUnlocked));
        p.setProperty("apiKey", apiKey);
        p.setProperty("videoId", videoId);
        p.setProperty("likeGoal", String.valueOf(likeGoal));
        p.setProperty("theme", String.valueOf(theme));
        p.setProperty("cosmeticSpeed", String.valueOf(cosmeticSpeed));
        p.setProperty("cosmeticSize", String.valueOf(cosmeticSize));
        p.setProperty("blocksMined", String.valueOf(blocksMined));
        p.setProperty("stoneMined", String.valueOf(stoneMined));
        p.setProperty("woodMined", String.valueOf(woodMined));
        for (int i = 0; i < 2; i++) {
            p.setProperty("macroKey" + i, String.valueOf(macroKeys[i]));
            p.setProperty("macro" + i, macroCommands[i]);
        }
        p.setProperty("menuKey", String.valueOf(menuKey));
        p.setProperty("zoomKey", String.valueOf(zoomKey));
        p.setProperty("freelookKey", String.valueOf(freelookKey));
    }
}
