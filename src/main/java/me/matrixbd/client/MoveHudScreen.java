package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag each HUD box on its own. */
public class MoveHudScreen extends Screen {
    private Mod dragging, resizing;
    private int offsetX, offsetY;
    private int guideX = -1, guideY = -1;

    // Moves a position onto a nearby line: screen edge, screen centre or another box
    private int snap(int pos, int size, int screen, boolean horizontal) {
        java.util.List<Integer> lines = new java.util.ArrayList<>(java.util.List.of(2, screen / 2, screen - 2));
        for (Mod m : Mod.values()) {
            if (!m.hud || !m.on || m == dragging) continue;
            int start = horizontal ? Hud.screenX(m, minecraft, width) : Hud.screenY(m, height);
            lines.add(start);
            lines.add(start + (horizontal ? Hud.scaledWidth(m, minecraft) : Hud.scaledHeight(m)));
        }
        for (int line : lines) {
            for (int edge : new int[]{0, size / 2, size}) {
                if (Math.abs(pos + edge - line) <= 4) {
                    if (horizontal) guideX = line;
                    else guideY = line;
                    return line - edge;
                }
            }
        }
        return pos;
    }

    public MoveHudScreen() {
        super(Component.literal("Edit HUD"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x60000000);
        Ui.centered(g, font, "Drag a box to move, drag its corner to resize. Esc when done.", width / 2, height / 2 - 20, Ui.WHITE);
        Ui.button(g, font, width / 2 - 40, height / 2, 80, 18, "Reset", mouseX, mouseY);
        if (guideX >= 0) g.fill(guideX, 0, guideX + 1, height, Settings.accent());
        if (guideY >= 0) g.fill(0, guideY, width, guideY + 1, Settings.accent());
        for (Mod m : Mod.values()) {
            if (!m.hud || !m.on) continue;
            Hud.draw(m, g, minecraft, true);
            int x = Hud.screenX(m, minecraft, width);
            int y = Hud.screenY(m, height);
            int w = Hud.scaledWidth(m, minecraft);
            int h = Hud.scaledHeight(m);
            int color = m == dragging ? Settings.accent() : 0x90FFFFFF;
            g.fill(x, y, x + w, y + 1, color);
            g.fill(x, y + h - 1, x + w, y + h, color);
            g.fill(x, y, x + 1, y + h, color);
            g.fill(x + w - 1, y, x + w, y + h, color);
            g.fill(x + w - 4, y + h - 4, x + w + 2, y + h + 2, Settings.accent());
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        // The corner handle resizes; it is checked before moving
        for (Mod m : Mod.values()) {
            if (!m.hud || !m.on) continue;
            int cornerX = Hud.screenX(m, minecraft, width) + Hud.scaledWidth(m, minecraft);
            int cornerY = Hud.screenY(m, height) + Hud.scaledHeight(m);
            if (Ui.in(event.x(), event.y(), cornerX - 5, cornerY - 5, 9, 9)) {
                resizing = m;
                m.x = Hud.screenX(m, minecraft, width);
                m.y = Hud.screenY(m, height);
                return true;
            }
        }
        for (Mod m : Mod.values()) {
            if (!m.hud || !m.on) continue;
            int x = Hud.screenX(m, minecraft, width);
            int y = Hud.screenY(m, height);
            if (Ui.in(event.x(), event.y(), x, y, Hud.scaledWidth(m, minecraft), Hud.scaledHeight(m))) {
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
        if (resizing != null) {
            float wide = (float) (event.x() - resizing.x) / Hud.width(resizing, minecraft);
            float tall = (float) (event.y() - resizing.y) / Hud.height(resizing);
            resizing.scale = Math.max(0.5f, Math.min(2f, Math.max(wide, tall)));
            return true;
        }
        if (dragging == null) return false;
        int w = Hud.scaledWidth(dragging, minecraft);
        int h = Hud.scaledHeight(dragging);
        guideX = guideY = -1;
        int x = snap((int) event.x() - offsetX, w, width, true);
        int y = snap((int) event.y() - offsetY, h, height, false);
        dragging.x = Math.max(0, Math.min(x, width - w));
        dragging.y = Math.max(0, Math.min(y, height - h));
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        for (Mod m : Mod.values()) {
            if (!m.hud || !m.on) continue;
            if (Ui.in(mouseX, mouseY, Hud.screenX(m, minecraft, width), Hud.screenY(m, height),
                    Hud.scaledWidth(m, minecraft), Hud.scaledHeight(m))) {
                m.scale = Math.max(0.5f, Math.min(2f, m.scale + (float) Math.signum(scrollY) * 0.1f));
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        resizing = null;
        guideX = guideY = -1;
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
