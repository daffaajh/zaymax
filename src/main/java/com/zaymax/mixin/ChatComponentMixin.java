package com.zaymax.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.client.GuiMessageTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public class ChatComponentMixin {

    @Unique
    private static long zaymax$lastMessageTime = 0;

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V", at = @At("HEAD"))
    private void zaymax$onAddMessage(Component component, MessageSignature headerSignature, GuiMessageTag tag, CallbackInfo ci) {
        zaymax$lastMessageTime = System.currentTimeMillis();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void zaymax$preRenderChat(GuiGraphics guiGraphics, int tickCount, int mouseX, int mouseY, CallbackInfo ci) {
        if (!ZaymaxConfig.get().smoothChat) return;

        long elapsed = System.currentTimeMillis() - zaymax$lastMessageTime;
        if (elapsed < 250) { // 250ms smooth slide-up animation
            float progress = (float) elapsed / 250.0F;
            float offset = (1.0F - (float) Math.sin(progress * Math.PI / 2.0F)) * 9.0F;
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, offset, 0.0F);
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void zaymax$postRenderChat(GuiGraphics guiGraphics, int tickCount, int mouseX, int mouseY, CallbackInfo ci) {
        if (!ZaymaxConfig.get().smoothChat) return;

        long elapsed = System.currentTimeMillis() - zaymax$lastMessageTime;
        if (elapsed < 250) {
            guiGraphics.pose().popPose();
        }
    }
}
