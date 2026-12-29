package me.matrixbd.client.mixin;

import me.matrixbd.client.Freelook;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    // While freelook is held, the mouse turns the camera instead of the player
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void matrixbd$freelook(double x, double y, CallbackInfo info) {
        if (Freelook.active && (Object) this == Minecraft.getInstance().player) {
            Freelook.turn(x, y);
            info.cancel();
        }
    }
}
