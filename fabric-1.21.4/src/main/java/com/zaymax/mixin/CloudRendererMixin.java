package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.renderer.CloudRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CloudRenderer.class)
public abstract class CloudRendererMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void zaymax$toggleClouds(CallbackInfo ci) {
        if (!ZaymaxConfig.get().renderClouds) {
            ci.cancel();
        }
    }
}
