package me.matrixbd.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class MatrixBDClient implements ClientModInitializer {
    private boolean shiftWasDown, sprinting, brightened;
    private Integer normalFov;
    private double lastX, lastZ;

    @Override
    public void onInitializeClient() {
        Mod.load();
        ShulkerPreview.register();

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("matrixbdclient", "hud"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null || mc.gui.screen() instanceof MoveHudScreen) return;
            Hud.countClicks(mc);
            if (Mod.DOT.on) {
                int cx = g.guiWidth() / 2;
                int cy = g.guiHeight() / 2;
                g.fill(cx - 1, cy - 1, cx + 1, cy + 1, Settings.accent());
            }
            for (Mod m : Mod.values()) {
                if (m.hud && m.on) Hud.draw(m, g, mc, false);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (Settings.titleScreen && client.gui.screen() instanceof TitleScreen) {
            client.gui.setScreen(new MatrixTitleScreen());
        }

        boolean playing = client.player != null && client.gui.screen() == null;

        // Right Shift opens the menu
        boolean shift = InputConstants.isKeyDown(client.getWindow(), Settings.menuKey);
        if (shift && !shiftWasDown && playing) client.gui.setScreen(new LauncherScreen());
        shiftWasDown = shift;

        // Zoom while C is held, then put the old FOV back
        boolean zoom = Mod.ZOOM.on && playing && InputConstants.isKeyDown(client.getWindow(), Settings.zoomKey);
        if (zoom && normalFov == null) {
            normalFov = client.options.fov().get();
            client.options.fov().set(30);
        } else if (!zoom && normalFov != null) {
            client.options.fov().set(normalFov);
            normalFov = null;
        }

        // Fullbright: a night vision that only this client sees. A real potion is never removed.
        if (client.player != null) {
            MobEffectInstance vision = client.player.getEffect(MobEffects.NIGHT_VISION);
            if (Mod.FULLBRIGHT.on && vision == null) {
                client.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,
                        MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
                brightened = true;
            } else if (!Mod.FULLBRIGHT.on && brightened) {
                if (vision != null && vision.isInfiniteDuration()) client.player.removeEffect(MobEffects.NIGHT_VISION);
                brightened = false;
            }
        }

        if (client.player != null) {
            Freelook.update(client, Mod.FREELOOK.on && playing
                    && InputConstants.isKeyDown(client.getWindow(), Settings.freelookKey));
        } else {
            Freelook.active = false;
        }

        if (Mod.SPRINT.on && playing) {
            client.options.keySprint.setDown(true);
            sprinting = true;
        } else if (sprinting) {
            client.options.keySprint.setDown(false);
            sprinting = false;
        }

        if (client.player != null) {
            Hud.speed = Math.hypot(client.player.getX() - lastX, client.player.getZ() - lastZ) * 20;
            lastX = client.player.getX();
            lastZ = client.player.getZ();
        }
    }
}
