package me.matrixbd.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.ArrayDeque;

public class MatrixBDClient implements ClientModInitializer {
    private final ArrayDeque<Long> leftClicks = new ArrayDeque<>();
    private final ArrayDeque<Long> rightClicks = new ArrayDeque<>();
    private boolean leftWasDown, rightWasDown;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("matrixbdclient", "info"), this::draw);
    }

    private void draw(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        long now = System.currentTimeMillis();
        boolean left = mc.options.keyAttack.isDown();
        boolean right = mc.options.keyUse.isDown();
        if (left && !leftWasDown) leftClicks.add(now);
        if (right && !rightWasDown) rightClicks.add(now);
        leftWasDown = left;
        rightWasDown = right;
        while (!leftClicks.isEmpty() && now - leftClicks.peek() > 1000) leftClicks.poll();
        while (!rightClicks.isEmpty() && now - rightClicks.peek() > 1000) rightClicks.poll();

        String[] lines = {
                "MATRIX BD CLIENT",
                "FPS: " + mc.getFps(),
                "CPS: " + leftClicks.size() + " | " + rightClicks.size(),
                "XYZ: " + (int) Math.floor(mc.player.getX()) + " "
                        + (int) Math.floor(mc.player.getY()) + " "
                        + (int) Math.floor(mc.player.getZ())
        };
        graphics.fill(4, 4, 150, 10 + lines.length * 11, 0x90000000);
        for (int i = 0; i < lines.length; i++) {
            graphics.text(mc.font, lines[i], 9, 9 + i * 11, i == 0 ? 0xFF00E5FF : 0xFFFFFFFF);
        }
    }
}
