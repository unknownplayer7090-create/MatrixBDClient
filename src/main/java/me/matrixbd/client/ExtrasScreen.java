package me.matrixbd.client;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Chat, menu blur and font. */
public class ExtrasScreen extends Screen {
    private final long opened = System.currentTimeMillis();
    public ExtrasScreen() {
        super(Component.literal("Chat and look"));
    }

    private static String percent(OptionInstance<Double> option) {
        return Math.round(option.get() * 100) + "%";
    }

    // Each click goes one step up and starts again from the lowest value
    private static void step(OptionInstance<Double> option) {
        double next = option.get() + 0.25;
        option.set(next > 1.001 ? 0.25 : Math.min(1.0, next));
    }

    private String[] rows() {
        var o = minecraft.options;
        return new String[]{"Chat size: " + percent(o.chatScale()), "Chat width: " + percent(o.chatWidth()),
                "Chat text opacity: " + percent(o.chatOpacity()),
                "Chat background: " + percent(o.textBackgroundOpacity()),
                "Menu blur: " + o.menuBackgroundBlurriness().get(),
                "Custom font: " + (Settings.customFont ? "On" : "Off"),
                "HUD text shadow: " + (Settings.textShadow ? "On" : "Off"),
                "Menu theme: " + Settings.THEMES[Settings.theme], "Back"};
    }

    private int rowY(int i) {
        return height / 2 - 86 + i * 22;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Fx.begin(g, width, height, opened);
        Ui.round(g, width / 2 - 110, height / 2 - 112, 220, 224, Settings.panel());
        Ui.centered(g, font, "Chat and look", width / 2, height / 2 - 100, Settings.accent());
        String[] rows = rows();
        for (int i = 0; i < rows.length; i++) {
            Ui.button(g, font, width / 2 - 95, rowY(i), 190, 20, rows[i], mouseX, mouseY);
        }
        Fx.end(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        var o = minecraft.options;
        String[] rows = rows();
        for (int i = 0; i < rows.length; i++) {
            if (!Ui.in(event.x(), event.y(), width / 2 - 95, rowY(i), 190, 21)) continue;
            switch (i) {
                case 0 -> step(o.chatScale());
                case 1 -> step(o.chatWidth());
                case 2 -> step(o.chatOpacity());
                case 3 -> step(o.textBackgroundOpacity());
                case 4 -> o.menuBackgroundBlurriness().set((o.menuBackgroundBlurriness().get() + 2) % 12);
                case 5 -> Settings.customFont = !Settings.customFont;
                case 6 -> Settings.textShadow = !Settings.textShadow;
                case 7 -> Settings.theme = (Settings.theme + 1) % Settings.THEMES.length;
                default -> {
                    minecraft.gui.setScreen(new ModMenuScreen(true));
                    return true;
                }
            }
            o.save();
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
