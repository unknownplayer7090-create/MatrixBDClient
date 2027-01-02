package me.matrixbd.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

final class Ui {
    static final int WHITE = 0xFFFFFFFF;
    static final int GREY = 0xFF9A9AA6;

    static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** Rectangle with soft corners. */
    static void round(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    private static final Style CUSTOM = Style.EMPTY.withFont(
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("matrixbdclient", "ui")));

    static Component label(String text) {
        return Settings.customFont ? Component.literal(text).withStyle(CUSTOM) : Component.literal(text);
    }

    static void centered(GuiGraphicsExtractor g, Font font, String text, int cx, int y, int color) {
        Component label = label(text);
        g.text(font, label, cx - font.width(label) / 2, y, color);
    }

    static void button(GuiGraphicsExtractor g, Font font, int x, int y, int w, int h, String label, double mx, double my) {
        float hover = Fx.smooth(((long) x << 32) ^ (y * 31L + w), in(mx, my, x, y, w, h) ? 1f : 0f);
        int grow = Math.round(hover * 3);
        int rgb = Settings.accent() & 0xFFFFFF;
        if (hover > 0.05f) round(g, x - grow - 1, y - 1, w + grow * 2 + 2, h + 2, ((int) (hover * 110) << 24) | rgb);
        round(g, x - grow, y, w + grow * 2, h, hover > 0.5f ? 0xF02A2A40 : 0xC0141420);
        // an underline grows from the middle and a shine runs across
        int half = Math.round((w / 2f - 6) * hover);
        g.fill(x + w / 2 - half, y + h - 1, x + w / 2 + half, y + h, 0xFF000000 | rgb);
        if (hover > 0.5f) {
            int shine = x + (int) ((System.currentTimeMillis() / 5) % (w + 40)) - 20;
            if (shine > x && shine < x + w - 8) g.fill(shine, y + 1, shine + 8, y + h - 2, 0x22FFFFFF);
        }
        centered(g, font, label, x + w / 2, y + (h - 8) / 2 - Math.round(hover), WHITE);
    }

    static void toggle(GuiGraphicsExtractor g, int x, int y, boolean on) {
        float t = Fx.smooth(((long) x << 40) ^ y, on ? 1f : 0f);
        round(g, x, y, 20, 10, on ? Settings.accent() : 0xFF45454F);
        round(g, x + 1 + Math.round(t * 10), y + 1, 8, 8, WHITE);
    }
}
