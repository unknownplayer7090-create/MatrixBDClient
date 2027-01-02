package me.matrixbd.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffects;

/** Small bridge for the mixins. */
public final class Features {
    private static final Style BADGE = Style.EMPTY.withFont(
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("matrixbdclient", "badge")));

    // Adds our logo in front of your own name in the Tab list. Only you can see it.
    public static Component badge(PlayerInfo player, Component name) {
        Minecraft mc = Minecraft.getInstance();
        if (!Mod.TAB_BADGE.on || mc.player == null || !player.getProfile().id().equals(mc.player.getUUID())) return name;
        return Component.empty()
                .append(Component.literal("\uE000 ").withStyle(BADGE.withColor(0xFFFFFF))).append(name);
    }

    // Only normal distance fog is removed: blindness, darkness, lava and water stay as they are
    public static boolean noFog() {
        Minecraft mc = Minecraft.getInstance();
        return Mod.NO_FOG.on && mc.player != null && !mc.player.isUnderWater() && !mc.player.isInLava()
                && !mc.player.hasEffect(MobEffects.BLINDNESS) && !mc.player.hasEffect(MobEffects.DARKNESS)
                && mc.player.getTicksFrozen() == 0;
    }
}
