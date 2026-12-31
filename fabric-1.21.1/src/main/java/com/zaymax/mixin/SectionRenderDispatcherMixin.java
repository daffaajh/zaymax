package com.zaymax.mixin;

import com.zaymax.config.ZaymaxConfig;
import com.zaymax.util.ChunkBudgetManager;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Queue;

@Mixin(SectionRenderDispatcher.class)
public abstract class SectionRenderDispatcherMixin {
    @Shadow
    @Final
    private Queue<Runnable> toUpload;

    @Inject(method = "uploadAllPendingUploads", at = @At("HEAD"), cancellable = true)
    private void zaymax$budgetChunkUploads(CallbackInfo ci) {
        if (!ZaymaxConfig.get().chunkUploadBudget) {
            return;
        }
        ChunkBudgetManager.beginUploadPass();
        Runnable task;
        while (ChunkBudgetManager.canUploadMore() && (task = this.toUpload.poll()) != null) {
            task.run();
        }
        ci.cancel();
    }
}
