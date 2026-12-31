package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import com.zaymax.util.ChunkBudgetManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {

    @Inject(method = "makeParticle", at = @At("HEAD"), cancellable = true)
    private void zaymax$filterParticles(
        ParticleOptions particleData, double x, double y, double z,
        double xSpeed, double ySpeed, double zSpeed,
        CallbackInfoReturnable<Particle> cir
    ) {
        ZaymaxConfig cfg = ZaymaxConfig.get();
        ParticleType<?> type = particleData.getType();

        if (!cfg.partExplosion && (type == ParticleTypes.EXPLOSION
            || type == ParticleTypes.EXPLOSION_EMITTER
            || type == ParticleTypes.POOF)) {
            cir.setReturnValue(null);
            return;
        }
        if (!cfg.partWaterSplash && (type == ParticleTypes.SPLASH
            || type == ParticleTypes.BUBBLE
            || type == ParticleTypes.BUBBLE_POP
            || type == ParticleTypes.BUBBLE_COLUMN_UP
            || type == ParticleTypes.CURRENT_DOWN
            || type == ParticleTypes.RAIN)) {
            cir.setReturnValue(null);
            return;
        }
        if (!cfg.partSmoke && (type == ParticleTypes.SMOKE
            || type == ParticleTypes.LARGE_SMOKE
            || type == ParticleTypes.CAMPFIRE_COSY_SMOKE
            || type == ParticleTypes.CAMPFIRE_SIGNAL_SMOKE
            || type == ParticleTypes.WHITE_ASH
            || type == ParticleTypes.ASH)) {
            cir.setReturnValue(null);
            return;
        }
        if (!cfg.partCrit && (type == ParticleTypes.CRIT || type == ParticleTypes.ENCHANTED_HIT)) {
            cir.setReturnValue(null);
            return;
        }
        if (!cfg.partEnchant && type == ParticleTypes.ENCHANT) {
            cir.setReturnValue(null);
            return;
        }
        if (!cfg.partPotion && (type == ParticleTypes.EFFECT
            || type == ParticleTypes.ENTITY_EFFECT
            || type == ParticleTypes.AMBIENT_ENTITY_EFFECT
            || type == ParticleTypes.INSTANT_EFFECT
            || type == ParticleTypes.WITCH)) {
            cir.setReturnValue(null);
            return;
        }
        if (!cfg.partPortal && (type == ParticleTypes.PORTAL || type == ParticleTypes.REVERSE_PORTAL)) {
            cir.setReturnValue(null);
            return;
        }
        if (!cfg.partRedstone && (type == ParticleTypes.DUST || type == ParticleTypes.DUST_COLOR_TRANSITION)) {
            cir.setReturnValue(null);
            return;
        }
        if (!cfg.partDrip && (type == ParticleTypes.DRIPPING_WATER
            || type == ParticleTypes.FALLING_WATER
            || type == ParticleTypes.DRIPPING_LAVA
            || type == ParticleTypes.FALLING_LAVA
            || type == ParticleTypes.LANDING_LAVA
            || type == ParticleTypes.DRIPPING_HONEY
            || type == ParticleTypes.FALLING_HONEY
            || type == ParticleTypes.LANDING_HONEY
            || type == ParticleTypes.DRIPPING_OBSIDIAN_TEAR
            || type == ParticleTypes.FALLING_OBSIDIAN_TEAR
            || type == ParticleTypes.LANDING_OBSIDIAN_TEAR)) {
            cir.setReturnValue(null);
            return;
        }
        if (!cfg.partFirework && (type == ParticleTypes.FIREWORK || type == ParticleTypes.FLASH)) {
            cir.setReturnValue(null);
            return;
        }
        if (!cfg.partBlockBreak && (type == ParticleTypes.BLOCK
            || type == ParticleTypes.ITEM
            || type == ParticleTypes.FALLING_DUST)) {
            cir.setReturnValue(null);
            return;
        }

        if (cfg.particleLimitEnabled && !type.getOverrideLimiter()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.gameRenderer != null && mc.gameRenderer.getMainCamera() != null) {
                Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
                double dx = x - cam.x;
                double dy = y - cam.y;
                double dz = z - cam.z;
                double maxDist = cfg.maxParticleDistance;
                if (dx * dx + dy * dy + dz * dz > maxDist * maxDist || !ChunkBudgetManager.allowParticleSpawn()) {
                    cir.setReturnValue(null);
                }
            }
        }
    }
}
