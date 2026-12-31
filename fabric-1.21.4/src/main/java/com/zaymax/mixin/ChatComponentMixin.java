package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {
    @Unique
    private long zaymax$lastMessageTime = 0L;

    @Unique
    private boolean zaymax$pushedPose = false;

    @Inject(
            method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V",
            at = @At("HEAD")
    )
    private void zaymax$recordMessageTime(
            Component chatComponent,
            MessageSignature headerSignature,
            GuiMessageTag tag,
            CallbackInfo ci
    ) {
        this.zaymax$lastMessageTime = System.currentTimeMillis();
    }

    @Inject(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIIZ)V",
            at = @At("HEAD")
    )
    private void zaymax$smoothChatBegin(
            GuiGraphics guiGraphics,
            int tickCount,
            int mouseX,
            int mouseY,
            boolean focused,
            CallbackInfo ci
    ) {
        this.zaymax$pushedPose = false;
        if (!ZaymaxConfig.get().smoothChat) {
            return;
        }
        long elapsed = System.currentTimeMillis() - this.zaymax$lastMessageTime;
        if (elapsed >= 0L && elapsed < 200L) {
            float progress = elapsed / 200.0f;
            float inv = 1.0f - progress;
            float yOffset = (inv * inv) * 9.0f;
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0f, yOffset, 0.0f);
            this.zaymax$pushedPose = true;
        }
    }

    @Inject(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIIZ)V",
            at = @At("RETURN")
    )
    private void zaymax$smoothChatEnd(
            GuiGraphics guiGraphics,
            int tickCount,
            int mouseX,
            int mouseY,
            boolean focused,
            CallbackInfo ci
    ) {
        if (this.zaymax$pushedPose) {
            guiGraphics.pose().popPose();
            this.zaymax$pushedPose = false;
        }
    }
}
