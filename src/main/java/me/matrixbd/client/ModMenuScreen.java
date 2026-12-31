package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Arrays;
import java.util.List;

public class ModMenuScreen extends Screen {
    private static final int W = 400, H = 230, SIDE = 62, PER_PAGE = 15;
    private static final String[] TABS = {"Presets", "Mods", "Optimize", "YouTube"};
    private static final String[] CATEGORIES = {"All", "HUD", "Combat", "Utility", "World", "Items"};
    private static final String[] NAMES = {"Matrix BD title screen", "Rainbow watermark", "Menu dim",
            "HUD background", "Accent color"};

    private final boolean settingsPage;
    private String category = "All", search = "";
    private boolean searching;
    private int scroll, dragging = -1;

    public ModMenuScreen(boolean settings) {
        super(Component.literal("Matrix BD Client"));
        settingsPage = settings;
    }

    private float fit() {
        return Math.min(1f, Math.min(width / 408f, height / 238f));
    }

    private double localX(double x) {
        return (x - width / 2.0) / fit() + width / 2.0;
    }

    private double localY(double y) {
        return (y - height / 2.0) / fit() + height / 2.0;
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return (height - H) / 2;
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
        return top() + 50 + (i / 3 - scroll) * 35;
    }

    private int rowY(int i) {
        return top() + 36 + i * 34;
    }

    private int sliderX() {
        return left() + W - 120;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int x = left(), y = top(), accent = Settings.accent();
        g.fill(0, 0, width, height, (Settings.menuDim * 255 / 100) << 24);
        mouseX = (int) localX(mouseX);
        mouseY = (int) localY(mouseY);
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f);
        g.pose().scale(fit(), fit());
        g.pose().translate(-width / 2f, -height / 2f);
        Ui.round(g, x, y, SIDE - 4, H, 0xF00C0C12);
        Ui.round(g, x + SIDE, y, W - SIDE, H, 0xEC121219);
        g.text(font, "MBD", x + 20, y + 10, accent);
        for (int i = 0; i < TABS.length; i++) {
            Ui.button(g, font, x + 3, y + 30 + i * 24, SIDE - 10, 20, TABS[i], mouseX, mouseY);
        }
        if (!settingsPage) g.fill(x + 3, y + 57, x + 5, y + 71, accent);
        Ui.button(g, font, x + 3, y + H - 24, SIDE - 10, 20, "Close", mouseX, mouseY);
        g.text(font, settingsPage ? "Settings" : "Mods", x + SIDE + 10, y + 11, Ui.WHITE);
        if (settingsPage) drawSettings(g, mouseX, mouseY);
        else drawMods(g, mouseX, mouseY, accent);
        g.pose().popMatrix();
    }

    private void drawMods(GuiGraphicsExtractor g, int mouseX, int mouseY, int accent) {
        int x = left(), y = top();
        int bx = x + W - 124;
        Ui.round(g, bx, y + 7, 116, 16, searching ? 0xFF2E3048 : 0xFF1E1E2A);
        String text = search.isEmpty() && !searching ? "Search mods..." : search + (searching ? "_" : "");
        g.text(font, text, bx + 6, y + 11, search.isEmpty() ? Ui.GREY : Ui.WHITE);
        if (!search.isEmpty()) g.text(font, "x", bx + 105, y + 11, Ui.GREY);

        for (int c = 0; c < CATEGORIES.length; c++) {
            int cx = x + SIDE + 4 + c * 55;
            boolean selected = category.equals(CATEGORIES[c]);
            Ui.round(g, cx, y + 28, 52, 16, selected ? accent : 0xFF22222E);
            Ui.centered(g, font, CATEGORIES[c], cx + 26, y + 32, selected ? 0xFF000000 : Ui.WHITE);
        }
        List<Mod> mods = shown();
        for (int i = scroll * 3; i < Math.min(mods.size(), scroll * 3 + PER_PAGE); i++) {
            Mod mod = mods.get(i);
            int cx = cardX(i), cy = cardY(i);
            boolean hover = Ui.in(mouseX, mouseY, cx, cy, 106, 31);
            Ui.round(g, cx, cy, 106, 31, hover ? 0xFF282836 : 0xFF1B1B25);
            g.text(font, font.plainSubstrByWidth(mod.label, 84), cx + 6, cy + 5, Ui.WHITE);
            gear(g, cx + 94, cy + 3, Ui.in(mouseX, mouseY, cx + 92, cy + 1, 13, 13) ? accent : Ui.GREY);
            g.item(new ItemStack(icon(mod)), cx + 87, cy + 14);
            Ui.toggle(g, cx + 6, cy + 17, mod.on);
            g.text(font, mod.on ? "On" : "Off", cx + 31, cy + 18, mod.on ? accent : Ui.GREY);
        }
    }

    private static Item icon(Mod mod) {
        return switch (mod) {
            case FPS, PING, CPS, MAX_CPS -> Items.REDSTONE;
            case COORDS, DIRECTION, ANGLE, CHUNK, NETHER -> Items.COMPASS;
            case CLOCK, DATE, SESSION -> Items.CLOCK;
            case ARMOR, DEFENSE, LOW_ARMOR -> Items.DIAMOND_CHESTPLATE;
            case EFFECTS, FULLBRIGHT -> Items.GLOWSTONE_DUST;
            case HEALTH, GAPPLES -> Items.GOLDEN_APPLE;
            case FOOD, SATURATION, STEAK -> Items.COOKED_BEEF;
            case ARROWS -> Items.ARROW;
            case TOTEMS -> Items.TOTEM_OF_UNDYING;
            case SPEED, TOP_SPEED, SPRINT, SNEAK -> Items.LEATHER_BOOTS;
            case BIOME, DIMENSION, SEA, ENTITIES -> Items.GRASS_BLOCK;
            case ZOOM, FREELOOK -> Items.SPYGLASS;
            case SHULKER -> Items.SHULKER_BOX;
            case CRYSTALS -> Items.END_CRYSTAL;
            case OBSIDIAN -> Items.OBSIDIAN;
            case PEARLS -> Items.ENDER_PEARL;
            case ROCKETS, ELYTRA -> Items.ELYTRA;
            case CROSSHAIR, DOT, TARGET, DISTANCE, TARGET_HP -> Items.BOW;
            default -> Items.PAPER;
        };
    }

    /** A small settings wheel. */
    private static void gear(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x + 3, y, x + 6, y + 9, color);
        g.fill(x, y + 3, x + 9, y + 6, color);
        g.fill(x + 1, y + 1, x + 8, y + 8, color);
        g.fill(x + 3, y + 3, x + 6, y + 6, 0xFF1B1B25);
    }

    private void drawSettings(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int x = left() + SIDE + 10, right = left() + W - 10;
        Ui.button(g, font, right - 132, top() + 8, 40, 16, "More", mouseX, mouseY);
        Ui.button(g, font, right - 86, top() + 8, 40, 16, "Keys", mouseX, mouseY);
        Ui.button(g, font, right - 40, top() + 8, 40, 16, "Reset", mouseX, mouseY);
        for (int i = 0; i < NAMES.length; i++) {
            g.text(font, NAMES[i], x, rowY(i) + 10, Ui.WHITE);
            g.fill(x, rowY(i) + 30, right, rowY(i) + 31, 0x30FFFFFF);
        }
        Ui.toggle(g, right - 22, rowY(0) + 9, Settings.titleScreen);
        Ui.toggle(g, right - 22, rowY(1) + 9, Settings.rainbowTitle);
        slider(g, rowY(2), Settings.menuDim);
        slider(g, rowY(3), Settings.hudOpacity);
        Ui.button(g, font, right - 60, rowY(4) + 5, 60, 18, Settings.COLOR_NAMES[Settings.color], mouseX, mouseY);
    }

    private void slider(GuiGraphicsExtractor g, int y, int value) {
        int x = sliderX();
        g.fill(x, y + 12, x + 80, y + 15, 0xFF50505C);
        g.fill(x, y + 12, x + value * 80 / 100, y + 15, Settings.accent());
        g.fill(x + value * 80 / 100 - 3, y + 9, x + value * 80 / 100 + 3, y + 18, Ui.WHITE);
        g.text(font, value + "%", x + 87, y + 10, Ui.WHITE);
    }

    private void slide(double mouseX) {
        int value = (int) Math.round(Math.max(0, Math.min(100, (mouseX - sliderX()) * 100 / 80)));
        if (dragging == 2) Settings.menuDim = value;
        if (dragging == 3) Settings.hudOpacity = value;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = localX(event.x()), my = localY(event.y());
        int x = left(), y = top(), right = x + W - 10;
        for (int i = 0; i < TABS.length; i++) {
            if (!Ui.in(mx, my, x + 3, y + 30 + i * 24, SIDE - 10, 20)) continue;
            minecraft.gui.setScreen(switch (i) {
                case 0 -> new MoreScreen();
                case 1 -> new ModMenuScreen(false);
                case 2 -> new OptimizeScreen();
                default -> new YouTubeScreen();
            });
            return true;
        }
        if (Ui.in(mx, my, x + 3, y + H - 24, SIDE - 10, 20)) {
            onClose();
            return true;
        }
        if (settingsPage) {
            if (Ui.in(mx, my, right - 132, y + 8, 40, 16)) {
                minecraft.gui.setScreen(new ExtrasScreen());
            } else if (Ui.in(mx, my, right - 86, y + 8, 40, 16)) {
                minecraft.gui.setScreen(new KeybindScreen());
            } else if (Ui.in(mx, my, right - 40, y + 8, 40, 16)) {
                Settings.reset();
            } else if (Ui.in(mx, my, right - 22, rowY(0) + 9, 20, 10)) {
                Settings.titleScreen = !Settings.titleScreen;
            } else if (Ui.in(mx, my, right - 22, rowY(1) + 9, 20, 10)) {
                Settings.rainbowTitle = !Settings.rainbowTitle;
            } else if (Ui.in(mx, my, sliderX() - 3, rowY(2) + 6, 86, 16)) {
                dragging = 2;
                slide(mx);
            } else if (Ui.in(mx, my, sliderX() - 3, rowY(3) + 6, 86, 16)) {
                dragging = 3;
                slide(mx);
            } else if (Ui.in(mx, my, right - 60, rowY(4) + 5, 60, 18)) {
                Settings.color = (Settings.color + 1) % Settings.COLOR_NAMES.length;
            }
            Mod.save();
            return true;
        }
        searching = Ui.in(mx, my, x + W - 124, y + 7, 116, 16);
        if (searching) {
            if (mx >= x + W - 24) search = "";
            category = "All";
            scroll = 0;
        }
        for (int c = 0; c < CATEGORIES.length; c++) {
            if (Ui.in(mx, my, x + SIDE + 4 + c * 55, y + 28, 52, 16)) {
                category = CATEGORIES[c];
                scroll = 0;
                return true;
            }
        }
        List<Mod> mods = shown();
        for (int i = scroll * 3; i < Math.min(mods.size(), scroll * 3 + PER_PAGE); i++) {
            int cx = cardX(i), cy = cardY(i);
            if (!Ui.in(mx, my, cx, cy, 106, 31)) continue;
            if (event.button() == 1 || Ui.in(mx, my, cx + 92, cy + 1, 13, 13)) {
                minecraft.gui.setScreen(new ModSettingsScreen(mods.get(i)));
            } else {
                mods.get(i).on = !mods.get(i).on;
                Mod.save();
            }
            break;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging < 0) return super.mouseDragged(event, dragX, dragY);
        slide(localX(event.x()));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = -1;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int max = Math.max(0, (shown().size() + 2) / 3 - PER_PAGE / 3);
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(scrollY)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == Settings.menuKey) {
            onClose();
            return true;
        }
        if (!settingsPage) {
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
