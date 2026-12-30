package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.EnumSet;

/** Presets, all off and credits. */
public class MoreScreen extends Screen {
    private static final String[] BUTTONS = {"PvP preset", "Survival preset", "Minimal preset", "Turn all off", "Join our Discord", "Back"};
    private String message = "Choose a preset";

    public MoreScreen() {
        super(Component.literal("Presets"));
    }

    private static void apply(EnumSet<Mod> enabled) {
        for (Mod m : Mod.values()) {
            if (!m.category.equals("YouTube")) m.on = enabled.contains(m);
        }
        Mod.save();
    }

    private int rowY(int i) {
        return height / 2 - 70 + i * 24;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Ui.round(g, width / 2 - 100, height / 2 - 100, 200, 214, 0xF0121219);
        Ui.centered(g, font, message, width / 2, height / 2 - 88, Settings.accent());
        for (int i = 0; i < BUTTONS.length; i++) {
            Ui.button(g, font, width / 2 - 90, rowY(i), 180, 20, BUTTONS[i], mouseX, mouseY);
        }
        Ui.centered(g, font, "Matrix BD Client 1.3.0", width / 2, height / 2 + 82, Ui.WHITE);
        Ui.centered(g, font, "Made by RealMatrixBD", width / 2, height / 2 + 96, Ui.GREY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < BUTTONS.length; i++) {
            if (!Ui.in(event.x(), event.y(), width / 2 - 90, rowY(i), 180, 20)) continue;
            switch (i) {
                case 0 -> apply(EnumSet.of(Mod.NAME, Mod.FPS, Mod.PING, Mod.CPS, Mod.KEYS, Mod.ARMOR, Mod.EFFECTS,
                        Mod.TOTEMS, Mod.GAPPLES, Mod.PEARLS, Mod.SPRINT, Mod.ZOOM, Mod.SHULKER));
                case 1 -> apply(EnumSet.of(Mod.NAME, Mod.FPS, Mod.COORDS, Mod.DIRECTION, Mod.ARMOR, Mod.BIOME,
                        Mod.LIGHT, Mod.FOOD, Mod.SLOTS, Mod.ZOOM, Mod.SHULKER));
                case 2 -> apply(EnumSet.of(Mod.FPS, Mod.PING, Mod.ZOOM, Mod.SHULKER));
                case 3 -> apply(EnumSet.noneOf(Mod.class));
                case 4 -> {
                    Discord.open();
                    return true;
                }
                default -> {
                    minecraft.gui.setScreen(new ModMenuScreen(false));
                    return true;
                }
            }
            message = BUTTONS[i] + " done";
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
