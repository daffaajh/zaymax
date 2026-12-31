package com.zaymax.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zaymax.ZoomHandler;
import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void zaymax$disableHurtCam(PoseStack poseStack, float partialTicks, CallbackInfo ci) {
        if (ZaymaxConfig.get().noHurtCam) {
            ci.cancel();
        }
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void zaymax$applyZoomFov(
        Camera activeRenderInfo, float partialTicks, boolean useFOVSetting,
        CallbackInfoReturnable<Double> cir
    ) {
        if (useFOVSetting) {
            double baseFov = cir.getReturnValue();
            double zoomed = ZoomHandler.modifyFov(baseFov);
            if (zoomed != baseFov) {
                cir.setReturnValue(zoomed);
            }
        }
    }
}
