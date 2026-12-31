package com.zaymax.util;

import com.zaymax.config.ZaymaxConfig;

/**
 * Core chunk optimization helper shared across all Minecraft versions.
 * Handles:
 * 1. Low-core CPU chunk-builder thread budgeting (prevents 2-core CPUs like Celeron N3350 from choking).
 * 2. Per-frame chunk VBO upload time-budgeting (eliminates 50-150ms OpenGL upload freeze spikes).
 * 3. Safe underground vertical section culling math.
 */
public final class ChunkBudgetManager {
    private static long frameUploadStartNanos = 0L;
    private static int uploadsThisFrame = 0;

    private ChunkBudgetManager() {}

    /**
     * Computes optimal chunk builder thread count for the current CPU.
     * On 2-core / 4-thread CPUs, vanilla allocates too many workers which starve the main render & tick thread.
     */
    public static int getOptimalChunkThreads(int vanillaRequested) {
        if (!ZaymaxConfig.get().chunkThreadLimiter) {
            return vanillaRequested;
        }
        int cores = Runtime.getRuntime().availableProcessors();
        if (cores <= 2) {
            return 1;
        }
        if (cores <= 4) {
            return Math.min(vanillaRequested, 2);
        }
        return Math.min(vanillaRequested, Math.max(2, cores - 2));
    }

    /** Call at the beginning of each frame's chunk upload pass. */
    public static void beginUploadPass() {
        frameUploadStartNanos = System.nanoTime();
        uploadsThisFrame = 0;
    }

    /**
     * Returns true if the current frame still has time budget to upload another chunk VBO.
     * Always allows at least 1 upload per frame so chunks never stall indefinitely.
     */
    public static boolean canUploadMore() {
        ZaymaxConfig cfg = ZaymaxConfig.get();
        if (!cfg.chunkUploadBudget) {
            return true;
        }
        if (uploadsThisFrame < 1) {
            uploadsThisFrame++;
            return true;
        }
        long budgetNanos = (long) cfg.chunkUploadBudgetMs * 1_000_000L;
        if (System.nanoTime() - frameUploadStartNanos < budgetNanos) {
            uploadsThisFrame++;
            return true;
        }
        return false;
    }

    /**
     * Conservative underground section culling check.
     * Only skips deep underground sections when:
     * - Player is clearly on the surface (cameraY > 58)
     * - Camera is NOT looking steeply downward (pitch < 45 deg)
     * - The chunk section's top Y is at least 32 blocks below the camera (deep underground)
     * - Player is in Overworld (caller verifies dimension & spectator mode)
     */
    public static boolean shouldCullUndergroundSection(double cameraY, float cameraPitchDeg, int sectionMaxY) {
        if (!ZaymaxConfig.get().undergroundCulling) {
            return false;
        }
        if (cameraY <= 58.0) {
            return false;
        }
        if (cameraPitchDeg > 45.0f) {
            return false;
        }
        return sectionMaxY < (cameraY - 32.0);
    }
}
