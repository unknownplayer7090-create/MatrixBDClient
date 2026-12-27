package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class ModMenuScreen extends Screen {
    private static final int W = 400;
    private static final int H = 230;
    private static final int SIDE = 62;
    private static final String[] NAMES = {"Matrix BD title screen", "Rainbow title", "Show client name",
            "Menu dim", "HUD background", "Accent color"};
    private static final String[] INFO = {"Use our own main menu", "Moving colors on the client name",
            "Client name at the top of the HUD", "Darkness behind this menu", "Darkness of the HUD boxes",
            "Click to change"};

    private boolean settingsPage;
    private int dragging = -1;

    public ModMenuScreen(boolean settings) {
        super(Component.literal("Matrix BD Client"));
        settingsPage = settings;
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return (height - H) / 2;
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private int cardX(int i) {
        return left() + SIDE + 8 + (i % 2) * 165;
    }

    private int cardY(int i) {
        return top() + 34 + (i / 2) * 38;
    }

    private int rowY(int i) {
        return top() + 36 + i * 31;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int x = left();
        int y = top();
        int accent = Settings.accent();
        g.fill(0, 0, width, height, (Settings.menuDim * 255 / 100) << 24);

        // Sidebar
        g.fill(x, y, x + SIDE - 4, y + H, 0xE80C0C14);
        g.text(font, "MBD", x + 20, y + 10, accent);
        tab(g, mouseX, mouseY, y + 30, "Mods", !settingsPage);
        tab(g, mouseX, mouseY, y + 52, "Settings", settingsPage);
        tab(g, mouseX, mouseY, y + H - 24, "Close", false);

        // Main panel
        g.fill(x + SIDE, y, x + W, y + H, 0xE0101018);
        g.text(font, settingsPage ? "General" : "Mods", x + SIDE + 10, y + 12, 0xFFFFFFFF);

        if (settingsPage) {
            drawSettings(g, mouseX, mouseY);
        } else {
            for (Mod mod : Mod.values()) {
                int cx = cardX(mod.ordinal());
                int cy = cardY(mod.ordinal());
                boolean hover = in(mouseX, mouseY, cx, cy, 160, 32);
                g.fill(cx, cy, cx + 160, cy + 32, mod.on ? 0xFF2A2C40 : hover ? 0xFF222230 : 0xFF1A1A24);
                if (mod.on) g.fill(cx, cy, cx + 2, cy + 32, accent);
                g.text(font, mod.label, cx + 8, cy + 12, 0xFFFFFFFF);
                toggle(g, cx + 130, cy + 10, mod.on);
            }
        }
    }

    private void tab(GuiGraphicsExtractor g, int mouseX, int mouseY, int y, String label, boolean selected) {
        int x = left();
        boolean hover = in(mouseX, mouseY, x + 3, y, SIDE - 10, 18);
        if (selected || hover) g.fill(x + 3, y, x + SIDE - 7, y + 18, selected ? 0xFF2E3048 : 0xFF1E1E2C);
        g.text(font, label, x + 8, y + 5, selected ? Settings.accent() : 0xFFB0B0B8);
    }

    private void toggle(GuiGraphicsExtractor g, int x, int y, boolean on) {
        g.fill(x, y, x + 24, y + 12, on ? Settings.accent() : 0xFF50505C);
        int knob = on ? x + 13 : x + 1;
        g.fill(knob, y + 1, knob + 10, y + 11, 0xFFFFFFFF);
    }

    private void drawSettings(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int x = left() + SIDE + 10;
        int right = left() + W - 10;

        boolean hover = in(mouseX, mouseY, right - 40, top() + 8, 40, 16);
        g.fill(right - 40, top() + 8, right, top() + 24, hover ? 0xFF34344A : 0xFF222230);
        g.text(font, "Reset", right - 33, top() + 12, 0xFFFFFFFF);

        for (int i = 0; i < NAMES.length; i++) {
            int y = rowY(i);
            g.text(font, NAMES[i], x, y + 4, 0xFFFFFFFF);
            g.text(font, INFO[i], x, y + 16, 0xFF808088);
            g.fill(x, y + 28, right, y + 29, 0x30FFFFFF);
        }
        toggle(g, right - 24, rowY(0) + 8, Settings.titleScreen);
        toggle(g, right - 24, rowY(1) + 8, Settings.rainbowTitle);
        toggle(g, right - 24, rowY(2) + 8, Settings.showName);
        slider(g, rowY(3), Settings.menuDim);
        slider(g, rowY(4), Settings.hudOpacity);

        int y = rowY(5) + 6;
        g.fill(right - 60, y, right, y + 17, 0xFF222230);
        g.text(font, Settings.COLOR_NAMES[Settings.color], right - 54, y + 5, Settings.accent());
    }

    private int sliderX() {
        return left() + W - 120;
    }

    private void slider(GuiGraphicsExtractor g, int y, int value) {
        int x = sliderX();
        g.fill(x, y + 12, x + 80, y + 15, 0xFF50505C);
        g.fill(x, y + 12, x + value * 80 / 100, y + 15, Settings.accent());
        int knob = x + value * 80 / 100;
        g.fill(knob - 3, y + 9, knob + 3, y + 18, 0xFFFFFFFF);
        g.text(font, value + "%", x + 87, y + 10, 0xFFFFFFFF);
    }

    private void slide(double mouseX) {
        int value = (int) Math.round(Math.max(0, Math.min(100, (mouseX - sliderX()) * 100 / 80)));
        if (dragging == 3) Settings.menuDim = value;
        if (dragging == 4) Settings.hudOpacity = value;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        double mx = event.x();
        double my = event.y();
        int x = left();
        int y = top();
        int right = x + W - 10;

        if (in(mx, my, x + 3, y + 30, SIDE - 10, 18)) {
            settingsPage = false;
        } else if (in(mx, my, x + 3, y + 52, SIDE - 10, 18)) {
            settingsPage = true;
        } else if (in(mx, my, x + 3, y + H - 24, SIDE - 10, 18)) {
            onClose();
        } else if (!settingsPage) {
            for (Mod mod : Mod.values()) {
                if (in(mx, my, cardX(mod.ordinal()), cardY(mod.ordinal()), 160, 32)) mod.on = !mod.on;
            }
        } else if (in(mx, my, right - 40, y + 8, 40, 16)) {
            Settings.reset();
        } else if (in(mx, my, right - 24, rowY(0) + 8, 24, 12)) {
            Settings.titleScreen = !Settings.titleScreen;
        } else if (in(mx, my, right - 24, rowY(1) + 8, 24, 12)) {
            Settings.rainbowTitle = !Settings.rainbowTitle;
        } else if (in(mx, my, right - 24, rowY(2) + 8, 24, 12)) {
            Settings.showName = !Settings.showName;
        } else if (in(mx, my, sliderX() - 3, rowY(3) + 6, 86, 16)) {
            dragging = 3;
            slide(mx);
        } else if (in(mx, my, sliderX() - 3, rowY(4) + 6, 86, 16)) {
            dragging = 4;
            slide(mx);
        } else if (in(mx, my, right - 60, rowY(5) + 6, 60, 17)) {
            Settings.color = (Settings.color + 1) % Settings.COLOR_NAMES.length;
        }
        Mod.save();
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging < 0) return super.mouseDragged(event, dragX, dragY);
        slide(event.x());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = -1;
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void removed() {
        Mod.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
