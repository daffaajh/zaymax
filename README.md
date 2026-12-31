# Zaymax Optimizer v2.0.0

Client-side performance & anti-stutter mod for low-end laptops (e.g., dual-core Intel Celeron, Intel HD Graphics, 4–6 GB RAM) and PojavLauncher, supporting **Minecraft 1.20.1 to 1.21.4+**.

## Supported Versions & Loaders

| Module | Minecraft | Loader | Java |
| :--- | :--- | :--- | :--- |
| `forge-1.20.1` | 1.20.1 | Forge 47.2+ | Java 17 |
| `fabric-1.20.1` | 1.20.1 | Fabric 0.16+ | Java 17 |
| `fabric-1.21.1` | 1.21 – 1.21.1 | Fabric 0.16+ | Java 21 |
| `fabric-1.21.4` | 1.21.4+ | Fabric 0.16+ | Java 21 |

## Key Features (Zero Placebo)

- **Chunk Anti-Stutter Engine:**
  - **Per-Frame Chunk Upload Budget:** Spreads OpenGL chunk VBO uploads across frames (1–2 ms budget) to eliminate 50–150 ms micro-freezes on Intel HD Graphics.
  - **Low-Core Chunk Thread Limiter:** Prevents background chunk meshing from starving the main render thread on 2-core CPUs.
  - **Safe Underground Culling:** Skips deep underground sections when on the surface.
- **Safe Entity & Block Entity Culling:**
  - Never hides Players, Bosses, Projectiles, Named Entities, Beacons, End Gateways, End Portals, Conduits, or Server Holograms.
- **Intel HD Fillrate Optimizations:**
  - Targeted `LeavesBlock` fast-leaves culling (zero overhead on non-leaf blocks).
  - Optional enchantment glint disable (skips second render pass).
  - Per-type particle toggles & distance cap (respects forced server particles).
  - Safe terrain-only fog control (never removes Lava, Water, Powder Snow, Blindness, or Darkness fog).
- **Zero-Allocation HUD & Smooth Zoom:**
  - Background daemon thread CPU/RAM monitor (zero render-thread OS syscalls).
  - Frame-delta smooth zoom (`C` + scroll wheel) and in-game menu (`Z`).
  - Safe compatibility alongside Sodium, Embeddium, Lithium, FerriteCore, and ModernFix.

## Building from Source

```bash
# Build Common + Fabric (1.20.1, 1.21.1, 1.21.4)
./gradlew :common:build :fabric-1.20.1:build :fabric-1.21.1:build :fabric-1.21.4:build --no-daemon

# Build Forge 1.20.1
./gradlew -p forge-1.20.1 build --no-daemon
```
