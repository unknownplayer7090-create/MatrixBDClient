package me.matrixbd.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class KeybindScreen extends Screen {
    private final long opened = System.currentTimeMillis();
    private int waiting = -1; // 0 = menu key, 1 = zoom key

    public KeybindScreen() {
        super(Component.literal("Keybinds"));
    }

    private static String name(int key) {
        return InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Fx.begin(g, width, height, opened);
        int x = width / 2 - 100;
        int y = height / 2 - 50;
        Ui.round(g, x, y, 200, 154, Settings.panel());
        Ui.centered(g, font, "Keybinds (click, then press a key)", width / 2, y + 10, Ui.WHITE);
        Ui.button(g, font, x + 10, y + 30, 180, 22,
                "Open menu: " + (waiting == 0 ? "..." : name(Settings.menuKey)), mouseX, mouseY);
        Ui.button(g, font, x + 10, y + 60, 180, 22,
                "Zoom: " + (waiting == 1 ? "..." : name(Settings.zoomKey)), mouseX, mouseY);
        Ui.button(g, font, x + 10, y + 90, 180, 22,
                "Freelook: " + (waiting == 2 ? "..." : name(Settings.freelookKey)), mouseX, mouseY);
        Ui.button(g, font, x + 10, y + 120, 180, 22, "Command macros", mouseX, mouseY);
        Fx.end(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int x = width / 2 - 90;
        int y = height / 2 - 50;
        if (Ui.in(event.x(), event.y(), x, y + 30, 180, 22)) waiting = 0;
        if (Ui.in(event.x(), event.y(), x, y + 60, 180, 22)) waiting = 1;
        if (Ui.in(event.x(), event.y(), x, y + 90, 180, 22)) waiting = 2;
        if (Ui.in(event.x(), event.y(), x, y + 120, 180, 22)) minecraft.gui.setScreen(new MacroScreen());
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (waiting < 0) return super.keyPressed(event);
        int key = event.key();
        if (key != GLFW.GLFW_KEY_ESCAPE && key != GLFW.GLFW_KEY_UNKNOWN) {
            // The two actions never share a key: swap them instead
            if (waiting == 0) {
                if (key == Settings.zoomKey) Settings.zoomKey = Settings.menuKey;
                Settings.menuKey = key;
            } else if (waiting == 2) {
                Settings.freelookKey = key;
            } else {
                if (key == Settings.menuKey) Settings.menuKey = Settings.zoomKey;
                Settings.zoomKey = key;
            }
            Mod.save();
        }
        waiting = -1;
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
