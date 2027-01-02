package me.matrixbd.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** Saved places. Each server or world, and each dimension, has its own list. */
final class Waypoints {
    record Point(String name, int x, int y, int z, int color) {
        int distance(Minecraft mc) {
            return (int) Math.sqrt(Math.pow(mc.player.getX() - x, 2) + Math.pow(mc.player.getZ() - z, 2));
        }
    }

    static final int MAX = 5; // your own points; the death point is extra
    private static final Properties DATA = new Properties();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("matrixbdclient-waypoints.properties");
    }

    static void load() {
        if (!Files.exists(file())) return;
        try (Reader r = Files.newBufferedReader(file())) {
            DATA.load(r);
        } catch (Exception e) {
            System.err.println("Matrix BD Client: could not load waypoints: " + e);
        }
    }

    private static String place(Minecraft mc) {
        String world = mc.getCurrentServer() != null ? mc.getCurrentServer().ip
                : mc.getSingleplayerServer() != null ? mc.getSingleplayerServer().getWorldData().getLevelName()
                : "unknown";
        return world + "|" + mc.level.dimension().identifier().getPath();
    }

    static List<Point> list(Minecraft mc) {
        List<Point> points = new ArrayList<>();
        for (String line : DATA.getProperty(place(mc), "").split(";")) {
            String[] p = line.split(",");
            if (p.length != 4 && p.length != 5) continue;
            try {
                points.add(new Point(p[0], Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]),
                        p.length == 5 ? Math.max(0, Math.min(4, Integer.parseInt(p[4]))) : 0));
            } catch (NumberFormatException ignored) {
                // a damaged entry is skipped
            }
        }
        return points;
    }

    // Keeps only the latest death, in red
    static void addDeath(Minecraft mc) {
        List<Point> points = list(mc);
        points.removeIf(p -> p.name().equals("Death"));
        points.add(new Point("Death", mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ(), 2));
        save(mc, points);
    }

    static void save(Minecraft mc, List<Point> points) {
        StringBuilder text = new StringBuilder();
        for (Point p : points) {
            text.append(p.name()).append(',').append(p.x()).append(',').append(p.y()).append(',').append(p.z()).append(',')
                    .append(p.color()).append(';');
        }
        DATA.setProperty(place(mc), text.toString());
        try (Writer w = Files.newBufferedWriter(file())) {
            DATA.store(w, "Matrix BD Client waypoints");
        } catch (Exception e) {
            System.err.println("Matrix BD Client: could not save waypoints: " + e);
        }
    }
}
