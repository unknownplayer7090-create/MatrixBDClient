package me.matrixbd.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public enum Mod {
    FPS("FPS Display", true),
    PING("Ping Display", true),
    CPS("CPS Counter", true),
    COORDINATES("Coordinates", true),
    DIRECTION("Direction", true),
    KEYSTROKES("Keystrokes", true),
    ARMOR("Armor Display", true),
    AUTO_SPRINT("Auto Sprint", false),
    CLOCK("Clock", false),
    MEMORY("RAM Usage", false);

    final String label;
    boolean on;

    Mod(String label, boolean on) {
        this.label = label;
        this.on = on;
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
            for (Mod m : values()) m.on = Boolean.parseBoolean(p.getProperty(m.name(), String.valueOf(m.on)));
        } catch (IOException e) {
            System.err.println("Matrix BD Client: could not load settings: " + e);
        }
    }

    static void save() {
        Properties p = new Properties();
        Settings.write(p);
        for (Mod m : values()) p.setProperty(m.name(), String.valueOf(m.on));
        try (Writer w = Files.newBufferedWriter(file())) {
            p.store(w, "Matrix BD Client");
        } catch (IOException e) {
            System.err.println("Matrix BD Client: could not save settings: " + e);
        }
    }
}
