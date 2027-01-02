package me.matrixbd.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

/** Ready-made presets and three presets of your own. */
public class MoreScreen extends Screen {
    private final long opened = System.currentTimeMillis();
    private static final String[] READY = {"PvP", "Survival", "BedWars", "Turn all off"};
    private String message = "Choose a preset";

    public MoreScreen() {
        super(Component.literal("Presets"));
    }

    private int lastUsed = -1;

    static void loadPreset(int index) {
        List<String> names = Arrays.asList(Settings.presets[index].split(","));
        EnumSet<Mod> enabled = EnumSet.noneOf(Mod.class);
        for (Mod m : Mod.values()) {
            if (names.contains(m.name())) enabled.add(m);
        }
        apply(enabled);
    }

    private static void apply(EnumSet<Mod> enabled) {
        for (Mod m : Mod.values()) {
            if (!m.category.equals("YouTube")) m.on = enabled.contains(m);
        }
        Mod.save();
    }

    private int rowY(int i) {
        return height / 2 - 52 + i * 26;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Fx.begin(g, width, height, opened);
        int x = width / 2;
        Ui.round(g, x - 160, height / 2 - 100, 320, 214, Settings.panel());
        Ui.centered(g, font, message, x, height / 2 - 88, Settings.accent());
        Ui.centered(g, font, "Ready presets", x - 80, height / 2 - 66, Ui.GREY);
        Ui.centered(g, font, "My presets", x + 80, height / 2 - 66, Ui.GREY);
        for (int i = 0; i < READY.length; i++) {
            Ui.button(g, font, x - 150, rowY(i), 140, 22, READY[i], mouseX, mouseY);
        }
        for (int i = 0; i < 3; i++) {
            String label = "Load " + (i + 1) + (Settings.presets[i].isEmpty() ? " (empty)" : "");
            Ui.button(g, font, x + 10, rowY(i), 92, 22, label, mouseX, mouseY);
            Ui.button(g, font, x + 106, rowY(i), 44, 22, "Save", mouseX, mouseY);
        }
        Ui.button(g, font, x + 10, rowY(3), 140, 22, "Back", mouseX, mouseY);
        Ui.button(g, font, x - 150, rowY(5), 300, 18, "Use my last preset on this server", mouseX, mouseY);
        Ui.button(g, font, x - 150, rowY(4), 140, 22, "Copy my setup", mouseX, mouseY);
        Ui.button(g, font, x + 10, rowY(4), 140, 22, "Paste a setup", mouseX, mouseY);
        Fx.end(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int x = width / 2;
        double mx = event.x(), my = event.y();
        for (int i = 0; i < READY.length; i++) {
            if (!Ui.in(mx, my, x - 150, rowY(i), 140, 22)) continue;
            switch (i) {
                case 0 -> apply(EnumSet.of(Mod.FPS, Mod.PING, Mod.CPS, Mod.KEYS, Mod.ARMOR, Mod.EFFECTS,
                        Mod.TOTEMS, Mod.GAPPLES, Mod.PEARLS, Mod.SPRINT, Mod.ZOOM, Mod.SHULKER));
                case 1 -> apply(EnumSet.of(Mod.FPS, Mod.COORDS, Mod.DIRECTION, Mod.ARMOR, Mod.BIOME,
                        Mod.LIGHT, Mod.FOOD, Mod.SLOTS, Mod.ZOOM, Mod.SHULKER));
                case 2 -> apply(EnumSet.of(Mod.FPS, Mod.PING, Mod.CPS, Mod.KEYS, Mod.ARMOR, Mod.HELD,
                        Mod.PEARLS, Mod.SPRINT, Mod.ZOOM));
                default -> apply(EnumSet.noneOf(Mod.class));
            }
            message = READY[i] + " done";
            return true;
        }
        for (int i = 0; i < 3; i++) {
            if (Ui.in(mx, my, x + 106, rowY(i), 44, 22)) {
                Settings.presets[i] = Arrays.stream(Mod.values()).filter(m -> m.on)
                        .map(Mod::name).collect(Collectors.joining(","));
                Mod.save();
                message = "Saved to preset " + (i + 1);
                lastUsed = i;
                return true;
            }
            if (Ui.in(mx, my, x + 10, rowY(i), 92, 22) && !Settings.presets[i].isEmpty()) {
                loadPreset(i);
                lastUsed = i;
                message = "Preset " + (i + 1) + " loaded";
                return true;
            }
        }
        if (Ui.in(mx, my, x - 150, rowY(5), 300, 18)) {
            if (lastUsed < 0 || minecraft.getCurrentServer() == null) {
                message = "Load a preset on a server first";
            } else {
                Settings.serverPresets.setProperty(minecraft.getCurrentServer().ip, String.valueOf(lastUsed));
                Mod.save();
                message = "Preset " + (lastUsed + 1) + " will load on this server";
            }
            return true;
        }
        if (Ui.in(mx, my, x - 150, rowY(4), 140, 22)) {
            minecraft.keyboardHandler.setClipboard(Share.export());
            message = "Setup copied. Send it to a friend";
            return true;
        }
        if (Ui.in(mx, my, x + 10, rowY(4), 140, 22)) {
            message = Share.apply(minecraft.keyboardHandler.getClipboard()) ? "Setup applied" : "No setup in clipboard";
            return true;
        }
        if (Ui.in(mx, my, x + 10, rowY(3), 140, 22)) {
            minecraft.gui.setScreen(new ModMenuScreen(false));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
