package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class LauncherScreen extends Screen {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("matrixbdclient", "logo.png");

    public LauncherScreen() {
        super(Component.literal("Matrix BD Client"));
    }

    private static boolean in(double mx, double my, int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + 20;
    }

    private void button(GuiGraphicsExtractor g, int mouseX, int mouseY, int x, int y, int w, String label) {
        boolean hover = in(mouseX, mouseY, x, y, w);
        g.fill(x, y, x + w, y + 20, hover ? 0xE0303050 : 0xC0101020);
        g.fill(x, y + 18, x + w, y + 20, hover ? Settings.accent() : 0x60808090);
        g.text(font, label, x + (w - font.width(label)) / 2, y + 6, 0xFFFFFFFF);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, (Settings.menuDim * 255 / 100) << 24);
        int cx = width / 2;
        int cy = height / 2;
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, cx - 36, cy - 76, 0.0f, 0.0f, 72, 72, 72, 72);
        button(g, mouseX, mouseY, cx - 90, cy + 4, 42, "Move");
        button(g, mouseX, mouseY, cx - 44, cy + 4, 88, "Mods");
        button(g, mouseX, mouseY, cx + 48, cy + 4, 42, "Set");
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int cx = width / 2;
        int y = height / 2 + 4;
        if (event.button() == 0) {
            if (in(event.x(), event.y(), cx - 90, y, 42)) {
                minecraft.gui.setScreen(new MoveHudScreen());
                return true;
            }
            if (in(event.x(), event.y(), cx - 44, y, 88)) {
                minecraft.gui.setScreen(new ModMenuScreen(false));
                return true;
            }
            if (in(event.x(), event.y(), cx + 48, y, 42)) {
                minecraft.gui.setScreen(new ModMenuScreen(true));
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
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
    public boolean isPauseScreen() {
        return false;
    }
}
