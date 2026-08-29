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
    private void zaymax$onGetFramerateLimit(CallbackInfoReturnable<Integer> cir) {
        if (ZaymaxConfig.get().unfocusedFpsLimiter && !this.isWindowActive()) {
            cir.setReturnValue(ZaymaxConfig.get().unfocusedFps); // Drop to 1-5 FPS when Alt-Tabbed / unfocused
        }
    }
}
