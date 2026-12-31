package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Replaces the normal crosshair while the mod is on. */
final class Crosshair {
    static final String[] STYLES = {"Cross", "Dot", "Gap cross", "Square"};

    static void draw(GuiGraphicsExtractor g) {
        int x = g.guiWidth() / 2;
        int y = g.guiHeight() / 2;
        int s = Math.max(2, Math.round(5 * Mod.CROSSHAIR.scale));
        int c = Mod.CROSSHAIR.accent();
        switch (Settings.crosshair) {
            case 0 -> {
                g.fill(x - s, y, x + s + 1, y + 1, c);
                g.fill(x, y - s, x + 1, y + s + 1, c);
            }
            case 1 -> g.fill(x - s / 3, y - s / 3, x + s / 3 + 1, y + s / 3 + 1, c);
            case 2 -> {
                g.fill(x - s - 2, y, x - 2, y + 1, c);
                g.fill(x + 3, y, x + s + 3, y + 1, c);
                g.fill(x, y - s - 2, x + 1, y - 2, c);
                g.fill(x, y + 3, x + 1, y + s + 3, c);
            }
            default -> {
                g.fill(x - s, y - s, x + s + 1, y - s + 1, c);
                g.fill(x - s, y + s, x + s + 1, y + s + 1, c);
                g.fill(x - s, y - s, x - s + 1, y + s + 1, c);
                g.fill(x + s, y - s, x + s + 1, y + s + 1, c);
            }
        }
    }
}
