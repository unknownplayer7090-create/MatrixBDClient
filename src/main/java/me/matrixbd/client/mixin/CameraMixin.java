package me.matrixbd.client.mixin;

import me.matrixbd.client.Freelook;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Redirect(method = "alignWithEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"))
    private void matrixbd$freelook(Camera camera, float yaw, float pitch) {
        if (Freelook.active) {
            setRotation(Freelook.yaw, Freelook.pitch);
        } else {
            setRotation(yaw, pitch);
        }
    }
}
