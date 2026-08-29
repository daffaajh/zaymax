package com.zaymax.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {

    @Inject(method = "getFoilBuffer", at = @At("HEAD"), cancellable = true)
    private static void zaymax$onGetFoilBuffer(MultiBufferSource buffer, RenderType renderType, boolean isItem, boolean glint, CallbackInfoReturnable<VertexConsumer> cir) {
        if (!ZaymaxConfig.get().enchantmentGlint && glint) {
            cir.setReturnValue(buffer.getBuffer(renderType));
        }
    }

    @Inject(method = "getFoilBufferDirect", at = @At("HEAD"), cancellable = true)
    private static void zaymax$onGetFoilBufferDirect(MultiBufferSource buffer, RenderType renderType, boolean noEntity, boolean glint, CallbackInfoReturnable<VertexConsumer> cir) {
        if (!ZaymaxConfig.get().enchantmentGlint && glint) {
            cir.setReturnValue(buffer.getBuffer(renderType));
        }
    }
}
