package me.matrixbd.client;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ParticleStatus;

/** Video settings that matter most for FPS. All of them are normal Minecraft options. */
public class OptimizeScreen extends Screen {
    private static final String[] NAMES = {"Render distance", "Simulation distance", "Max FPS", "VSync",
            "Clouds", "Particles", "Entity shadows", "Smooth lighting", "Biome blend", "Entity distance",
            "View bobbing"};

    public OptimizeScreen() {
        super(Component.literal("Optimize"));
    }

    private String value(int i) {
        Options o = minecraft.options;
        return switch (i) {
            case 0 -> String.valueOf(o.renderDistance().get());
            case 1 -> String.valueOf(o.simulationDistance().get());
            case 2 -> o.framerateLimit().get() >= 260 ? "Unlimited" : String.valueOf(o.framerateLimit().get());
            case 3 -> onOff(o.enableVsync().get());
            case 4 -> o.cloudStatus().get().name();
            case 5 -> o.particles().get().name();
            case 6 -> onOff(o.entityShadows().get());
            case 7 -> onOff(o.ambientOcclusion().get());
            case 8 -> String.valueOf(o.biomeBlendRadius().get());
            case 9 -> Math.round(o.entityDistanceScaling().get() * 100) + "%";
            default -> onOff(o.bobView().get());
        };
    }

    private static String onOff(boolean b) {
        return b ? "On" : "Off";
    }

    private void change(int i) {
        Options o = minecraft.options;
        switch (i) {
            case 0 -> o.renderDistance().set(o.renderDistance().get() >= 16 ? 4 : o.renderDistance().get() + 2);
            case 1 -> o.simulationDistance().set(o.simulationDistance().get() >= 12 ? 5 : o.simulationDistance().get() + 1);
            case 2 -> o.framerateLimit().set(o.framerateLimit().get() >= 260 ? 60 : Math.min(260, o.framerateLimit().get() + 40));
            case 3 -> o.enableVsync().set(!o.enableVsync().get());
            case 4 -> o.cloudStatus().set(CloudStatus.values()[(o.cloudStatus().get().ordinal() + 1) % CloudStatus.values().length]);
            case 5 -> o.particles().set(ParticleStatus.values()[(o.particles().get().ordinal() + 1) % ParticleStatus.values().length]);
            case 6 -> o.entityShadows().set(!o.entityShadows().get());
            case 7 -> o.ambientOcclusion().set(!o.ambientOcclusion().get());
            case 8 -> o.biomeBlendRadius().set((o.biomeBlendRadius().get() + 1) % 8);
            case 9 -> o.entityDistanceScaling().set(o.entityDistanceScaling().get() >= 1.0 ? 0.5 : o.entityDistanceScaling().get() + 0.25);
            default -> o.bobView().set(!o.bobView().get());
        }
    }

    private void boost() {
        Options o = minecraft.options;
        o.renderDistance().set(8);
        o.simulationDistance().set(5);
        o.framerateLimit().set(260);
        o.enableVsync().set(false);
        o.cloudStatus().set(CloudStatus.OFF);
        o.particles().set(ParticleStatus.MINIMAL);
        o.entityShadows().set(false);
        o.ambientOcclusion().set(false);
        o.biomeBlendRadius().set(0);
        o.entityDistanceScaling().set(0.75);
    }

    private int bx(int i) {
        return width / 2 - 182 + (i % 2) * 184;
    }

    private int by(int i) {
        return height / 2 - 76 + (i / 2) * 26;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Ui.round(g, width / 2 - 192, height / 2 - 106, 384, 212, 0xF0121219);
        Ui.centered(g, font, "Optimize  |  FPS: " + minecraft.getFps(), width / 2, height / 2 - 94, Settings.accent());
        for (int i = 0; i < NAMES.length; i++) {
            Ui.button(g, font, bx(i), by(i), 180, 22, NAMES[i] + ": " + value(i), mouseX, mouseY);
        }
        Ui.button(g, font, bx(11), by(11), 180, 22, "BOOST FPS (one click)", mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i <= NAMES.length; i++) {
            if (Ui.in(event.x(), event.y(), bx(i), by(i), 180, 22)) {
                if (i == NAMES.length) boost();
                else change(i);
                minecraft.options.save();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
