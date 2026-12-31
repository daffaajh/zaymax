package com.zaymax.util;

import com.zaymax.config.ZaymaxConfig;

/**
 * Adaptive chunk & frame-pacing anti-stutter engine shared across all Minecraft versions.
 * Handles:
 * 1. Low-core CPU chunk-builder thread budgeting (prevents 2-core CPUs like Celeron N3350 from choking).
 * 2. Adaptive per-frame chunk VBO upload time-budgeting: automatically tightens upload budget
 *    to 1ms during FPS dips (>25ms frame time) to eliminate camera-turn stutter spikes.
 * 3. Per-frame particle spawn rate limiter to protect Intel HD fillrate during explosions/combat.
 * 4. Safe underground vertical section culling math.
 */
public final class ChunkBudgetManager {
    private static long frameUploadStartNanos = 0L;
    private static long lastFrameNanos = 0L;
    private static long smoothedFrameTimeNanos = 16_666_666L; // ~60 FPS baseline
    private static int uploadsThisFrame = 0;
    private static int particlesSpawnedThisTick = 0;
    private static long lastParticleTickWindowMs = 0L;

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
        long now = System.nanoTime();
        if (lastFrameNanos != 0L) {
            long delta = now - lastFrameNanos;
            if (delta > 0L && delta < 500_000_000L) {
                // Exponential moving average (alpha = 0.25)
                smoothedFrameTimeNanos = (smoothedFrameTimeNanos * 3L + delta) >> 2;
            }
        }
        lastFrameNanos = now;
        frameUploadStartNanos = now;
        uploadsThisFrame = 0;
    }

    /**
     * Returns true if the current frame still has time budget to upload another chunk VBO.
     * Always allows at least 1 upload per frame so chunks never stall indefinitely.
     * Automatically tightens budget to 1ms when smoothed frame time > 25ms (< 40 FPS).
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
        long budgetMs = cfg.chunkUploadBudgetMs;
        if (cfg.adaptiveChunkBudget && smoothedFrameTimeNanos > 25_000_000L) {
            // Under load / FPS dip: tighten to 1ms max so camera stays smooth
            budgetMs = 1L;
        } else if (cfg.adaptiveChunkBudget && smoothedFrameTimeNanos < 10_000_000L) {
            // Running > 100 FPS: allow +1ms extra upload throughput
            budgetMs = Math.min(6L, budgetMs + 1L);
        }
        long budgetNanos = budgetMs * 1_000_000L;
        if (System.nanoTime() - frameUploadStartNanos < budgetNanos) {
            uploadsThisFrame++;
            return true;
        }
        return false;
    }

    /**
     * Caps non-essential particle bursts per 50ms window so explosions/water/combat
     * never choke low-end iGPU fillrate.
     */
    public static boolean allowParticleSpawn() {
        ZaymaxConfig cfg = ZaymaxConfig.get();
        if (!cfg.particleLimitEnabled) {
            return true;
        }
        long nowMs = System.currentTimeMillis();
        if (nowMs - lastParticleTickWindowMs >= 50L) {
            lastParticleTickWindowMs = nowMs;
            particlesSpawnedThisTick = 0;
        }
        int cap = cfg.potatoPresetActive ? 12 : cfg.maxParticlesPerTick;
        if (particlesSpawnedThisTick >= cap) {
            return false;
        }
        particlesSpawnedThisTick++;
        return true;
    }

    /**
     * Conservative underground section culling check.
     * Only skips deep underground sections when:
     * - Player is clearly on the surface (cameraY > 58)
     * - Camera is NOT looking steeply downward (pitch < 45 deg)
     * - The chunk section's top Y is at least 32 blocks below the camera (deep underground)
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

    /** Reset rolling telemetry when leaving a world/server. */
    public static void reset() {
        lastFrameNanos = 0L;
        smoothedFrameTimeNanos = 16_666_666L;
        uploadsThisFrame = 0;
        particlesSpawnedThisTick = 0;
    }
}
