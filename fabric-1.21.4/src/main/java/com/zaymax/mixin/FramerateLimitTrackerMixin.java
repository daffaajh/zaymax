package com.zaymax.mixin;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FramerateLimitTracker.class)
public abstract class FramerateLimitTrackerMixin {

    @Inject(method = "getFramerateLimit", at = @At("HEAD"), cancellable = true)
    private void zaymax$unfocusedFpsLimiter(CallbackInfoReturnable<Integer> cir) {
        ZaymaxConfig cfg = ZaymaxConfig.get();
        if (!cfg.unfocusedFpsLimiter) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && !mc.isWindowActive()) {
            cir.setReturnValue(Math.max(10, cfg.unfocusedFps));
        }
    }
}
