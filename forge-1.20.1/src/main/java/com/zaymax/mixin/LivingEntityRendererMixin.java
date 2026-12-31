package com.zaymax.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {

    @Inject(
        method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void zaymax$cullEmptyInvisibleArmorStands(
        LivingEntity entity, float entityYaw, float partialTicks,
        PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci
    ) {
        if (!ZaymaxConfig.get().cullInvisibleArmorStands) {
            return;
        }
        if (entity instanceof ArmorStand stand && stand.isInvisible() && !stand.hasCustomName()) {
            for (ItemStack stack : stand.getArmorSlots()) {
                if (!stack.isEmpty()) {
                    return;
                }
            }
            for (ItemStack stack : stand.getHandSlots()) {
                if (!stack.isEmpty()) {
                    return;
                }
            }
            ci.cancel();
        }
    }
}
