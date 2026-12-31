package me.matrixbd.client.mixin;

import me.matrixbd.client.Features;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class FogMixin {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void matrixbd$noFog(CallbackInfoReturnable<FogData> info) {
        if (Features.noFog() && info.getReturnValue() != null) {
            FogData fog = info.getReturnValue();
            fog.renderDistanceStart = 100000f;
            fog.renderDistanceEnd = 110000f;
            fog.environmentalStart = 100000f;
            fog.environmentalEnd = 110000f;
        }
    }
}
