package com.zaymax.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin {
    @Shadow
    public Camera camera;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private <E extends BlockEntity> void zaymax$onRenderBlockEntity(E blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, CallbackInfo ci) {
        if (ZaymaxConfig.get().entityCulling && this.camera != null) {
            BlockPos pos = blockEntity.getBlockPos();
            double dx = pos.getX() + 0.5D - this.camera.getPosition().x;
            double dy = pos.getY() + 0.5D - this.camera.getPosition().y;
            double dz = pos.getZ() + 0.5D - this.camera.getPosition().z;
            double distSq = dx * dx + dy * dy + dz * dz;

            int maxDist = ZaymaxConfig.get().extremePotatoMode ? 576 : 2304; // 24 blocks in potato mode vs 48 blocks
            if (distSq > maxDist) {
                ci.cancel();
            }
        }
    }
}
