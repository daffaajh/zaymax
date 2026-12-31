package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.server.packs.repository.PackCompatibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PackCompatibility.class)
public abstract class PackCompatibilityMixin {

    @Inject(method = "isCompatible", at = @At("HEAD"), cancellable = true)
    private void zaymax$bypassPackCompatibility(CallbackInfoReturnable<Boolean> cir) {
        if (ZaymaxConfig.get().bypassPackFormat) {
            cir.setReturnValue(true);
        }
    }
}
