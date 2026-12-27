package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag each HUD box on its own. */
public class MoveHudScreen extends Screen {
    private Mod dragging;
    private int offsetX, offsetY;

    public MoveHudScreen() {
        super(Component.literal("Edit HUD"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x60000000);
        Ui.centered(g, font, "Drag any box. Press Esc when done.", width / 2, height / 2 - 20, Ui.WHITE);
        Ui.button(g, font, width / 2 - 40, height / 2, 80, 18, "Reset", mouseX, mouseY);
        for (Mod m : Mod.values()) {
            if (!m.hud || !m.on) continue;
            Hud.draw(m, g, minecraft, true);
            int x = Hud.screenX(m, minecraft, width);
            int y = Hud.screenY(m, height);
            int w = Hud.width(m, minecraft);
            int h = Hud.height(m);
            int color = m == dragging ? Settings.accent() : 0x90FFFFFF;
            g.fill(x, y, x + w, y + 1, color);
            g.fill(x, y + h - 1, x + w, y + h, color);
            g.fill(x, y, x + 1, y + h, color);
            g.fill(x + w - 1, y, x + w, y + h, color);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        for (Mod m : Mod.values()) {
            if (!m.hud || !m.on) continue;
            int x = Hud.screenX(m, minecraft, width);
            int y = Hud.screenY(m, height);
            if (Ui.in(event.x(), event.y(), x, y, Hud.width(m, minecraft), Hud.height(m))) {
                dragging = m;
                offsetX = (int) event.x() - x;
                offsetY = (int) event.y() - y;
            }
        }
        if (dragging == null && Ui.in(event.x(), event.y(), width / 2 - 40, height / 2, 80, 18)) {
            Mod.resetPositions();
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging == null) return false;
        dragging.x = Math.max(0, Math.min((int) event.x() - offsetX, width - Hud.width(dragging, minecraft)));
        dragging.y = Math.max(0, Math.min((int) event.y() - offsetY, height - Hud.height(dragging)));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        Mod.save();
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
