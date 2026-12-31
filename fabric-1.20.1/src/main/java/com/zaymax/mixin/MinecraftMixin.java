package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public abstract boolean isWindowActive();

    @Inject(method = "getFramerateLimit", at = @At("HEAD"), cancellable = true)
    private void zaymax$limitUnfocusedFps(CallbackInfoReturnable<Integer> cir) {
        ZaymaxConfig cfg = ZaymaxConfig.get();
        if (cfg.unfocusedFpsLimiter && !this.isWindowActive()) {
            cir.setReturnValue(Math.max(10, Math.min(60, cfg.unfocusedFps)));
        }
    }
}
