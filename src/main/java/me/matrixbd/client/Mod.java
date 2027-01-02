package me.matrixbd.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Every feature. hud = it has a box on screen that can be moved. */
public enum Mod {
    FPS("FPS", "HUD", true, 4, 24),
    PING("Ping", "HUD", true, 4, 38),
    CPS("CPS", "Combat", true, 4, 52),
    COORDS("Coordinates", "HUD", true, 4, 66),
    DIRECTION("Direction", "HUD", true, 4, 80),
    CLOCK("Clock", "Utility", false, 4, 94),
    RAM("RAM Usage", "Utility", false, 4, 108),
    KEYS("Keystrokes", "Combat", true, 4, 124),
    ARMOR("Armor Status", "Combat", true, 10000, 60),
    EFFECTS("Potion Effects", "Combat", false, 10000, 160),
    HEALTH("Health", "Combat", false, 140, 4),
    FOOD("Food", "Combat", false, 140, 18),
    ARROWS("Arrow Count", "Combat", false, 140, 32),
    TOTEMS("Totem Count", "Combat", false, 140, 46),
    SPEED("Speed", "HUD", false, 140, 60),
    BIOME("Biome", "HUD", false, 140, 74),
    SERVER("Server IP", "Utility", false, 140, 88),
    SESSION("Play Time", "Utility", false, 140, 102),
    SPRINT("Auto Sprint", "Utility", false),
    ZOOM("Zoom (hold key)", "Utility", true),
    FULLBRIGHT("Fullbright", "Utility", false),
    SHULKER("Shulker Show", "Utility", true),
    NETHER("Nether XZ", "World", false, 140, 116),
    CHUNK("Chunk", "World", false, 140, 130),
    ANGLE("Yaw / Pitch", "World", false, 140, 144),
    LIGHT("Light Level", "World", false, 140, 158),
    BLOCK("Looking At", "World", false, 140, 172),
    TARGET("Target", "Combat", false, 140, 186),
    DISTANCE("Target Distance", "Combat", false, 140, 200),
    TARGET_HP("Target Health", "Combat", false, 140, 214),
    XP("XP Level", "HUD", false, 260, 4),
    DEFENSE("Armor Points", "Combat", false, 260, 18),
    AIR("Air", "HUD", false, 260, 32),
    SATURATION("Saturation", "Combat", false, 260, 46),
    GAPPLES("Golden Apples", "Combat", false, 260, 60),
    PEARLS("Ender Pearls", "Combat", false, 260, 74),
    ROCKETS("Rockets", "Combat", false, 260, 88),
    HELD("Held Total", "Utility", false, 260, 102),
    SLOTS("Free Slots", "Utility", false, 260, 116),
    ONLINE("Players Online", "Utility", false, 260, 130),
    DATE("Date", "Utility", false, 260, 144),
    FALL("Fall Distance", "HUD", false, 260, 158),
    DOT("Center Dot", "HUD", false),
    CROSSHAIR("Crosshair", "HUD", false),
    NO_SCOREBOARD("Hide Scoreboard", "HUD", false),
    NO_FOG("No Fog", "World", false),
    WAYPOINTS("Waypoints", "World", false, 4, 215),
    DEATH_POINT("Death Point", "World", true),
    COMBO("Combo", "Combat", false, 140, 160),
    LOW_FOOD("Hunger Alert", "Combat", false),
    LOW_TOOL("Tool Alert", "Items", false),
    CHAT_TIME("Chat Time", "Utility", false),
    AUTO_GG("Auto GG", "Utility", false),
    POPUPS("Popups", "Utility", true),
    NO_BOSSBAR("Hide Boss Bar", "HUD", false),
    STOPWATCH("Stopwatch", "Utility", false, 140, 175),
    TIMER("Timer", "Utility", false, 140, 190),
    DEATHS("Deaths", "Utility", false, 140, 205),
    BLOCKS_MINED("Blocks Mined", "World", false, 260, 100),
    STONE_MINED("Stone Mined", "World", false, 260, 114),
    WOOD_MINED("Wood Mined", "World", false, 260, 128),
    TAB_BADGE("Tab Logo", "Utility", true),
    BREAK_REMINDER("Break Reminder", "Utility", false),
    FREELOOK("Freelook (hold key)", "Utility", false),
    SNEAK("Toggle Sneak", "Utility", false),
    LOW_ARMOR("Low Armor Alert", "Combat", false),
    YT_LIKES("Likes", "YouTube", false, 10000, 4),
    YT_CHAT("Live Chat", "YouTube", false, 10000, 90),
    YT_VIEWERS("Watching", "YouTube", false, 10000, 18),
    YT_SUBS("Subscribers", "YouTube", false, 10000, 32),
    YT_GOAL("Like Goal", "YouTube", false, 10000, 46),
    YT_UPTIME("Live For", "YouTube", false, 10000, 60),
    CRYSTALS("End Crystals", "Items", false, 380, 4),
    OBSIDIAN("Obsidian", "Items", false, 380, 18),
    COBWEBS("Cobwebs", "Items", false, 380, 32),
    XP_BOTTLES("XP Bottles", "Items", false, 380, 46),
    STEAK("Steak", "Items", false, 380, 60),
    SNOWBALLS("Snowballs", "Items", false, 380, 74),
    TORCHES("Torches", "Items", false, 380, 88),
    WATER("Water Buckets", "Items", false, 380, 102),
    HELD_NAME("Held Item", "Items", false, 380, 116),
    HELD_DUR("Durability", "Items", false, 380, 130),
    OFFHAND("Offhand", "Items", false, 200, 130),
    ELYTRA("Elytra", "Items", false, 200, 144),
    ENTITIES("Entities", "World", false, 200, 158),
    DIMENSION("Dimension", "World", false, 200, 172),
    SEA("Sea Level", "World", false, 200, 186),
    MAX_CPS("Best CPS", "Combat", false, 200, 200),
    TOP_SPEED("Top Speed", "HUD", false, 200, 214),
    SLOT("Hotbar Slot", "HUD", false, 200, 228),
    JAVA("Java", "Utility", false, 200, 242),
    RESOLUTION("Resolution", "Utility", false, 200, 256);

    final String label, category;
    final boolean hud, defaultOn;
    final int defaultX, defaultY;
    boolean on;
    int x, y;
    float scale = 1f;
    int color = -1; // -1 = theme color
    boolean background = true;
    int opacity = -1; // -1 = same as the HUD setting
    int key = 0; // 0 = no keybind

    Mod(String label, String category, boolean on, int x, int y) {
        this.label = label;
        this.category = category;
        this.defaultOn = this.on = on;
        this.hud = x >= 0;
        this.defaultX = this.x = x;
        this.defaultY = this.y = y;
    }

    Mod(String label, String category, boolean on) {
        this(label, category, on, -1, -1);
    }

    int accent() {
        return color < 0 ? Settings.accent() : Settings.colorAt(color);
    }

    void reset() {
        x = defaultX;
        y = defaultY;
        scale = 1f;
        color = -1;
        background = true;
        opacity = -1;
    }

    static void resetPositions() {
        for (Mod m : values()) {
            m.x = m.defaultX;
            m.y = m.defaultY;
            m.scale = 1f;
        }
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("matrixbdclient.properties");
    }

    static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) {
            p.load(r);
            Settings.read(p);
            for (Mod m : values()) {
                m.on = Boolean.parseBoolean(p.getProperty(m.name(), String.valueOf(m.on)));
                m.x = Integer.parseInt(p.getProperty(m.name() + ".x", String.valueOf(m.x)));
                m.y = Integer.parseInt(p.getProperty(m.name() + ".y", String.valueOf(m.y)));
                m.scale = Math.max(0.5f, Math.min(2f, Float.parseFloat(p.getProperty(m.name() + ".scale", "1"))));
                m.color = Math.max(-1, Math.min(4, Integer.parseInt(p.getProperty(m.name() + ".color", "-1"))));
                m.background = Boolean.parseBoolean(p.getProperty(m.name() + ".background", "true"));
                m.key = Integer.parseInt(p.getProperty(m.name() + ".key", "0"));
                m.opacity = Math.max(-1, Math.min(100, Integer.parseInt(p.getProperty(m.name() + ".opacity", "-1"))));
            }
        } catch (Exception e) {
            System.err.println("Matrix BD Client: could not load settings: " + e);
        }
    }

    static void save() {
        Properties p = new Properties();
        Settings.write(p);
        for (Mod m : values()) {
            p.setProperty(m.name(), String.valueOf(m.on));
            p.setProperty(m.name() + ".x", String.valueOf(m.x));
            p.setProperty(m.name() + ".y", String.valueOf(m.y));
            p.setProperty(m.name() + ".scale", String.valueOf(m.scale));
            p.setProperty(m.name() + ".color", String.valueOf(m.color));
            p.setProperty(m.name() + ".background", String.valueOf(m.background));
            p.setProperty(m.name() + ".key", String.valueOf(m.key));
            p.setProperty(m.name() + ".opacity", String.valueOf(m.opacity));
        }
        try (Writer w = Files.newBufferedWriter(file())) {
            p.store(w, "Matrix BD Client");
        } catch (Exception e) {
            System.err.println("Matrix BD Client: could not save settings: " + e);
        }
    }
}
