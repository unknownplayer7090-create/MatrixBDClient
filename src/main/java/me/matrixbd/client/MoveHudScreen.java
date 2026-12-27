package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MoveHudScreen extends Screen {
    public MoveHudScreen() {
        super(Component.literal("Move HUD"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        String help = "Drag to move the HUD. Press Esc when done.";
        g.text(font, help, (width - font.width(help)) / 2, height / 2, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        Settings.hudX = Math.max(0, Math.min(width - 138, Settings.hudX + (int) Math.round(dragX)));
        Settings.hudY = Math.max(0, Math.min(height - 40, Settings.hudY + (int) Math.round(dragY)));
        return true;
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
