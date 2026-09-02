package com.zaymax.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class ZaymaxConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = new File(Minecraft.getInstance().gameDirectory, "config/zaymax.json");

    // HUD & Visual Settings
    public boolean showFps = true;
    public boolean showCoordinates = true;
    public boolean showCpu = true;
    public boolean showRam = true; // Shows RAM % and MB usage
    public boolean showPing = true;
    public String hudPosition = "TOP_LEFT"; // "TOP_LEFT" or "TOP_RIGHT"
    public boolean hudBackground = true;
    public boolean smoothChat = true; // Smooth animated chat slide-in
    public boolean enchantmentGlint = false; // Disable glint for extreme FPS boost on Pojav/Intel HD
    public boolean unlockFps = true; // Force VSync OFF for 120-200+ FPS

    // Animation Settings
    public boolean animWater = true;
    public boolean animLava = true;
    public boolean animFire = true;
    public boolean animPortal = true;
    public boolean animRedstone = true;
    public boolean animExplosion = true;
    public boolean animFlame = true;
    public boolean animSmoke = true;
    public boolean animDripping = true;
    public boolean animTerrain = true;

    // Particle Settings
    public boolean partExplosion = true;
    public boolean partWaterSplash = true;
    public boolean partSmoke = true;
    public boolean partCrit = true;
    public boolean partEnchant = true;
    public boolean partPotion = true;
    public boolean partPortal = true;
    public boolean partRedstone = true;
    public boolean partDrip = true;
    public boolean partFirework = true;
    public boolean partBlockBreak = true;

    // Optimization Settings
    public boolean fastMath = true;
    public boolean entityCulling = true;
    public boolean entityShadows = false; // Disabled by default for max FPS
    public boolean memoryTrimmer = true;
    public boolean fastCloud = true;
    public boolean animBlockEntities = true; // Chest, Beacon, Enchant table animations
    public String fogMode = "OFF"; // "OFF", "FAST", "FANCY"
    public boolean smartEntityTicking = true;
    public boolean unfocusedFpsLimiter = true;
    public int unfocusedFps = 3; // 1-5 FPS when unfocused
    public boolean renderWeather = true; // Rain & Snow render toggle
    public boolean noHurtCam = false; // Disable camera shake on damage
    public boolean networkOptimizer = true; // TCP_NODELAY & socket low latency
    public boolean extremePotatoMode = true; // Pojav & low-spec aggressive culling
    public boolean fastLight = true; // Fast light engine updates
    public boolean itemStackMerge = true; // Merge dropped items nearby
    public boolean mobAiThrottling = true; // Throttle AI of distant mobs
    public boolean chunkMemoryOptimizer = true; // Compress chunk palettes in RAM
    public boolean undergroundCulling = true; // Cull occluded underground sub-chunks
    public boolean fastLeaves = true; // Smart cull adjacent leaves faces (boost forest FPS)
    public boolean cullInvisibleEntities = true; // Skip rendering invisible armor stands/markers

    // Resource Pack Settings
    public boolean bypassPackFormat = true; // Make all resource packs compatible (no version warning/block)
    public boolean autoLoadResourcePacks = true; // Auto-load & activate resource packs from folder

    private static ZaymaxConfig INSTANCE;

    public static ZaymaxConfig get() {
        if (INSTANCE == null) {
            INSTANCE = load();
        }
        return INSTANCE;
    }

    public static ZaymaxConfig load() {
        try {
            if (CONFIG_FILE.exists()) {
                try (FileReader reader = new FileReader(CONFIG_FILE)) {
                    ZaymaxConfig config = GSON.fromJson(reader, ZaymaxConfig.class);
                    if (config != null) return config;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        ZaymaxConfig defaultConfig = new ZaymaxConfig();
        defaultConfig.save();
        return defaultConfig;
    }

    public void save() {
        try {
            CONFIG_FILE.getParentFile().mkdirs();
            try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
                GSON.toJson(this, writer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
