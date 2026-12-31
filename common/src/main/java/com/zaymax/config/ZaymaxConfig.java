package com.zaymax.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Thread-safe, platform-independent configuration for Zaymax Optimizer.
 * Uses UTF-8 atomic writes on a background daemon thread to prevent render-thread I/O stutters
 * and config corruption on crashes.
 */
public final class ZaymaxConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Zaymax-Config-IO");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        return t;
    });

    private static volatile ZaymaxConfig instance;
    private static volatile Path configPath;

    // --- HUD ---
    public boolean showFps = true;
    public boolean showCoordinates = true;
    public boolean showCpu = true;
    public boolean showRam = true;
    public boolean showPing = true;
    public String hudPosition = "TOP_LEFT"; // TOP_LEFT, TOP_RIGHT
    public boolean hudBackground = true;

    // --- Chunk Optimizations (Real, Anti-Stutter) ---
    /** Caps chunk-builder worker threads on low-core CPUs (<= 4 cores) so meshing never starves render/tick threads. */
    public boolean chunkThreadLimiter = true;
    /** Caps chunk VBO uploads per frame in milliseconds (prevents 50-150ms stutter spikes on Intel HD). */
    public boolean chunkUploadBudget = true;
    public int chunkUploadBudgetMs = 2;
    /** Automatically tightens chunk upload budget to 1ms during FPS dips (<40 FPS). */
    public boolean adaptiveChunkBudget = true;
    /** Skips rendering deep underground opaque chunk sections when player is above ground & looking ahead/up. */
    public boolean undergroundCulling = true;

    // --- Rendering & Culling (Safe, Never Hides Players/Beacons/Holograms) ---
    public boolean entityCulling = true;
    public int entityCullDistance = 48; // passive/ambient mobs
    public int itemCullDistance = 32;   // dropped items & XP orbs
    public boolean blockEntityCulling = true;
    public int blockEntityCullDistance = 48; // skips Beacons/End Gateways/Portals
    public boolean cullInvisibleArmorStands = true; // preserves named holograms & equipped stands
    public boolean fastLeaves = true;
    public boolean enchantmentGlint = false; // false = skip extra glint pass (big Intel HD boost)
    public boolean entityShadows = false;
    public boolean renderClouds = false;
    public boolean renderWeather = true;
    public String fogMode = "FAST"; // VANILLA, FAST, TERRAIN_OFF (never removes lava/water/blindness fog)

    // --- Particles & Animations ---
    public boolean particleLimitEnabled = true;
    public int maxParticleDistance = 32;
    public int maxParticlesPerTick = 32;
    public boolean partExplosion = true;
    public boolean partWaterSplash = false;
    public boolean partSmoke = false;
    public boolean partCrit = true;
    public boolean partEnchant = false;
    public boolean partPotion = false;
    public boolean partPortal = false;
    public boolean partRedstone = false;
    public boolean partDrip = false;
    public boolean partFirework = true;
    public boolean partBlockBreak = true;

    public boolean animWater = true;
    public boolean animLava = true;
    public boolean animFire = true;
    public boolean animPortal = false;
    public boolean animTerrain = true;

    // --- Quality of Life & Window ---
    public boolean smoothChat = true;
    public boolean noHurtCam = true;
    public boolean unfocusedFpsLimiter = true;
    public int unfocusedFps = 15; // clamped to [10, 60] to keep network keepalives healthy
    public boolean potatoPresetActive = false;

    // --- Resource Pack Safety ---
    public boolean bypassPackFormat = false; // off by default to avoid broken shaders
    public boolean autoLoadResourcePacks = false; // FIXED: off by default so user packs are not bulk-enabled

    public static void init(Path configDir) {
        if (configDir != null) {
            configPath = configDir.resolve("zaymax.json");
        }
        get();
    }

    public static ZaymaxConfig get() {
        ZaymaxConfig current = instance;
        if (current != null) {
            return current;
        }
        synchronized (ZaymaxConfig.class) {
            if (instance == null) {
                instance = loadInternal();
            }
            return instance;
        }
    }

    private static ZaymaxConfig loadInternal() {
        Path path = configPath;
        if (path == null) {
            path = Path.of("config", "zaymax.json");
            configPath = path;
        }
        if (Files.exists(path)) {
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                ZaymaxConfig loaded = GSON.fromJson(reader, ZaymaxConfig.class);
                if (loaded != null) {
                    loaded.sanitize();
                    return loaded;
                }
            } catch (Exception e) {
                System.err.println("[Zaymax] Failed to read config, backing up corrupt file: " + e.getMessage());
                try {
                    Path backup = path.resolveSibling("zaymax.json.corrupt.bak");
                    Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException ignored) {
                }
            }
        }
        ZaymaxConfig fresh = new ZaymaxConfig();
        fresh.sanitize();
        saveAsync(fresh);
        return fresh;
    }

    public void sanitize() {
        if (chunkUploadBudgetMs < 1) chunkUploadBudgetMs = 1;
        if (chunkUploadBudgetMs > 16) chunkUploadBudgetMs = 16;
        if (entityCullDistance < 16) entityCullDistance = 16;
        if (entityCullDistance > 128) entityCullDistance = 128;
        if (itemCullDistance < 12) itemCullDistance = 12;
        if (itemCullDistance > 64) itemCullDistance = 64;
        if (blockEntityCullDistance < 16) blockEntityCullDistance = 16;
        if (blockEntityCullDistance > 128) blockEntityCullDistance = 128;
        if (maxParticleDistance < 8) maxParticleDistance = 8;
        if (maxParticleDistance > 64) maxParticleDistance = 64;
        if (maxParticlesPerTick < 8) maxParticlesPerTick = 8;
        if (maxParticlesPerTick > 256) maxParticlesPerTick = 256;
        if (unfocusedFps < 10) unfocusedFps = 10;
        if (unfocusedFps > 60) unfocusedFps = 60;
        if (!"TOP_LEFT".equals(hudPosition) && !"TOP_RIGHT".equals(hudPosition)) {
            hudPosition = "TOP_LEFT";
        }
        if (!"VANILLA".equals(fogMode) && !"FAST".equals(fogMode) && !"TERRAIN_OFF".equals(fogMode)) {
            fogMode = "FAST";
        }
    }

    public void applyPotatoPreset() {
        potatoPresetActive = true;
        chunkThreadLimiter = true;
        chunkUploadBudget = true;
        chunkUploadBudgetMs = 1;
        undergroundCulling = true;

        entityCulling = true;
        entityCullDistance = 32;
        itemCullDistance = 20;
        blockEntityCulling = true;
        blockEntityCullDistance = 32;
        cullInvisibleArmorStands = true;
        fastLeaves = true;
        enchantmentGlint = false;
        entityShadows = false;
        renderClouds = false;
        renderWeather = false;
        fogMode = "FAST";

        particleLimitEnabled = true;
        maxParticleDistance = 20;
        partExplosion = false;
        partWaterSplash = false;
        partSmoke = false;
        partCrit = true;
        partEnchant = false;
        partPotion = false;
        partPortal = false;
        partRedstone = false;
        partDrip = false;
        partFirework = false;
        partBlockBreak = false;

        animWater = false;
        animLava = false;
        animFire = false;
        animPortal = false;
        animTerrain = false;

        unfocusedFpsLimiter = true;
        unfocusedFps = 10;
        sanitize();
        save();
    }

    public void applyBalancedPreset() {
        potatoPresetActive = false;
        chunkThreadLimiter = true;
        chunkUploadBudget = true;
        chunkUploadBudgetMs = 2;
        undergroundCulling = true;

        entityCulling = true;
        entityCullDistance = 48;
        itemCullDistance = 32;
        blockEntityCulling = true;
        blockEntityCullDistance = 48;
        cullInvisibleArmorStands = true;
        fastLeaves = true;
        enchantmentGlint = false;
        entityShadows = false;
        renderClouds = false;
        renderWeather = true;
        fogMode = "FAST";

        particleLimitEnabled = true;
        maxParticleDistance = 32;
        partExplosion = true;
        partWaterSplash = false;
        partSmoke = false;
        partCrit = true;
        partEnchant = false;
        partPotion = false;
        partPortal = false;
        partRedstone = false;
        partDrip = false;
        partFirework = true;
        partBlockBreak = true;

        animWater = true;
        animLava = true;
        animFire = true;
        animPortal = false;
        animTerrain = true;

        unfocusedFpsLimiter = true;
        unfocusedFps = 15;
        sanitize();
        save();
    }

    public static void save() {
        ZaymaxConfig current = instance;
        if (current != null) {
            current.sanitize();
            saveAsync(current);
        }
    }

    private static void saveAsync(ZaymaxConfig snapshotSource) {
        final String json = GSON.toJson(snapshotSource);
        final Path target = configPath != null ? configPath : Path.of("config", "zaymax.json");
        IO_EXECUTOR.execute(() -> {
            try {
                Path parent = target.getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
                Path tmp = target.resolveSibling("zaymax.json.tmp");
                try (BufferedWriter writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                    writer.write(json);
                }
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicFallback) {
                try {
                    Path tmp = target.resolveSibling("zaymax.json.tmp");
                    Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    System.err.println("[Zaymax] Failed to save config: " + e.getMessage());
                }
            }
        });
    }
}
