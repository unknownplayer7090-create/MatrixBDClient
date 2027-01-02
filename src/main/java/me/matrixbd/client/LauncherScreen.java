package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class LauncherScreen extends Screen {
    private final long opened = System.currentTimeMillis();
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("matrixbdclient", "logo.png");

    public LauncherScreen() {
        super(Component.literal("Matrix BD Client"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Fx.begin(g, width, height, opened);
        g.fill(0, 0, width, height, (Settings.menuDim * 255 / 100) << 24);
        int cx = width / 2;
        int cy = height / 2;
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, cx - 36, cy - 76, 0.0f, 0.0f, 72, 72, 72, 72);
        Ui.button(g, font, cx - 112, cy + 4, 64, 20, "Edit HUD", mouseX, mouseY);
        Ui.button(g, font, cx - 44, cy + 4, 88, 20, "Mods", mouseX, mouseY);
        Ui.button(g, font, cx + 48, cy + 4, 64, 20, "Settings", mouseX, mouseY);
        Ui.button(g, font, cx - 44, cy + 30, 88, 20, "Tools", mouseX, mouseY);
        Ui.button(g, font, cx + 48, cy + 30, 64, 20, "Cosmetics", mouseX, mouseY);
        Fx.end(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int cx = width / 2;
        int y = height / 2 + 4;
        if (event.button() == 0) {
            if (Ui.in(event.x(), event.y(), cx - 112, y, 64, 20)) {
                minecraft.gui.setScreen(new MoveHudScreen());
                return true;
            }
            if (Ui.in(event.x(), event.y(), cx - 44, y, 88, 20)) {
                minecraft.gui.setScreen(new ModMenuScreen(false));
                return true;
            }
            if (Ui.in(event.x(), event.y(), cx + 48, y, 64, 20)) {
                minecraft.gui.setScreen(new ModMenuScreen(true));
                return true;
            }
        }
        if (event.button() == 0 && Ui.in(event.x(), event.y(), cx - 44, y + 26, 88, 20)) {
            minecraft.gui.setScreen(new ToolsScreen());
            return true;
        }
        if (event.button() == 0 && Ui.in(event.x(), event.y(), cx + 48, y + 26, 64, 20)) {
            minecraft.gui.setScreen(new CosmeticsScreen(this));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == Settings.menuKey) {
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
