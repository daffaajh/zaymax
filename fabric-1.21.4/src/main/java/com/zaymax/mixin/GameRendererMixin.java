package com.zaymax.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zaymax.config.ZaymaxConfig;
import com.zaymax.util.ZoomHandler;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void zaymax$disableHurtCam(PoseStack poseStack, float partialTicks, CallbackInfo ci) {
        if (ZaymaxConfig.get().noHurtCam) {
            ci.cancel();
        }
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void zaymax$applySmoothZoom(
            Camera activeRenderInfo,
            float partialTicks,
            boolean useFOVSetting,
            CallbackInfoReturnable<Float> cir
    ) {
        cir.setReturnValue(ZoomHandler.applyZoomFloat(cir.getReturnValue()));
    }
}
