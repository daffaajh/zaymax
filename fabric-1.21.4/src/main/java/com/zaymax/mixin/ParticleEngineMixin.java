package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import com.zaymax.util.ChunkBudgetManager;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {

    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void zaymax$filterParticles(
            ParticleOptions particleData,
            double x,
            double y,
            double z,
            double xSpeed,
            double ySpeed,
            double zSpeed,
            CallbackInfoReturnable<Particle> cir
    ) {
        ZaymaxConfig cfg = ZaymaxConfig.get();
        ParticleType<?> type = particleData.getType();

        if (zaymax$isDisabledType(cfg, type)) {
            cir.setReturnValue(null);
            return;
        }

        if (cfg.particleLimitEnabled && !type.getOverrideLimiter()) {
            Minecraft mc = Minecraft.getInstance();
            Camera cam = mc.gameRenderer.getMainCamera();
            Vec3 camPos = cam.getPosition();
            double dx = x - camPos.x;
            double dy = y - camPos.y;
            double dz = z - camPos.z;
            double maxDist = cfg.maxParticleDistance;
            if (dx * dx + dy * dy + dz * dz > maxDist * maxDist || !ChunkBudgetManager.allowParticleSpawn()) {
                cir.setReturnValue(null);
            }
        }
    }

    @Unique
    private static boolean zaymax$isDisabledType(ZaymaxConfig cfg, ParticleType<?> type) {
        if (!cfg.partExplosion && (type == ParticleTypes.EXPLOSION || type == ParticleTypes.EXPLOSION_EMITTER)) {
            return true;
        }
        if (!cfg.partWaterSplash && (type == ParticleTypes.SPLASH || type == ParticleTypes.BUBBLE || type == ParticleTypes.FISHING)) {
            return true;
        }
        if (!cfg.partSmoke && (type == ParticleTypes.SMOKE || type == ParticleTypes.LARGE_SMOKE
                || type == ParticleTypes.CAMPFIRE_COSY_SMOKE || type == ParticleTypes.CAMPFIRE_SIGNAL_SMOKE
                || type == ParticleTypes.WHITE_SMOKE)) {
            return true;
        }
        if (!cfg.partCrit && (type == ParticleTypes.CRIT || type == ParticleTypes.ENCHANTED_HIT)) {
            return true;
        }
        if (!cfg.partEnchant && type == ParticleTypes.ENCHANT) {
            return true;
        }
        if (!cfg.partPotion && (type == ParticleTypes.ENTITY_EFFECT || type == ParticleTypes.EFFECT
                || type == ParticleTypes.INSTANT_EFFECT || type == ParticleTypes.WITCH)) {
            return true;
        }
        if (!cfg.partPortal && (type == ParticleTypes.PORTAL || type == ParticleTypes.REVERSE_PORTAL)) {
            return true;
        }
        if (!cfg.partRedstone && (type == ParticleTypes.DUST || type == ParticleTypes.DUST_COLOR_TRANSITION)) {
            return true;
        }
        if (!cfg.partDrip && (type == ParticleTypes.DRIPPING_WATER || type == ParticleTypes.FALLING_WATER
                || type == ParticleTypes.DRIPPING_LAVA || type == ParticleTypes.FALLING_LAVA
                || type == ParticleTypes.LANDING_LAVA || type == ParticleTypes.DRIPPING_HONEY
                || type == ParticleTypes.FALLING_HONEY || type == ParticleTypes.LANDING_HONEY
                || type == ParticleTypes.DRIPPING_OBSIDIAN_TEAR || type == ParticleTypes.FALLING_OBSIDIAN_TEAR
                || type == ParticleTypes.LANDING_OBSIDIAN_TEAR)) {
            return true;
        }
        if (!cfg.partFirework && type == ParticleTypes.FIREWORK) {
            return true;
        }
        return !cfg.partBlockBreak && type == ParticleTypes.BLOCK;
    }
}
