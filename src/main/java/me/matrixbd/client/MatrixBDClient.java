package me.matrixbd.client;

import net.fabricmc.api.ClientModInitializer;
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
    private static final int BG = 0xA0101020;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int CYAN = 0xFF00E5FF;

    private final ArrayDeque<Long> leftClicks = new ArrayDeque<>();
    private final ArrayDeque<Long> rightClicks = new ArrayDeque<>();
    private boolean leftWasDown, rightWasDown;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("matrixbdclient", "info"), this::draw);

        // Show our own title screen instead of the vanilla one
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.gui.screen() instanceof TitleScreen) {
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
        String title = "MATRIX BD CLIENT";
        g.fill(4, 4, 134, 20, BG);
        int x = 10;
        for (int i = 0; i < title.length(); i++) {
            String letter = String.valueOf(title.charAt(i));
            g.text(mc.font, letter, x, 8, rainbow(i * 150));
            x += mc.font.width(letter);
        }
        g.fill(4, 20, 134, 22, rainbow(0));

        int ping = 0;
        if (mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) ping = info.getLatency();
        }
        box(g, mc, 4, 26, "FPS", String.valueOf(mc.getFps()));
        box(g, mc, 4, 40, "PING", ping + " ms");
        box(g, mc, 4, 54, "CPS", leftClicks.size() + " | " + rightClicks.size());
        box(g, mc, 4, 68, "XYZ", (int) Math.floor(mc.player.getX()) + " "
                + (int) Math.floor(mc.player.getY()) + " " + (int) Math.floor(mc.player.getZ()));
        box(g, mc, 4, 82, "DIR", mc.player.getDirection().getName().toUpperCase());

        // Keystrokes
        int top = 100;
        key(g, mc, mc.options.keyUp, "W", 26, top, 20);
        key(g, mc, mc.options.keyLeft, "A", 4, top + 22, 20);
        key(g, mc, mc.options.keyDown, "S", 26, top + 22, 20);
        key(g, mc, mc.options.keyRight, "D", 48, top + 22, 20);
        key(g, mc, mc.options.keyAttack, "LMB", 4, top + 44, 31);
        key(g, mc, mc.options.keyUse, "RMB", 37, top + 44, 31);
        key(g, mc, mc.options.keyJump, "SPACE", 4, top + 66, 64);

        // Armor and held item, with durability bars
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        int y = g.guiHeight() / 2 - 45;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = mc.player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            int sx = g.guiWidth() - 22;
            g.fill(sx - 2, y - 1, sx + 18, y + 17, BG);
            g.item(stack, sx, y);
            g.itemDecorations(mc.font, stack, sx, y);
            y += 19;
        }
    }

    private void box(GuiGraphicsExtractor g, Minecraft mc, int x, int y, String name, String value) {
        g.fill(x, y, x + 130, y + 12, BG);
        g.fill(x, y, x + 2, y + 12, CYAN);
        g.text(mc.font, name, x + 6, y + 2, CYAN);
        g.text(mc.font, value, x + 36, y + 2, WHITE);
    }

    private void key(GuiGraphicsExtractor g, Minecraft mc, KeyMapping key, String label, int x, int y, int width) {
        boolean down = key.isDown();
        g.fill(x, y, x + width, y + 20, down ? 0xE000E5FF : BG);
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
