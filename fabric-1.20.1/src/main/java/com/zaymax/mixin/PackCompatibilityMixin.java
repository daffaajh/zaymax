package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackCompatibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PackCompatibility.class)
public class PackCompatibilityMixin {

    @Inject(method = "forFormat", at = @At("HEAD"), cancellable = true)
    private static void zaymax$bypassFormat(int version, PackType type, CallbackInfoReturnable<PackCompatibility> cir) {
        if (ZaymaxConfig.get().bypassPackFormat) {
            cir.setReturnValue(PackCompatibility.COMPATIBLE);
        }
    }

    @Inject(method = "isCompatible", at = @At("HEAD"), cancellable = true)
    private void zaymax$forceCompatible(CallbackInfoReturnable<Boolean> cir) {
        if (ZaymaxConfig.get().bypassPackFormat) {
            cir.setReturnValue(true);
        }
    }
}
