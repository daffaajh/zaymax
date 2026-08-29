package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mth.class)
public class MthMixin {

    @Unique
    private static final float[] ZAYMAX_SIN_TABLE = new float[65536];

    static {
        for (int i = 0; i < 65536; ++i) {
            ZAYMAX_SIN_TABLE[i] = (float) Math.sin((double) i * Math.PI * 2.0D / 65536.0D);
        }
    }

    @Inject(method = "sin", at = @At("HEAD"), cancellable = true)
    private static void zaymax$fastSin(float value, CallbackInfoReturnable<Float> cir) {
        if (ZaymaxConfig.get().fastMath) {
            cir.setReturnValue(ZAYMAX_SIN_TABLE[(int) (value * 10430.378F) & '\uffff']);
        }
    }

    @Inject(method = "cos", at = @At("HEAD"), cancellable = true)
    private static void zaymax$fastCos(float value, CallbackInfoReturnable<Float> cir) {
        if (ZaymaxConfig.get().fastMath) {
            cir.setReturnValue(ZAYMAX_SIN_TABLE[(int) (value * 10430.378F + 16384.0F) & '\uffff']);
        }
    }
}
