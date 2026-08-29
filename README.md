# ⚡ Zaymax Optimizer (Minecraft Forge 1.20.1)

**Zaymax Optimizer** adalah mod client-side ultra-performance untuk **Minecraft Forge 1.20.1** yang dirancang khusus untuk meningkatkan FPS secara masif pada PC low-end, laptop kentang, maupun PojavLauncher (Android).

- **Author:** dapa
- **GitHub:** [https://github.com/daffaajh](https://github.com/daffaajh)
- **Target Platform:** Minecraft Forge 1.20.1 (Client-Side)

---

## 🚀 Fitur Utama

### 1. 🖥️ Menu Konfigurasi In-Game (Tombol `Z`)
Akses menu konfigurasi lengkap langsung di dalam game dengan menekan tombol **`Z`** atau melalui tombol menu **Pause (Esc)**.
- **Tampilan Bersih & Minimalis:** Seluruh teks antarmuka menggunakan warna putih bersih tanpa warna mencolok yang mengganggu.
- **Sistem Tab Terorganisir:**
  - **Tab Animasi:** Toggle on/off animasi satu per satu (Water, Lava, Fire, Portal, Redstone, Explosion, Flame, Smoke, Dripping, Terrain, Block Entities, Weather/Rain/Snow) + tombol instan *Semua ON / OFF*.
  - **Tab Partikel:** Toggle on/off partikel satu per satu (Explosion, Water Splash, Smoke, Crit, Enchant, Potion, Portal, Redstone, Drip, Firework, Block Break) + tombol instan *Semua ON / OFF*.
  - **Tab HUD / Display:** Pengaturan tampilan FPS, Ping (ms), CPU (%), RAM (%), Koordinat XYZ, Posisi HUD (Kiri/Kanan Atas), dan Background Box transparan.
  - **Tab Optimasi Performa:** Pengaturan engine optimasi lanjutan dan tombol preset 1-klik.

---

### 2. ⚡ Engine Optimasi & Anti-Lag

- **Chunk RAM & Underground Culling (Core Engine):**
  - Menghentikan proses render sub-chunk gua dan bawah tanah yang tertutup permukaan saat pemain berada di atas tanah.
  - Menghemat ratusan megabyte RAM agar render distance 8–12 tetap lancar di RAM 2GB.
- **Entity & TileEntity Culling:**
  - Menghentikan total render chest, furnace, hopper, banner, sign, armor stand, dan item frame yang terhalang tembok atau berada di luar jarak fokus (memangkas lebih dari 60% draw calls).
- **Particle & Light Engine Skip:**
  - Membatasi spawn dan kalkulasi partikel di atas jarak 32 blok agar tidak terjadi stuttering/freeze saat ledakan atau aksi PvP.
  - Melewati kalkulasi pencahayaan (*lighting updates*) yang berulang saat tidak ada perubahan blok di sekitar.
- **Async Memory Cleaner (Anti Lag Spike):**
  - Pembersihan memori Garbage Collector (GC) dipindahkan ke background daemon thread sehingga game tidak pernah freeze/patah-patah saat RAM dibersihkan.
- **Dynamic 3 FPS Unfocused:**
  - Framerate game otomatis turun drastis ke **3 FPS** saat game di-minimize atau Alt-Tab, menghemat daya baterai, CPU, dan GPU.
- **Item Stack Merge Otomatis:**
  - Menggabungkan item jatuh sejenis di tanah dalam radius 2.5 blok secara otomatis untuk memangkas jumlah entitas dropped item hingga 70%.
- **Mob AI Throttling:**
  - Mengurangi frekuensi kalkulasi pathfinding AI mob yang berjarak > 32 blok dari pemain untuk menghemat 60–80% beban CPU di Singleplayer & Local Server.
- **Network / Socket Optimizer (TCP_NODELAY):**
  - Mematikan *Nagle's Algorithm* pada socket Netty untuk pengiriman paket instan tanpa jitter/ping spikes meskipun CPU sedang sibuk.
- **Fast Math (Trigonometri Table):**
  - Mengganti kalkulasi matematika `sin` dan `cos` standar dengan tabel precomputed lookup table untuk memangkas siklus CPU.
- **Enchant Glint Optimizer (Pojav / Intel HD Boost):**
  - Opsi menonaktifkan shader animasi ungu berkilau pada item enchant yang sering membuat GPU mobile/terintegrasi drop FPS.

---

### 3. 🔍 Smooth Zoom (Tombol `C`)
- **Transisi Halus (Lerp):** Transisi kamera zoom masuk dan keluar secara mulus tanpa sentakan patah-patah.
- **Dynamic Scroll Zoom:** Tahan tombol **`C`** dan scroll roda mouse ke atas/bawah untuk zoom in hingga **30x** tanpa mengganti slot hotbar yang sedang dipegang.

---

### 4. 💬 Smooth Chat Animation
- Pesan obrolan baru yang muncul di layar memiliki efek animasi transisi meluncur ke atas (*slide-up easing*) yang elegan.

---

### 5. ⚡ Tombol Preset 1-Klik: "PRESET POJAV & LAPTOP KENTANG (BOOST MAX)"
Tersedia di **Menu Zay > Tab Optimasi Performa**. Sekali klik akan langsung mengonfigurasi seluruh settingan grafis, chunk, partikel, fog, dan memory ke profil performa tertinggi:
- VSync otomatis dimatikan & FPS limit dibuka hingga **260 FPS (Unlocked)**.
- Fog dimatikan total (*zero overhead*).
- Entity shadows dan block entity rendering dioptimalkan.
- Render distance & simulation distance diatur ke profil paling optimal (6-8 chunks stabil 80–120+ FPS).

---

## 📥 Cara Pemasangan (Instalasi)

1. Pastikan **Minecraft Forge 1.20.1 (versi 47.2.0 atau lebih baru)** sudah terpasang.
2. Unduh file `.jar` mod Zaymax:
   - `build/libs/zaymax-1.20.1-1.0.0.jar`
3. Salin file `.jar` tersebut ke folder mods Minecraft:
   - **Windows:** `%appdata%\.minecraft\mods`
   - **PojavLauncher (Android):** `/sdcard/Android/data/net.kdt.pojavlaunch/files/.minecraft/mods`
4. Jalankan Minecraft dan nikmati performa lancar tanpa lag!
