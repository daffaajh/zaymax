package com.zaymax.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void zaymax$safeTerrainFog(
            Camera camera,
            FogRenderer.FogMode fogMode,
            float farPlaneDistance,
            boolean shouldCreateFog,
            float partialTick,
            CallbackInfo ci
    ) {
        if (fogMode != FogRenderer.FogMode.FOG_TERRAIN) {
            return;
        }
        if (camera.getFluidInCamera() != FogType.NONE) {
            return;
        }
        if (camera.getEntity() instanceof LivingEntity living
                && (living.hasEffect(MobEffects.BLINDNESS) || living.hasEffect(MobEffects.DARKNESS))) {
            return;
        }

        String mode = ZaymaxConfig.get().fogMode;
        if ("TERRAIN_OFF".equals(mode)) {
            RenderSystem.setShaderFogStart(farPlaneDistance * 4.0f);
            RenderSystem.setShaderFogEnd(farPlaneDistance * 8.0f);
        } else if ("FAST".equals(mode)) {
            RenderSystem.setShaderFogStart(farPlaneDistance * 0.75f);
            RenderSystem.setShaderFogEnd(farPlaneDistance);
        }
    }
}
