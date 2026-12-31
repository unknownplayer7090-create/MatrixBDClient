package me.matrixbd.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffects;

/** Small bridge for the mixins. */
public final class Features {
    // Only normal distance fog is removed: blindness, darkness, lava and water stay as they are
    public static boolean noFog() {
        Minecraft mc = Minecraft.getInstance();
        return Mod.NO_FOG.on && mc.player != null && !mc.player.isUnderWater() && !mc.player.isInLava()
                && !mc.player.hasEffect(MobEffects.BLINDNESS) && !mc.player.hasEffect(MobEffects.DARKNESS)
                && mc.player.getTicksFrozen() == 0;
    }
}
