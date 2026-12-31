package com.zaymax.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Inject(method = "renderEntity", at = @At("HEAD"), cancellable = true)
    private void zaymax$safeEntityCull(
            Entity entity,
            double camX,
            double camY,
            double camZ,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            CallbackInfo ci
    ) {
        ZaymaxConfig cfg = ZaymaxConfig.get();
        if (!cfg.entityCulling) {
            return;
        }
        if (entity instanceof Player
                || entity instanceof EnderDragon
                || entity instanceof WitherBoss
                || entity instanceof Projectile
                || entity instanceof Display
                || entity.hasCustomName()) {
            return;
        }

        double maxDist = (entity instanceof ItemEntity || entity instanceof ExperienceOrb)
                ? cfg.itemCullDistance
                : cfg.entityCullDistance;
        if (entity.distanceToSqr(camX, camY, camZ) > maxDist * maxDist) {
            ci.cancel();
        }
    }
}
