package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.protocol.game.ClientboundResourcePackPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {

    @Inject(method = "handleResourcePack", at = @At("HEAD"))
    private void zaymax$onHandleResourcePack(ClientboundResourcePackPacket packet, CallbackInfo ci) {
        if (ZaymaxConfig.get().autoAcceptServerPack) {
            Minecraft mc = Minecraft.getInstance();
            ServerData serverData = mc.getCurrentServer();
            if (serverData != null && serverData.getResourcePackStatus() != ServerData.ServerPackStatus.ENABLED) {
                serverData.setResourcePackStatus(ServerData.ServerPackStatus.ENABLED);
            }
        }
    }
}
