package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.HashMap;
import java.util.Map;

/** Shared menu animations: opening zoom, particles, light beams and smooth hover values. */
final class Fx {
    private static final Map<Long, float[]> STATES = new HashMap<>();
    private static final Map<Long, Long> TIMES = new HashMap<>();

    /** Moves a remembered value towards the target, at the same speed on every FPS. */
    static float smooth(long key, float target) {
        long now = System.currentTimeMillis();
        long before = TIMES.getOrDefault(key, 0L);
        TIMES.put(key, now);
        float[] value = STATES.computeIfAbsent(key, k -> new float[]{target});
        // a value that was not drawn for a while starts at its target
        if (now - before > 250) value[0] = target;
        else value[0] += (target - value[0]) * Math.min(1f, (now - before) / 70f);
        return value[0];
    }

    /** Call first in a screen, and call end() last. */
    static void begin(GuiGraphicsExtractor g, int width, int height, long opened) {
        long now = System.currentTimeMillis();
        int rgb = Settings.accent() & 0xFFFFFF;

        // floating particles with short tails
        for (int i = 0; i < 55; i++) {
            int x = (i * 127 + 19) % Math.max(1, width);
            int y = height - (int) ((now / (18 + i % 6 * 8) + i * 61L) % (height + 20));
            g.fill(x, y, x + 2, y + 2, 0xB0000000 | rgb);
            g.fill(x, y + 2, x + 1, y + 8, 0x40000000 | rgb);
        }
        // two soft beams that cross the screen
        for (int beam = 0; beam < 2; beam++) {
            int x = (int) ((now / (6 + beam * 3)) % (width + 200)) - 100;
            if (beam == 1) x = width - x;
            for (int y = 0; y < height; y += 4) g.fill(x + y / 3, y, x + y / 3 + 14, y + 4, 0x14000000 | rgb);
        }

        float t = Math.min(1f, (now - opened) / 350f);
        float back = t - 1;
        float pop = 1 + 2.4f * back * back * back + 1.4f * back * back; // overshoots a little
        float scale = 0.7f + 0.3f * pop;
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f + (1 - pop) * 40);
        g.pose().scale(scale, scale);
        g.pose().translate(-width / 2f, -height / 2f);
    }

    static void end(GuiGraphicsExtractor g) {
        g.pose().popMatrix();
    }
}
