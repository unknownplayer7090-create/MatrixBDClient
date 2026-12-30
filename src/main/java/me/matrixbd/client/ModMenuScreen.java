package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.List;

public class ModMenuScreen extends Screen {
    private static final int W = 400;
    private static final int H = 230;
    private static final int SIDE = 62;
    private static final String[] NAMES = {"Matrix BD title screen", "Rainbow title", "Show client name",
            "Menu dim", "HUD background", "Accent color"};
    private static final String[] INFO = {"Use our own main menu", "Moving colors on the client name",
            "Client name at the top of the HUD", "Darkness behind this menu", "Darkness of the HUD boxes",
            "Click to change"};

    private static final String[] CATEGORIES = {"All", "HUD", "Combat", "Utility", "World"};
    private String category = "All";
    private int scroll;
    private boolean settingsPage;
    private int dragging = -1;
    private String search = "";
    private boolean searching;
    private final float[] knobs = new float[Mod.values().length];
    private final long opened = System.currentTimeMillis();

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

    private List<Mod> shown() {
        return Arrays.stream(Mod.values())
                .filter(m -> !m.category.equals("YouTube"))
                .filter(m -> category.equals("All") || m.category.equals(category))
                .filter(m -> m.label.toLowerCase().contains(search)).toList();
    }

    private int cardX(int i) {
        return left() + SIDE + 4 + (i % 3) * 111;
    }

    private int cardY(int i) {
        return top() + 52 + (i / 3 - scroll) * 43;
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
        float left = 1 - Math.min(1f, (System.currentTimeMillis() - opened) / 220f);
        g.pose().pushMatrix();
        g.pose().translate(0, left * left * left * 40);

        // Sidebar
        Ui.round(g, x, y, SIDE - 4, H, 0xF00C0C12);
        g.text(font, "MBD", x + 20, y + 10, accent);
        tab(g, mouseX, mouseY, y + 30, "Mods", !settingsPage);
        tab(g, mouseX, mouseY, y + 52, "Settings", settingsPage);
        tab(g, mouseX, mouseY, y + 74, "Edit", false);
        tab(g, mouseX, mouseY, y + 96, "Optimize", false);
        tab(g, mouseX, mouseY, y + 118, "Presets", false);
        tab(g, mouseX, mouseY, y + 140, "YouTube", false);
        tab(g, mouseX, mouseY, y + H - 24, "Close", false);

        // Main panel
        Ui.round(g, x + SIDE, y, W - SIDE, H, 0xEC121219);
        g.text(font, settingsPage ? "General" : "Mods", x + SIDE + 10, y + 12, 0xFFFFFFFF);

        if (!settingsPage) {
            // Clickable search box
            int bx = x + W - 124;
            Ui.round(g, bx, y + 7, 116, 16, searching ? 0xFF2E3048 : 0xFF1E1E2A);
            if (searching) g.fill(bx + 3, y + 22, bx + 113, y + 23, accent);
            String cursor = searching && System.currentTimeMillis() / 500 % 2 == 0 ? "_" : "";
            String shownText = search.isEmpty() && !searching ? "Search mods..." : search + cursor;
            g.text(font, shownText, bx + 6, y + 11, search.isEmpty() ? Ui.GREY : Ui.WHITE);
            if (!search.isEmpty()) g.text(font, "x", bx + 105, y + 11, Ui.GREY);
        }

        if (settingsPage) {
            drawSettings(g, mouseX, mouseY);
        } else {
            for (int c = 0; c < CATEGORIES.length; c++) {
                int cx = x + SIDE + 4 + c * 56;
                boolean selected = category.equals(CATEGORIES[c]);
                Ui.round(g, cx, y + 28, 52, 16, selected ? Settings.accent() : 0xFF22222E);
                Ui.centered(g, font, CATEGORIES[c], cx + 26, y + 32, selected ? 0xFF000000 : Ui.WHITE);
            }
            List<Mod> mods = shown();
            for (int i = scroll * 3; i < Math.min(mods.size(), scroll * 3 + 12); i++) {
                Mod mod = mods.get(i);
                int cx = cardX(i);
                int cy = cardY(i);
                boolean hover = Ui.in(mouseX, mouseY, cx, cy, 106, 39);
                Ui.round(g, cx, cy, 106, 39, hover ? 0xFF282836 : 0xFF1B1B25);
                g.text(font, mod.label, cx + 7, cy + 7, Ui.WHITE);
                g.text(font, mod.on ? "On" : "Off", cx + 7, cy + 24, mod.on ? Settings.accent() : Ui.GREY);
                // Settings button of this mod
                boolean gear = Ui.in(mouseX, mouseY, cx + 34, cy + 21, 40, 14);
                Ui.round(g, cx + 34, cy + 21, 40, 14, gear ? 0xFF3A3A50 : 0xFF262634);
                Ui.centered(g, font, "Edit", cx + 54, cy + 24, Ui.WHITE);
                // The switch knob slides towards its new position
                int k = mod.ordinal();
                float target = mod.on ? 1f : 0f;
                knobs[k] += (target - knobs[k]) * Math.min(1f, delta * 0.45f);
                Ui.round(g, cx + 80, cy + 23, 20, 10, mod.on ? accent : 0xFF45454F);
                Ui.round(g, cx + 81 + Math.round(knobs[k] * 10), cy + 24, 8, 8, Ui.WHITE);
            }
        }
        g.pose().popMatrix();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int max = Math.max(0, (shown().size() + 2) / 3 - 4);
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(scrollY)));
        return true;
    }

    private void tab(GuiGraphicsExtractor g, int mouseX, int mouseY, int y, String label, boolean selected) {
        int x = left();
        boolean hover = in(mouseX, mouseY, x + 3, y, SIDE - 10, 18);
        if (hover) x += 2;  // small slide on hover
        if (selected || hover) g.fill(x + 3, y, x + SIDE - 7, y + 18, selected ? 0xFF2E3048 : 0xFF1E1E2C);
        g.text(font, label, x + 8, y + 5, selected ? Settings.accent() : 0xFFB0B0B8);
    }

    private void drawSettings(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int x = left() + SIDE + 10;
        int right = left() + W - 10;

        boolean hover = in(mouseX, mouseY, right - 40, top() + 8, 40, 16);
        g.fill(right - 40, top() + 8, right, top() + 24, hover ? 0xFF34344A : 0xFF222230);
        g.text(font, "Reset", right - 33, top() + 12, 0xFFFFFFFF);

        Ui.button(g, font, right - 86, top() + 8, 40, 16, "Keys", mouseX, mouseY);

        for (int i = 0; i < NAMES.length; i++) {
            int y = rowY(i);
            g.text(font, NAMES[i], x, y + 4, 0xFFFFFFFF);
            g.text(font, INFO[i], x, y + 16, 0xFF808088);
            g.fill(x, y + 28, right, y + 29, 0x30FFFFFF);
        }
        Ui.toggle(g, right - 22, rowY(0) + 8, Settings.titleScreen);
        Ui.toggle(g, right - 22, rowY(1) + 8, Settings.rainbowTitle);
        Ui.toggle(g, right - 22, rowY(2) + 8, Mod.NAME.on);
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
        if (event.button() == 1 && !settingsPage) {
            List<Mod> mods = shown();
            for (int i = scroll * 3; i < Math.min(mods.size(), scroll * 3 + 12); i++) {
                if (in(event.x(), event.y(), cardX(i), cardY(i), 106, 39)) {
                    minecraft.gui.setScreen(new ModSettingsScreen(mods.get(i)));
                    return true;
                }
            }
        }
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        double mx = event.x();
        double my = event.y();
        int x = left();
        int y = top();
        int right = x + W - 10;

        searching = !settingsPage && in(mx, my, x + W - 124, y + 7, 116, 16);
        if (searching) {
            if (mx >= x + W - 24) search = "";
            category = "All";
            scroll = 0;
        }

        if (in(mx, my, x + 3, y + 30, SIDE - 10, 18)) {
            settingsPage = false;
        } else if (in(mx, my, x + 3, y + 52, SIDE - 10, 18)) {
            settingsPage = true;
        } else if (in(mx, my, x + 3, y + 74, SIDE - 10, 18)) {
            minecraft.gui.setScreen(new MoveHudScreen());
        } else if (in(mx, my, x + 3, y + 96, SIDE - 10, 18)) {
            minecraft.gui.setScreen(new OptimizeScreen());
        } else if (in(mx, my, x + 3, y + 118, SIDE - 10, 18)) {
            minecraft.gui.setScreen(new MoreScreen());
        } else if (in(mx, my, x + 3, y + 140, SIDE - 10, 18)) {
            minecraft.gui.setScreen(new YouTubeScreen());
        } else if (in(mx, my, x + 3, y + H - 24, SIDE - 10, 18)) {
            onClose();
        } else if (!settingsPage) {
            for (int c = 0; c < CATEGORIES.length; c++) {
                if (in(mx, my, x + SIDE + 4 + c * 56, y + 28, 52, 16)) {
                    category = CATEGORIES[c];
                    scroll = 0;
                }
            }
            List<Mod> mods = shown();
            for (int i = scroll * 3; i < Math.min(mods.size(), scroll * 3 + 12); i++) {
                if (!in(mx, my, cardX(i), cardY(i), 106, 39)) continue;
                if (in(mx, my, cardX(i) + 34, cardY(i) + 21, 40, 14)) {
                    minecraft.gui.setScreen(new ModSettingsScreen(mods.get(i)));
                } else {
                    mods.get(i).on = !mods.get(i).on;
                }
            }
        } else if (in(mx, my, right - 86, y + 8, 40, 16)) {
            minecraft.gui.setScreen(new KeybindScreen());
        } else if (in(mx, my, right - 40, y + 8, 40, 16)) {
            Settings.reset();
            Mod.NAME.on = true;
        } else if (in(mx, my, right - 24, rowY(0) + 8, 24, 12)) {
            Settings.titleScreen = !Settings.titleScreen;
        } else if (in(mx, my, right - 24, rowY(1) + 8, 24, 12)) {
            Settings.rainbowTitle = !Settings.rainbowTitle;
        } else if (in(mx, my, right - 24, rowY(2) + 8, 24, 12)) {
            Mod.NAME.on = !Mod.NAME.on;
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
        if (event.key() == Settings.menuKey) {
            onClose();
            return true;
        }
        if (!settingsPage) {
            int key = event.key();
            if (key == 259 && !search.isEmpty()) {
                search = search.substring(0, search.length() - 1);
                scroll = 0;
                return true;
            }
            if (key == 32 || (key >= 48 && key <= 57) || (key >= 65 && key <= 90)) {
                if (search.length() < 14) search += Character.toString(Character.toLowerCase(key));
                scroll = 0;
                return true;
            }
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
