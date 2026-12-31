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
public class FogRendererMixin {

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void zaymax$adjustTerrainFog(
        Camera camera, FogRenderer.FogMode fogMode, float farPlaneDistance,
        boolean shouldCreateFog, float partialTick, CallbackInfo ci
    ) {
        if (fogMode != FogRenderer.FogMode.FOG_TERRAIN) {
            return;
        }
        // Never override fluid fog (lava, water, powder snow)
        if (camera.getFluidInCamera() != FogType.NONE) {
            return;
        }
        // Never override blindness or darkness effects
        if (camera.getEntity() instanceof LivingEntity living
            && (living.hasEffect(MobEffects.BLINDNESS) || living.hasEffect(MobEffects.DARKNESS))) {
            return;
        }

        String mode = ZaymaxConfig.get().fogMode;
        if ("TERRAIN_OFF".equals(mode)) {
            RenderSystem.setShaderFogStart(farPlaneDistance * 4.0f);
            RenderSystem.setShaderFogEnd(farPlaneDistance * 6.0f);
        } else if ("FAST".equals(mode)) {
            RenderSystem.setShaderFogStart(farPlaneDistance * 0.75f);
            RenderSystem.setShaderFogEnd(farPlaneDistance);
        }
    }
}
