package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {

    public LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "aiStep", at = @At("HEAD"), cancellable = true)
    private void zaymax$onAiStep(CallbackInfo ci) {
        if (this.level().isClientSide && ZaymaxConfig.get().smartEntityTicking) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && this.getId() != mc.player.getId()) {
                double distSq = this.distanceToSqr(mc.player);
                // If entity is > 32 blocks away, throttle client-side animation tick every 2 ticks to save CPU
                if (distSq > 1024.0D && (this.tickCount % 2 != 0)) {
                    ci.cancel();
                }
            }
        }
    }
}
