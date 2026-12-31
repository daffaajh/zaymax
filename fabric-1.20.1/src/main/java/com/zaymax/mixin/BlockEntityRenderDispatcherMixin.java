package com.zaymax.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zaymax.config.ZaymaxConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.phys.Vec3;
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
    private void zaymax$cullDistantBlockEntities(
        BlockEntity blockEntity, float partialTick, PoseStack poseStack,
        MultiBufferSource bufferSource, CallbackInfo ci
    ) {
        ZaymaxConfig cfg = ZaymaxConfig.get();
        if (!cfg.blockEntityCulling || this.camera == null) {
            return;
        }
        // Never cull beacons, end gateways, end portals, or conduits
        if (blockEntity instanceof BeaconBlockEntity
            || blockEntity instanceof TheEndGatewayBlockEntity
            || blockEntity instanceof TheEndPortalBlockEntity
            || blockEntity instanceof ConduitBlockEntity) {
            return;
        }

        Vec3 camPos = this.camera.getPosition();
        double maxDist = cfg.blockEntityCullDistance;
        if (blockEntity.getBlockPos().distToCenterSqr(camPos.x, camPos.y, camPos.z) > maxDist * maxDist) {
            ci.cancel();
        }
    }
}
