package me.matrixbd.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import org.lwjgl.glfw.GLFW;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screens.TitleScreen;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.awt.Color;
import java.util.ArrayDeque;

public class MatrixBDClient implements ClientModInitializer {
    private static final int WHITE = 0xFFFFFFFF;

    private final ArrayDeque<Long> leftClicks = new ArrayDeque<>();
    private final ArrayDeque<Long> rightClicks = new ArrayDeque<>();
    private boolean leftWasDown, rightWasDown;
    private boolean shiftWasDown, sprinting;

    @Override
    public void onInitializeClient() {
        Mod.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Right Shift opens the mod menu
            boolean shift = InputConstants.isKeyDown(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
            if (shift && !shiftWasDown && client.player != null && client.gui.screen() == null) {
                client.gui.setScreen(new LauncherScreen());
            }
            shiftWasDown = shift;

            if (Mod.AUTO_SPRINT.on && client.player != null) {
                client.options.keySprint.setDown(true);
                sprinting = true;
            } else if (sprinting) {
                client.options.keySprint.setDown(false);
                sprinting = false;
            }
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("matrixbdclient", "info"), this::draw);

        // Show our own title screen instead of the vanilla one
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (Settings.titleScreen && client.gui.screen() instanceof TitleScreen) {
                client.gui.setScreen(new MatrixTitleScreen());
            }
        });
    }

    private static int rainbow(int offset) {
        float hue = ((System.currentTimeMillis() + offset) % 4000) / 4000f;
        return 0xFF000000 | Color.HSBtoRGB(hue, 0.7f, 1f);
    }

    private void draw(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        countClicks(mc);

        // Title with moving rainbow letters
        g.pose().pushMatrix();
        g.pose().translate(Settings.hudX, Settings.hudY);

        if (Settings.showName) {
            String title = "MATRIX BD CLIENT";
            g.fill(4, 4, 134, 20, Settings.hudBackground());
            int x = 10;
            for (int i = 0; i < title.length(); i++) {
                String letter = String.valueOf(title.charAt(i));
                g.text(mc.font, letter, x, 8, Settings.rainbowTitle ? rainbow(i * 150) : Settings.accent());
                x += mc.font.width(letter);
            }
            g.fill(4, 20, 134, 22, Settings.rainbowTitle ? rainbow(0) : Settings.accent());
        }

        int ping = 0;
        if (mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) ping = info.getLatency();
        }
        int y = Settings.showName ? 26 : 4;
        if (Mod.FPS.on) y = row(g, mc, y, "FPS", String.valueOf(mc.getFps()));
        if (Mod.PING.on) y = row(g, mc, y, "PING", ping + " ms");
        if (Mod.CPS.on) y = row(g, mc, y, "CPS", leftClicks.size() + " | " + rightClicks.size());
        if (Mod.COORDINATES.on) y = row(g, mc, y, "XYZ", (int) Math.floor(mc.player.getX()) + " "
                + (int) Math.floor(mc.player.getY()) + " " + (int) Math.floor(mc.player.getZ()));
        if (Mod.DIRECTION.on) y = row(g, mc, y, "DIR", mc.player.getDirection().getName().toUpperCase());
        if (Mod.CLOCK.on) y = row(g, mc, y, "TIME", LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a")));
        if (Mod.MEMORY.on) {
            Runtime r = Runtime.getRuntime();
            y = row(g, mc, y, "RAM", (r.totalMemory() - r.freeMemory()) / 1048576 + " MB");
        }

        // Keystrokes
        if (Mod.KEYSTROKES.on) {
            int top = y + 4;
            key(g, mc, mc.options.keyUp, "W", 26, top, 20);
            key(g, mc, mc.options.keyLeft, "A", 4, top + 22, 20);
            key(g, mc, mc.options.keyDown, "S", 26, top + 22, 20);
            key(g, mc, mc.options.keyRight, "D", 48, top + 22, 20);
            key(g, mc, mc.options.keyAttack, "LMB", 4, top + 44, 31);
            key(g, mc, mc.options.keyUse, "RMB", 37, top + 44, 31);
            key(g, mc, mc.options.keyJump, "SPACE", 4, top + 66, 64);
        }

        g.pose().popMatrix();
        if (!Mod.ARMOR.on) return;
        // Armor and held item, with durability bars
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        int armorY = g.guiHeight() / 2 - 45;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = mc.player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            int sx = g.guiWidth() - 22;
            g.fill(sx - 2, armorY - 1, sx + 18, armorY + 17, Settings.hudBackground());
            g.item(stack, sx, armorY);
            g.itemDecorations(mc.font, stack, sx, armorY);
            armorY += 19;
        }
    }

    private int row(GuiGraphicsExtractor g, Minecraft mc, int y, String name, String value) {
        box(g, mc, 4, y, name, value);
        return y + 14;
    }

    private void box(GuiGraphicsExtractor g, Minecraft mc, int x, int y, String name, String value) {
        g.fill(x, y, x + 130, y + 12, Settings.hudBackground());
        g.fill(x, y, x + 2, y + 12, Settings.accent());
        g.text(mc.font, name, x + 6, y + 2, Settings.accent());
        g.text(mc.font, value, x + 36, y + 2, WHITE);
    }

    private void key(GuiGraphicsExtractor g, Minecraft mc, KeyMapping key, String label, int x, int y, int width) {
        boolean down = key.isDown();
        g.fill(x, y, x + width, y + 20, down ? Settings.accent() : Settings.hudBackground());
        g.text(mc.font, label, x + (width - mc.font.width(label)) / 2, y + 6, down ? 0xFF000000 : WHITE);
    }

    private void countClicks(Minecraft mc) {
        long now = System.currentTimeMillis();
        boolean left = mc.options.keyAttack.isDown();
        boolean right = mc.options.keyUse.isDown();
        if (left && !leftWasDown) leftClicks.add(now);
        if (right && !rightWasDown) rightClicks.add(now);
        leftWasDown = left;
        rightWasDown = right;
        while (!leftClicks.isEmpty() && now - leftClicks.peek() > 1000) leftClicks.poll();
        while (!rightClicks.isEmpty() && now - rightClicks.peek() > 1000) rightClicks.poll();
    }
}
