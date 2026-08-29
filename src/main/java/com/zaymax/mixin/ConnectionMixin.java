package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOption;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public class ConnectionMixin {

    @Inject(method = "channelActive", at = @At("HEAD"))
    private void zaymax$onChannelActive(ChannelHandlerContext ctx, CallbackInfo ci) {
        if (ZaymaxConfig.get().networkOptimizer && ctx.channel() != null) {
            try {
                // Disable Nagle's algorithm for instant packet delivery (removes network lag/ping jitter)
                ctx.channel().config().setOption(ChannelOption.TCP_NODELAY, true);
                ctx.channel().config().setOption(ChannelOption.SO_KEEPALIVE, true);
                ctx.channel().config().setOption(ChannelOption.IP_TOS, 0x18); // Low delay / high throughput DSCP
            } catch (Throwable ignored) {}
        }
    }
}
