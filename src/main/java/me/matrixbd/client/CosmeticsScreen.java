package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class CosmeticsScreen extends Screen {
    private final long opened = System.currentTimeMillis();
    private final Screen parent;
    private int scroll; // rows scrolled

    public CosmeticsScreen(Screen parent) {
        super(Component.literal("Cosmetics"));
        this.parent = parent;
    }

    private int bx(int i) {
        return width / 2 - 192 + (i % 2) * 120;
    }

    private int by(int i) {
        return height / 2 - 66 + (i / 2 - scroll) * 22;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Fx.begin(g, width, height, opened);
        Ui.round(g, width / 2 - 200, height / 2 - 96, 400, 200, Settings.panel());
        Ui.centered(g, font, "Cosmetics (see them in game with F5)", width / 2, height / 2 - 84, Settings.accent());
        for (int i = scroll * 2; i < Math.min(Cosmetics.NAMES.length, scroll * 2 + 12); i++) {
            String name = (i == Settings.cosmetic ? "> " : "") + Cosmetics.NAMES[i];
            Ui.button(g, font, bx(i), by(i), 114, 20, name, mouseX, mouseY);
        }
        g.text(font, "Scroll for more", width / 2 - 190, height / 2 + 68, Ui.GREY);
        int px = width / 2 + 125, py = height / 2 - 4;
        if (minecraft.player == null) {
            preview(g, px, py);
        } else {
            // in a world: your own character and skin in 3D, turning towards the mouse
            Ui.round(g, px - 66, py - 62, 132, 130, 0xFF191B30);
            InventoryScreen.extractEntityInInventoryFollowsMouse(g, px - 60, py - 58, px + 60, py + 54,
                    48, 0.0625f, mouseX, mouseY, minecraft.player);
            Ui.centered(g, font, Cosmetics.NAMES[Settings.cosmetic], px, py + 55, Ui.WHITE);
        }
        Ui.button(g, font, width / 2 - 40, height / 2 + 78, 80, 20, "Back", mouseX, mouseY);
        Ui.button(g, font, width / 2 - 140, height / 2 + 78, 90, 20, "Speed: x" + Settings.cosmeticSpeed, mouseX, mouseY);
        Ui.button(g, font, width / 2 + 50, height / 2 + 78, 90, 20, "Size: " + Settings.cosmeticSize + "%", mouseX, mouseY);
        Fx.end(g);
    }

    // A small animated picture of the chosen effect
    private void preview(GuiGraphicsExtractor g, int x, int y) {
        Ui.round(g, x - 66, y - 62, 132, 130, 0xFF191B30);
        g.fill(x - 8, y - 22, x + 8, y - 6, 0xFFC68C5A);        // head
        g.fill(x - 8, y - 24, x + 8, y - 18, 0xFF17131F);       // hair
        g.fill(x - 5, y - 15, x - 2, y - 12, 0xFFE0203A);       // eyes
        g.fill(x + 2, y - 15, x + 5, y - 12, 0xFFE0203A);
        g.fill(x - 8, y - 6, x + 8, y + 22, 0xFF5B2FC0);        // body
        g.fill(x - 14, y - 6, x - 9, y + 20, 0xFF4A2599);       // arms
        g.fill(x + 9, y - 6, x + 14, y + 20, 0xFF4A2599);
        g.fill(x - 8, y + 22, x - 1, y + 46, 0xFF252A45);       // legs
        g.fill(x + 1, y + 22, x + 8, y + 46, 0xFF252A45);

        long now = System.currentTimeMillis();
        double turn = now / 350.0;
        for (int i = 0; i < 8; i++) {
            double a = turn + i * Math.PI / 4;
            int around = x + (int) (Math.cos(a) * 30);
            int depth = (int) (Math.sin(a) * 8);
            int rise = (int) ((now / 18 + i * 13) % 80);
            switch (Settings.cosmetic) {
                case 1 -> dot(g, x + (int) (Math.cos(a) * 14), y - 34 + (int) (Math.sin(a) * 4), 3, 0xFFFFF3B0);
                case 2 -> dot(g, x - 14 + (i * 11) % 28, y + 46 - rise / 3, 4, rise < 40 ? 0xFFFFB020 : 0xFFE0401C);
                case 3 -> {
                    if (i % 2 == 0) heart(g, around, y + 4 + depth - rise / 8);
                }
                case 4 -> {
                    int flap = (int) (Math.sin(now / 250.0) * 4);
                    dot(g, x - 16 - i * 5, y - (int) (Math.sin(i * 0.5) * 14) - flap, 6, 0xFF30D8E8);
                    dot(g, x + 12 + i * 5, y - (int) (Math.sin(i * 0.5) * 14) - flap, 6, 0xFF30D8E8);
                }
                case 5 -> g.text(font, String.valueOf("abcdefgh".charAt(i)), around, y - 10 + depth, 0xFFB080FF);
                case 6 -> dot(g, x - 40 + (i * 23) % 80, y - 56 + rise, 2, 0xFFFFFFFF);
                case 7 -> g.text(font, "\u266A", around, y + depth, 0xFF000000 | java.awt.Color.HSBtoRGB(i / 8f, 0.6f, 1f));
                case 8 -> dot(g, x - 40 + (i * 31 + rise / 4) % 80, y - 56 + rise, 4, 0xFFFF9CC8);
                case 9 -> dot(g, x + (int) (Math.cos(a) * (40 - rise / 2)), y + 8 + (int) (Math.sin(a) * (40 - rise / 2)), 3, 0xFFB030F0);
                case 10 -> {
                    if ((now / 120 + i) % 3 == 0) {
                        g.fill(around, y + depth * 2, around + 7, y + depth * 2 + 1, 0xFF90F0FF);
                        g.fill(around + 3, y + depth * 2 - 3, around + 4, y + depth * 2 + 4, 0xFF90F0FF);
                    }
                }
                default -> dot(g, around, y + depth + 20 - rise / 2, 3,
                        0xFF000000 | java.awt.Color.HSBtoRGB(Settings.cosmetic / 11f, 0.7f, 1f));
            }
        }
        Ui.centered(g, font, Cosmetics.NAMES[Settings.cosmetic], x, y + 55, Ui.WHITE);
    }

    private static void dot(GuiGraphicsExtractor g, int x, int y, int size, int color) {
        g.fill(x - size / 2, y - size / 2, x - size / 2 + size, y - size / 2 + size, color);
    }

    private static void heart(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x - 3, y - 2, x - 1, y, 0xFFFF3050);
        g.fill(x + 1, y - 2, x + 3, y, 0xFFFF3050);
        g.fill(x - 4, y, x + 4, y + 2, 0xFFFF3050);
        g.fill(x - 2, y + 2, x + 2, y + 4, 0xFFFF3050);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int max = Math.max(0, (Cosmetics.NAMES.length + 1) / 2 - 6);
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(scrollY)));
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = scroll * 2; i < Math.min(Cosmetics.NAMES.length, scroll * 2 + 12); i++) {
            if (Ui.in(event.x(), event.y(), bx(i), by(i), 114, 20)) {
                Settings.cosmetic = i;
                Mod.save();
                return true;
            }
        }
        if (Ui.in(event.x(), event.y(), width / 2 - 140, height / 2 + 78, 90, 20)) {
            Settings.cosmeticSpeed = Settings.cosmeticSpeed % 3 + 1;
            Mod.save();
            return true;
        }
        if (Ui.in(event.x(), event.y(), width / 2 + 50, height / 2 + 78, 90, 20)) {
            Settings.cosmeticSize = Settings.cosmeticSize >= 150 ? 50 : Settings.cosmeticSize + 25;
            Mod.save();
            return true;
        }
        if (Ui.in(event.x(), event.y(), width / 2 - 40, height / 2 + 78, 80, 20)) {
            minecraft.gui.setScreen(parent);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
}
