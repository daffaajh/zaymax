package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelLightEngine.class)
public abstract class LevelLightEngineMixin {

    @Shadow public abstract boolean hasLightWork();

    @Inject(method = "runLightUpdates", at = @At("HEAD"), cancellable = true)
    private void zaymax$onRunLightUpdates(CallbackInfoReturnable<Integer> cir) {
        if (ZaymaxConfig.get().fastLight && !this.hasLightWork()) {
            cir.setReturnValue(0);
        }
    }
}
