package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class CosmeticsScreen extends Screen {
    private final long opened = System.currentTimeMillis();
    private final Screen parent;

    public CosmeticsScreen(Screen parent) {
        super(Component.literal("Cosmetics"));
        this.parent = parent;
    }

    private int bx(int i) {
        return width / 2 - 142 + (i % 2) * 144;
    }

    private int by(int i) {
        return height / 2 - 52 + (i / 2) * 28;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Fx.begin(g, width, height, opened);
        Ui.round(g, width / 2 - 152, height / 2 - 90, 304, 190, 0xF0121219);
        Ui.centered(g, font, "Cosmetics (see them with F5)", width / 2, height / 2 - 76, Settings.accent());
        for (int i = 0; i < Cosmetics.NAMES.length; i++) {
            String name = (i == Settings.cosmetic ? "> " : "") + Cosmetics.NAMES[i];
            Ui.button(g, font, bx(i), by(i), 140, 22, name, mouseX, mouseY);
        }
        Ui.button(g, font, width / 2 - 40, height / 2 + 70, 80, 20, "Back", mouseX, mouseY);
        Fx.end(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < Cosmetics.NAMES.length; i++) {
            if (Ui.in(event.x(), event.y(), bx(i), by(i), 140, 22)) {
                Settings.cosmetic = i;
                Mod.save();
                return true;
            }
        }
        if (Ui.in(event.x(), event.y(), width / 2 - 40, height / 2 + 70, 80, 20)) {
            minecraft.gui.setScreen(parent);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
}
