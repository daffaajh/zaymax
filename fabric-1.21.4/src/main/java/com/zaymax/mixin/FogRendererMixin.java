package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {

    @Inject(method = "setupFog", at = @At("RETURN"), cancellable = true)
    private static void zaymax$safeTerrainFog(
            Camera camera,
            FogRenderer.FogMode fogMode,
            Vector4f fogColor,
            float renderDistance,
            boolean isFoggy,
            float partialTick,
            CallbackInfoReturnable<FogParameters> cir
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

        FogParameters original = cir.getReturnValue();
        if (original == null) {
            return;
        }

        String mode = ZaymaxConfig.get().fogMode;
        if ("TERRAIN_OFF".equals(mode)) {
            cir.setReturnValue(new FogParameters(
                    renderDistance * 4.0f,
                    renderDistance * 8.0f,
                    original.shape(),
                    original.red(),
                    original.green(),
                    original.blue(),
                    original.alpha()
            ));
        } else if ("FAST".equals(mode)) {
            cir.setReturnValue(new FogParameters(
                    renderDistance * 0.75f,
                    renderDistance,
                    original.shape(),
                    original.red(),
                    original.green(),
                    original.blue(),
                    original.alpha()
            ));
        }
    }
}
