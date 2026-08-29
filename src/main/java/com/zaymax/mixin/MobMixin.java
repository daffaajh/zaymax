package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity {

    @Shadow public abstract LivingEntity getTarget();

    public MobMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
    private void zaymax$onServerAiStep(CallbackInfo ci) {
        if (!this.level().isClientSide && ZaymaxConfig.get().mobAiThrottling) {
            // If mob is far from nearest player (> 32 blocks), skip AI update 3 out of 4 ticks
            if (this.getTarget() == null && !this.isVehicle() && !this.isPassenger()) {
                net.minecraft.world.entity.player.Player nearest = this.level().getNearestPlayer(this, 32.0D);
                if (nearest == null && (this.tickCount % 4 != 0)) {
                    ci.cancel();
                }
            }
        }
    }
}
