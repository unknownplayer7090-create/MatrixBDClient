package me.matrixbd.client;

import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.minecraft.tags.BlockTags;

/** Counts the blocks you break, in all worlds together. */
final class Mining {
    static void register() {
        ClientPlayerBlockBreakEvents.AFTER.register((level, player, pos, state) -> {
            Settings.blocksMined++;
            if (state.is(BlockTags.LOGS)) Settings.woodMined++;
            if (state.is(BlockTags.BASE_STONE_OVERWORLD) || state.getBlock().getDescriptionId().contains("cobble")) {
                Settings.stoneMined++;
            }
            // not saved on every block, to keep the disk quiet
            if (Settings.blocksMined % 25 == 0) Mod.save();
        });
    }
}
