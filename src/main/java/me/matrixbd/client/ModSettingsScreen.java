package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Settings of one mod. */
public class ModSettingsScreen extends Screen {
    private final Mod mod;

    public ModSettingsScreen(Mod mod) {
        super(Component.literal(mod.label));
        this.mod = mod;
    }

    private String[] rows() {
        String state = "Enabled: " + (mod.on ? "Yes" : "No");
        if (!mod.hud) return new String[]{state, "Back"};
        String color = mod.color < 0 ? "Theme" : Settings.COLOR_NAMES[mod.color];
        return new String[]{state, "Color: " + color, "Background: " + (mod.background ? "On" : "Off"),
                "Size: " + Math.round(mod.scale * 100) + "%", "Reset this mod", "Back"};
    }

    private int rowY(int i) {
        return height / 2 - 70 + i * 24;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        String[] rows = rows();
        Ui.round(g, width / 2 - 100, height / 2 - 100, 200, 42 + rows.length * 24, 0xF0121219);
        Ui.centered(g, font, mod.label, width / 2, height / 2 - 88, mod.accent());
        for (int i = 0; i < rows.length; i++) {
            Ui.button(g, font, width / 2 - 90, rowY(i), 180, 20, rows[i], mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        String[] rows = rows();
        for (int i = 0; i < rows.length; i++) {
            if (!Ui.in(event.x(), event.y(), width / 2 - 90, rowY(i), 180, 20)) continue;
            if (i == rows.length - 1) {
                minecraft.gui.setScreen(new ModMenuScreen(false));
                return true;
            }
            switch (i) {
                case 0 -> mod.on = !mod.on;
                case 1 -> mod.color = mod.color >= Settings.COLOR_NAMES.length - 1 ? -1 : mod.color + 1;
                case 2 -> mod.background = !mod.background;
                // Left click makes it bigger, then starts again from the smallest size
                case 3 -> mod.scale = mod.scale >= 1.95f ? 0.5f : mod.scale + 0.1f;
                default -> mod.reset();
            }
            Mod.save();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
