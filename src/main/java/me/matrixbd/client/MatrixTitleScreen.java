package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class MatrixTitleScreen extends Screen {
    private static final Identifier LOGO =
            Identifier.fromNamespaceAndPath("matrixbdclient", "logo.png");
    private static final String[] LABELS = {"Singleplayer", "Multiplayer"};
    private static final int BUTTON_WIDTH = 180;
    private static final int BUTTON_HEIGHT = 22;

    private static long intro;

    public MatrixTitleScreen() {
        super(Component.literal("Matrix BD Client"));
    }

    private int buttonX() {
        return width / 2 - BUTTON_WIDTH / 2;
    }

    private int buttonY(int i) {
        return height / 2 - 14 + i * (BUTTON_HEIGHT + 5);
    }

    private boolean over(double mx, double my, int i) {
        return mx >= buttonX() && mx < buttonX() + BUTTON_WIDTH
                && my >= buttonY(i) && my < buttonY(i) + BUTTON_HEIGHT;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x70050510); // dim the panorama
        g.fillGradient(0, 0, width, height / 2, 0xD0100828, 0x00100828);
        g.fillGradient(0, height / 2, width, height, 0x00041828, 0xE0041828);

        // Small squares that float upwards
        long now = System.currentTimeMillis();
        for (int i = 0; i < 45; i++) {
            int px = (i * 97 + 31) % Math.max(1, width);
            int py = height - (int) ((now / (25 + i % 7 * 9) + i * 53L) % (height + 10));
            int size = 1 + i % 3 / 2;
            g.fill(px, py, px + size, py + size, i % 2 == 0 ? 0x9000E5FF : 0x90B050FF);
        }
        int cx = width / 2;
        int top = height / 2 - 92;

        // Launch animation: the logo zooms in once, when the game starts
        if (intro == 0) intro = System.currentTimeMillis();
        float t = Math.min(1f, (System.currentTimeMillis() - intro) / 1400f);
        float ease = 1 - (1 - t) * (1 - t) * (1 - t);
        float scale = 3f - 2f * ease;
        g.pose().pushMatrix();
        g.pose().translate(cx, top + 36 + (1 - ease) * 40);
        g.pose().scale(scale, scale);
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, -36, -36, 0.0f, 0.0f, 72, 72, 72, 72);
        g.pose().popMatrix();
        if (t < 1f) {
            int alpha = (int) ((1 - ease) * 255);
            g.fill(0, 0, width, height, alpha << 24);
            return;
        }

        // Glowing line under the logo
        int line = buttonY(0) - 7;
        for (int i = 0; i < 90; i++) {
            int alpha = 255 - i * 255 / 90;
            g.fill(cx + i, line, cx + i + 1, line + 1, (alpha << 24) | 0x00E5FF);
            g.fill(cx - i - 1, line, cx - i, line + 1, (alpha << 24) | 0xB050FF);
        }

        for (int i = 0; i < LABELS.length; i++) {
            Ui.button(g, font, buttonX(), buttonY(i), BUTTON_WIDTH, BUTTON_HEIGHT, LABELS[i], mouseX, mouseY);
        }
        Ui.button(g, font, width - 24, 6, 18, 18, "X", mouseX, mouseY);
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, 6, 4, 0.0f, 0.0f, 24, 24, 24, 24);
        g.text(font, "Matrix BD Client", 34, 12, 0xFFFFFFFF);
        Ui.button(g, font, 8, height / 2 - 14, 84, 22, "Cosmetics", mouseX, mouseY);
        Ui.button(g, font, 8, height / 2 + 13, 84, 22, "MC Menu", mouseX, mouseY);
        Ui.button(g, font, width / 2 - 35, height - 26, 70, 18, "Options", mouseX, mouseY);
        Ui.button(g, font, width / 2 + 39, height - 26, 70, 18, "Discord", mouseX, mouseY);
        if (!UpdateCheck.newer.isEmpty()) {
            Ui.centered(g, font, "Update " + UpdateCheck.newer + " is available on Discord", width / 2, height - 40, 0xFFFFD040);
        }
        g.text(font, "v1.15.0 by RealMatrixBD", 6, height - 12, 0x90FFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            if (over(event.x(), event.y(), 0)) {
                minecraft.gui.setScreen(new SelectWorldScreen(this));
                return true;
            }
            if (over(event.x(), event.y(), 1)) {
                minecraft.gui.setScreen(new JoinMultiplayerScreen(this));
                return true;
            }
            if (Ui.in(event.x(), event.y(), width / 2 - 35, height - 26, 70, 18)) {
                minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options, false));
                return true;
            }
            if (Ui.in(event.x(), event.y(), width - 24, 6, 18, 18)) {
                minecraft.stop();
                return true;
            }
        }
        if (event.button() == 0 && Ui.in(event.x(), event.y(), width / 2 + 39, height - 26, 70, 18)) {
            Discord.open();
            return true;
        }
        if (event.button() == 0 && Ui.in(event.x(), event.y(), 8, height / 2 - 14, 84, 22)) {
            minecraft.gui.setScreen(new CosmeticsScreen(this));
            return true;
        }
        if (event.button() == 0 && Ui.in(event.x(), event.y(), 8, height / 2 + 13, 84, 22)) {
            MatrixBDClient.vanillaMenu = true;
            minecraft.gui.setScreen(new VanillaMenu());
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
