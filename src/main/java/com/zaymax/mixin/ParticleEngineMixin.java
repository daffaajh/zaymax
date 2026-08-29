package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {

    @Inject(method = "makeParticle", at = @At("HEAD"), cancellable = true)
    private <T extends ParticleOptions> void zaymax$onMakeParticle(T particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, CallbackInfoReturnable<Particle> cir) {
        if (particleData == null) return;
        ZaymaxConfig cfg = ZaymaxConfig.get();

        // Distance Cull for particles beyond 32 blocks (saves massive CPU & GPU overhead)
        Entity cam = Minecraft.getInstance().getCameraEntity();
        if (cam != null) {
            double dx = cam.getX() - x;
            double dy = cam.getY() - y;
            double dz = cam.getZ() - z;
            if (dx * dx + dy * dy + dz * dz > 1024.0D) {
                cir.setReturnValue(null);
                return;
            }
        }

        if (!cfg.partExplosion && (particleData.getType() == ParticleTypes.EXPLOSION || particleData.getType() == ParticleTypes.EXPLOSION_EMITTER)) {
            cir.setReturnValue(null);
        } else if (!cfg.partWaterSplash && (particleData.getType() == ParticleTypes.SPLASH || particleData.getType() == ParticleTypes.RAIN || particleData.getType() == ParticleTypes.BUBBLE)) {
            cir.setReturnValue(null);
        } else if (!cfg.partSmoke && (particleData.getType() == ParticleTypes.SMOKE || particleData.getType() == ParticleTypes.LARGE_SMOKE || particleData.getType() == ParticleTypes.CAMPFIRE_COSY_SMOKE)) {
            cir.setReturnValue(null);
        } else if (!cfg.partCrit && (particleData.getType() == ParticleTypes.CRIT || particleData.getType() == ParticleTypes.ENCHANTED_HIT)) {
            cir.setReturnValue(null);
        } else if (!cfg.partEnchant && particleData.getType() == ParticleTypes.ENCHANT) {
            cir.setReturnValue(null);
        } else if (!cfg.partPotion && (particleData.getType() == ParticleTypes.EFFECT || particleData.getType() == ParticleTypes.INSTANT_EFFECT || particleData.getType() == ParticleTypes.WITCH)) {
            cir.setReturnValue(null);
        } else if (!cfg.partPortal && (particleData.getType() == ParticleTypes.PORTAL || particleData.getType() == ParticleTypes.REVERSE_PORTAL)) {
            cir.setReturnValue(null);
        } else if (!cfg.partRedstone && particleData.getType() == ParticleTypes.DUST) {
            cir.setReturnValue(null);
        } else if (!cfg.partDrip && (particleData.getType() == ParticleTypes.DRIPPING_WATER || particleData.getType() == ParticleTypes.DRIPPING_LAVA || particleData.getType() == ParticleTypes.DRIPPING_DRIPSTONE_WATER || particleData.getType() == ParticleTypes.DRIPPING_DRIPSTONE_LAVA)) {
            cir.setReturnValue(null);
        } else if (!cfg.partFirework && particleData.getType() == ParticleTypes.FIREWORK) {
            cir.setReturnValue(null);
        } else if (!cfg.partBlockBreak && particleData.getType() == ParticleTypes.BLOCK) {
            cir.setReturnValue(null);
        }
    }
}
