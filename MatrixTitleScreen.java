package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MatrixTitleScreen extends Screen {
    private static final String[] LABELS = {"Singleplayer", "Multiplayer", "Options", "Quit Game"};
    private static final int BUTTON_WIDTH = 180;
    private static final int BUTTON_HEIGHT = 22;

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
        g.fill(0, 0, width, height, 0x90050510); // dim the panorama
        int cx = width / 2;
        int top = height / 2 - 78;

        // Gold crown logo
        int gold = 0xFFFFC928;
        g.fill(cx - 18, top + 14, cx + 18, top + 20, gold);
        for (int step = 0; step < 10; step++) {
            int half = step / 3 + 1;
            g.fill(cx - 15 - half, top + 4 + step, cx - 15 + half, top + 5 + step, gold);
            g.fill(cx - half - 1, top + step, cx + half + 1, top + 1 + step, gold);
            g.fill(cx + 15 - half, top + 4 + step, cx + 15 + half, top + 5 + step, gold);
        }
        g.fill(cx - 3, top + 15, cx + 3, top + 19, 0xFFE0103A);

        // Large title
        g.pose().pushMatrix();
        g.pose().translate(cx, top + 27);
        g.pose().scale(2.5f, 2.5f);
        String name = "MATRIX BD";
        g.text(font, name, -font.width(name) / 2, 0, 0xFFFFFFFF);
        g.pose().popMatrix();
        String sub = "C L I E N T";
        g.text(font, sub, cx - font.width(sub) / 2, top + 50, 0xFF00E5FF);

        for (int i = 0; i < LABELS.length; i++) {
            boolean hover = over(mouseX, mouseY, i);
            int x = buttonX();
            int y = buttonY(i);
            g.fill(x, y, x + BUTTON_WIDTH, y + BUTTON_HEIGHT, hover ? 0xD0202848 : 0xA0101020);
            g.fill(x, y + BUTTON_HEIGHT - 2, x + BUTTON_WIDTH, y + BUTTON_HEIGHT,
                    hover ? 0xFF00E5FF : 0x60808090);
            g.text(font, LABELS[i], cx - font.width(LABELS[i]) / 2, y + 7, 0xFFFFFFFF);
        }
        g.text(font, "Matrix BD Client 1.0", 6, height - 12, 0x90FFFFFF);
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
            if (over(event.x(), event.y(), 2)) {
                minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options, false));
                return true;
            }
            if (over(event.x(), event.y(), 3)) {
                minecraft.stop();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
