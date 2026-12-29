package me.matrixbd.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/** Shulker Show: hold Shift over a shulker box to list everything inside. */
final class ShulkerPreview {
    static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (!Mod.SHULKER.on || !stack.getItem().getDescriptionId().contains("shulker_box")) return;
            ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
            if (contents == null) return;
            var window = Minecraft.getInstance().getWindow();
            if (!InputConstants.isKeyDown(window, 340) && !InputConstants.isKeyDown(window, 344)) {
                lines.add(Component.literal("Hold Shift to see inside").withStyle(ChatFormatting.AQUA));
                return;
            }
            NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
            contents.copyInto(items);
            lines.add(Component.literal("Inside:").withStyle(ChatFormatting.AQUA));
            for (ItemStack item : items) {
                if (item.isEmpty()) continue;
                lines.add(Component.literal(" " + item.getCount() + " x ").append(item.getHoverName())
                        .withStyle(ChatFormatting.GRAY));
            }
        });
    }
}
