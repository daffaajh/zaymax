package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import com.zaymax.util.ChunkBudgetManager;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Queue;

@Mixin(ChunkRenderDispatcher.class)
public class ChunkRenderDispatcherMixin {
    @Shadow
    @Final
    private Queue<Runnable> toUpload;

    @Inject(method = "uploadAllPendingUploads", at = @At("HEAD"), cancellable = true)
    private void zaymax$budgetedUploads(CallbackInfo ci) {
        if (!ZaymaxConfig.get().chunkUploadBudget) {
            return;
        }
        ChunkBudgetManager.beginUploadPass();
        Runnable runnable;
        while (ChunkBudgetManager.canUploadMore() && (runnable = this.toUpload.poll()) != null) {
            runnable.run();
        }
        ci.cancel();
    }
}
