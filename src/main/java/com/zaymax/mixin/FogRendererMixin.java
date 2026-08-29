package com.zaymax.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class FogRendererMixin {

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void zaymax$onSetupFog(Camera camera, FogRenderer.FogMode fogMode, float renderDistance, boolean thickFog, float partialTick, CallbackInfo ci) {
        String mode = ZaymaxConfig.get().fogMode;
        if ("OFF".equalsIgnoreCase(mode)) {
            // Push fog infinitely far away so GPU skips rendering fog
            RenderSystem.setShaderFogStart(renderDistance * 16.0F);
            RenderSystem.setShaderFogEnd(renderDistance * 32.0F);
        } else if ("FAST".equalsIgnoreCase(mode)) {
            // Simple linear start/end at chunk boundary
            RenderSystem.setShaderFogStart(renderDistance * 0.85F);
            RenderSystem.setShaderFogEnd(renderDistance);
        }
        // FANCY uses vanilla default
    }
}
