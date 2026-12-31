package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * In MC 1.21.4+, LivingEntityRenderer.render() receives LivingEntityRenderState instead of LivingEntity.
 * Hook EntityRenderer.shouldRender() where the real Entity instance is still available.
 */
@Mixin(EntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void zaymax$cullInvisibleArmorStands(
            Entity entity,
            Frustum frustum,
            double camX,
            double camY,
            double camZ,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!ZaymaxConfig.get().cullInvisibleArmorStands) {
            return;
        }
        if (entity instanceof ArmorStand stand
                && stand.isInvisible()
                && !stand.hasCustomName()
                && zaymax$hasNoEquipment(stand)) {
            cir.setReturnValue(false);
        }
    }

    @Unique
    private static boolean zaymax$hasNoEquipment(ArmorStand stand) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (!stand.getItemBySlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
