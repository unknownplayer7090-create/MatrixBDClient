package me.matrixbd.client;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

/** Counts your hits in a row. It ends after 3 seconds without a hit, or when you get hurt. */
final class Combat {
    static int combo;
    private static long lastHit;

    static void register() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && player == Minecraft.getInstance().player && entity instanceof LivingEntity) {
                combo++;
                lastHit = System.currentTimeMillis();
            }
            return InteractionResult.PASS;
        });
    }

    static void tick(Minecraft mc) {
        if (mc.player == null || mc.player.hurtTime > 0 || System.currentTimeMillis() - lastHit > 3000) combo = 0;
    }
}
