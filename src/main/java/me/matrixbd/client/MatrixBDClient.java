package me.matrixbd.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class MatrixBDClient implements ClientModInitializer {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("matrixbdclient", "logo.png");
    static boolean vanillaMenu;
    private final boolean[] keyWasDown = new boolean[Mod.values().length];
    private boolean sneaking, wasDead;
    private String server = "";
    private long lastBreak = System.currentTimeMillis();
    private final boolean[] macroDown = new boolean[2];
    private boolean shiftWasDown, sprinting, brightened;
    private Integer normalFov;
    private double lastX, lastZ;

    @Override
    public void onInitializeClient() {
        Mod.load();
        Waypoints.load();
        Combat.register();
        Mining.register();
        UpdateCheck.start();
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) Tools.message(message.getString());
        });
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, time) ->
                Tools.message(message.getString()));
        HudElementRegistry.replaceElement(VanillaHudElements.BOSS_BAR, original -> (g, delta) -> {
            if (!Mod.NO_BOSSBAR.on) original.extractRenderState(g, delta);
        });
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {
            if (!Mod.CHAT_TIME.on || overlay) return message;
            String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            return Component.literal("[" + time + "] ").withStyle(ChatFormatting.GRAY).append(message);
        });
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
            if (Mod.LOW_ARMOR.on) lowArmor(g, mc);
            Tools.drawPopup(g, mc);
            if (Mod.LOW_FOOD.on && mc.player.getFoodData().getFoodLevel() <= 6) {
                Ui.centered(g, mc.font, "HUNGRY! Eat something", g.guiWidth() / 2, g.guiHeight() / 2 + 32, 0xFFFFA030);
            }
            ItemStack held = mc.player.getMainHandItem();
            if (Mod.LOW_TOOL.on && held.isDamageableItem()
                    && held.getDamageValue() * 100 / held.getMaxDamage() >= 90) {
                Ui.centered(g, mc.font, "TOOL ALMOST BROKEN!", g.guiWidth() / 2, g.guiHeight() / 2 + 44, 0xFFFF4040);
            }

            // First-time guide, shown until the menu has been opened once
            if (!Settings.seenGuide && Settings.menuKey > 0) {
                String key = InputConstants.Type.KEYSYM.getOrCreate(Settings.menuKey).getDisplayName().getString();
                String help = "Welcome! Press " + key + " to open the MatrixBD menu";
                int hw = mc.font.width(help);
                Ui.round(g, g.guiWidth() / 2 - hw / 2 - 8, 30, hw + 16, 18, 0xE0121219);
                g.text(mc.font, help, g.guiWidth() / 2 - hw / 2, 35, Settings.accent());
            }

            // Watermark: always in the bottom right corner, "MatrixBD" in bold
            Component brand = Component.literal("MatrixBD").withStyle(ChatFormatting.BOLD);
            int bw = mc.font.width(brand);
            int bx = g.guiWidth() - bw - mc.font.width(" Client") - 28;
            int by = g.guiHeight() - 24;
            g.blit(RenderPipelines.GUI_TEXTURED, LOGO, bx, by, 0.0f, 0.0f, 22, 22, 22, 22);
            float hue = (System.currentTimeMillis() % 4000) / 4000f;
            g.text(mc.font, brand, bx + 25, by + 7, Settings.rainbowTitle
                    ? 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.5f, 1f) : Settings.accent());
            g.text(mc.font, " Client", bx + 25 + bw, by + 7, Ui.WHITE);
        });

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (Mod.CROSSHAIR.on && mc.options.getCameraType().isFirstPerson()) {
                Crosshair.draw(g);
            } else {
                original.extractRenderState(g, delta);
            }
        });
        HudElementRegistry.replaceElement(VanillaHudElements.SCOREBOARD, original -> (g, delta) -> {
            if (!Mod.NO_SCOREBOARD.on) original.extractRenderState(g, delta);
        });

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (client.level != null) vanillaMenu = false;
        if (Settings.titleScreen && !vanillaMenu && client.gui.screen() instanceof TitleScreen) {
            client.gui.setScreen(new MatrixTitleScreen());
        }

        boolean playing = client.player != null && client.gui.screen() == null;

        // Right Shift opens the menu
        boolean shift = InputConstants.isKeyDown(client.getWindow(), Settings.menuKey);
        if (shift && !shiftWasDown && playing) {
            client.gui.setScreen(new LauncherScreen());
            if (!Settings.seenGuide) {
                Settings.seenGuide = true;
                Mod.save();
            }
        }
        shiftWasDown = shift;

        // Zoom while C is held, then put the old FOV back
        boolean zoom = Mod.ZOOM.on && playing && Settings.zoomKey > 0 && InputConstants.isKeyDown(client.getWindow(), Settings.zoomKey);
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
                    && Settings.freelookKey > 0 && InputConstants.isKeyDown(client.getWindow(), Settings.freelookKey));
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

        // Keybinds that switch single mods on and off
        boolean changed = false;
        for (Mod m : Mod.values()) {
            boolean down = (m == Mod.SPRINT || m == Mod.SNEAK || m == Mod.FULLBRIGHT) && m.key > 0 && InputConstants.isKeyDown(client.getWindow(), m.key);
            if (down && !keyWasDown[m.ordinal()] && playing) {
                m.on = !m.on;
                changed = true;
            }
            keyWasDown[m.ordinal()] = down;
        }
        if (changed) Mod.save();

        if (Mod.SNEAK.on && playing) {
            client.options.keyShift.setDown(true);
            sneaking = true;
        } else if (sneaking) {
            client.options.keyShift.setDown(false);
            sneaking = false;
        }

        boolean dead = client.player != null && client.level != null && client.player.isDeadOrDying();
        if (dead && !wasDead) {
            Tools.deaths++;
            if (Mod.DEATH_POINT.on) Waypoints.addDeath(client);
        }
        wasDead = dead;

        Combat.tick(client);
        Tools.tick();

        for (int i = 0; i < 2; i++) {
            boolean down = Settings.macroKeys[i] > 0 && InputConstants.isKeyDown(client.getWindow(), Settings.macroKeys[i]);
            if (down && !macroDown[i] && playing && !Settings.macroCommands[i].isEmpty()) {
                client.player.connection.sendCommand(Settings.macroCommands[i]);
            }
            macroDown[i] = down;
        }
        if (System.currentTimeMillis() - lastBreak > 3_600_000) {
            lastBreak = System.currentTimeMillis();
            if (Mod.BREAK_REMINDER.on) Tools.popup("One hour played. Take a short break!");
        }

        // A preset linked to a server loads when you join it
        String ip = client.level != null && client.getCurrentServer() != null ? client.getCurrentServer().ip : "";
        if (!ip.equals(server)) {
            server = ip;
            String index = Settings.serverPresets.getProperty(ip);
            if (index != null) {
                int i = Integer.parseInt(index);
                if (i >= 0 && i < 3 && !Settings.presets[i].isEmpty()) MoreScreen.loadPreset(i);
            }
        }
        YouTube.tick();
        if (client.player != null && client.level != null) Cosmetics.tick(client);

        if (client.player != null) {
            Hud.speed = Math.hypot(client.player.getX() - lastX, client.player.getZ() - lastZ) * 20;
            if (Hud.speed < 100) Hud.topSpeed = Math.max(Hud.topSpeed, Hud.speed);
            lastX = client.player.getX();
            lastZ = client.player.getZ();
        }
    }

    private static void lowArmor(GuiGraphicsExtractor g, Minecraft mc) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = mc.player.getItemBySlot(slot);
            if (stack.isDamageableItem() && stack.getDamageValue() * 100 / stack.getMaxDamage() >= 90) {
                Ui.centered(g, mc.font, "LOW ARMOR!", g.guiWidth() / 2, g.guiHeight() / 2 + 20, 0xFFFF4040);
                return;
            }
        }
    }
}
