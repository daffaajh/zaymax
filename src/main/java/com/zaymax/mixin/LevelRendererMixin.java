package com.zaymax.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {

    @Inject(method = "renderEntity", at = @At("HEAD"), cancellable = true)
    private void zaymax$onRenderEntity(Entity entity, double camX, double camY, double camZ, float partialTick, PoseStack poseStack, net.minecraft.client.renderer.MultiBufferSource bufferSource, CallbackInfo ci) {
        ZaymaxConfig cfg = ZaymaxConfig.get();
        if (cfg.entityCulling) {
            double dx = entity.getX() - camX;
            double dy = entity.getY() - camY;
            double dz = entity.getZ() - camZ;
            double distSq = dx * dx + dy * dy + dz * dz;

            if (cfg.extremePotatoMode) {
                // Pojav / Extreme Potato: aggressive 24-block cull on friendly / ambient / item frames / armor stands
                if (!entity.isMultipartEntity()) {
                    if (entity.getType().getCategory().isFriendly() && distSq > 576.0D) { // > 24 blocks
                        ci.cancel();
                        return;
                    }
                    if (distSq > 1600.0D) { // > 40 blocks for any other entity
                        ci.cancel();
                        return;
                    }
                }
            } else {
                // Standard cull distance
                if (!entity.isMultipartEntity() && entity.getType().getCategory().isFriendly() && distSq > 4096.0D) {
                    ci.cancel();
                }
            }
        }
    }

    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
    private void zaymax$onRenderClouds(PoseStack poseStack, Matrix4f projectionMatrix, float partialTick, double camX, double camY, double camZ, CallbackInfo ci) {
        if (!ZaymaxConfig.get().fastCloud) {
            ci.cancel();
        }
    }

    @Inject(method = "renderSnowAndRain", at = @At("HEAD"), cancellable = true)
    private void zaymax$onRenderSnowAndRain(LightTexture lightTexture, float partialTick, double camX, double camY, double camZ, CallbackInfo ci) {
        if (!ZaymaxConfig.get().renderWeather) {
            ci.cancel();
        }
    }
}
