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
        boolean hover = in(mx, my, x, y, w, h);
        round(g, x, y, w, h, hover ? 0xE02A2A3C : 0xB0141420);
        if (hover) g.fill(x + 6, y + h - 1, x + w - 6, y + h, Settings.accent());
        centered(g, font, label, x + w / 2, y + (h - 8) / 2, WHITE);
    }

    static void toggle(GuiGraphicsExtractor g, int x, int y, boolean on) {
        round(g, x, y, 20, 10, on ? Settings.accent() : 0xFF45454F);
        round(g, on ? x + 11 : x + 1, y + 1, 8, 8, WHITE);
    }
}
