package com.zaymax.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> {

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
    private void zaymax$cullInvisibleEntities(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (ZaymaxConfig.get().cullInvisibleEntities && entity.isInvisible()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && entity.getId() != mc.player.getId() && !entity.hasGlowingTag() && !entity.isSpectator()) {
                if (entity instanceof ArmorStand armorStand) {
                    if (armorStand.isMarker() || !armorStand.hasCustomName()) {
                        ci.cancel();
                    }
                }
            }
        }
    }
}
