package com.zaymax.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.entity.PartEntity;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {

    @Inject(method = "renderEntity", at = @At("HEAD"), cancellable = true)
    private void zaymax$cullDistantEntities(
        Entity entity, double camX, double camY, double camZ,
        float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, CallbackInfo ci
    ) {
        ZaymaxConfig cfg = ZaymaxConfig.get();
        if (!cfg.entityCulling) {
            return;
        }
        // Never cull players, bosses, projectiles, multipart entities, or custom-named entities
        if (entity instanceof Player
            || entity instanceof Projectile
            || entity instanceof EnderDragon
            || entity instanceof EnderDragonPart
            || entity instanceof WitherBoss
            || entity instanceof Warden
            || entity instanceof ElderGuardian
            || entity instanceof PartEntity<?>
            || entity.hasCustomName()) {
            return;
        }

        double dx = entity.getX() - camX;
        double dy = entity.getY() - camY;
        double dz = entity.getZ() - camZ;
        double distSq = dx * dx + dy * dy + dz * dz;

        if (entity instanceof ItemEntity || entity instanceof ExperienceOrb) {
            double maxDist = cfg.itemCullDistance;
            if (distSq > maxDist * maxDist) {
                ci.cancel();
            }
            return;
        }

        if (entity instanceof Animal || entity instanceof AmbientCreature || entity instanceof WaterAnimal) {
            double maxDist = cfg.entityCullDistance;
            if (distSq > maxDist * maxDist) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
    private void zaymax$toggleClouds(
        PoseStack poseStack, Matrix4f projectionMatrix, float partialTick,
        double camX, double camY, double camZ, CallbackInfo ci
    ) {
        if (!ZaymaxConfig.get().renderClouds) {
            ci.cancel();
        }
    }

    @Inject(method = "renderSnowAndRain", at = @At("HEAD"), cancellable = true)
    private void zaymax$toggleWeather(
        LightTexture lightTexture, float partialTick,
        double camX, double camY, double camZ, CallbackInfo ci
    ) {
        if (!ZaymaxConfig.get().renderWeather) {
            ci.cancel();
        }
    }
}
