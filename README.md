# ⚡ Zaymax Optimizer (Minecraft Forge 1.20.1)

**Zaymax Optimizer** adalah mod client-side ultra-performance untuk **Minecraft Forge 1.20.1** yang dirancang khusus untuk meningkatkan FPS secara masif pada PC low-end, laptop kentang, maupun PojavLauncher (Android), serta dilengkapi fitur Resource Pack Loader otomatis.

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
  - **Tab Optimasi:** Pengaturan engine optimasi lanjutan dan tombol preset 1-klik.
  - **Tab Resource Pack:** Fitur loader dan manajemen resource pack otomatis.

---

### 2. 📦 Sistem Dukungan Resource Pack
- **Bypass Format & Versi Pack:** Semua resource pack (versi lama maupun baru) otomatis dianggap kompatibel tanpa pesan error/peringatan versi merah.
- **Auto-Load Resource Pack:** Otomatis mendeteksi dan mengaktifkan pack baru yang dimasukkan ke folder `resourcepacks`.
- **Pengaturan Server Tetap Standar:** Mengikuti opsi server list pengguna (Prompt/Enabled/Disabled).
- **Tombol Cepat di Menu (`Z`):**
  - *Aktifkan Semua Resource Pack* (1-klik langsung pasang semua pack yang tersedia).
  - *Muat Ulang Pack / Reload (F3+T)*.
  - *Buka Folder Resource Packs*.

---

### 3. ⚡ Engine Optimasi & Anti-Lag Lanjutan
- **Smart Leaves Culling (Fast Leaves):**
  - Menyembunyikan permukaan daun tertutup di dalam pohon, mendongkrak FPS hingga 3x lipat di bioma hutan/jungle.
- **Invisible Entity / Armor Stand Culling:**
  - Melewati rendering armor stand tak terlihat dan marker hologram pada server multiplayer untuk menghemat ratusan draw calls.
- **Chunk RAM & Underground Culling (Core Engine):**
  - Menghentikan proses render sub-chunk gua dan bawah tanah yang tertutup permukaan saat pemain berada di atas tanah.
- **Entity & TileEntity Culling:**
  - Menghentikan total render chest, furnace, hopper, banner, sign, armor stand, dan item frame yang terhalang tembok atau berada di luar jarak fokus.
- **Particle & Light Engine Skip:**
  - Membatasi spawn dan kalkulasi partikel di atas jarak 32 blok.
  - Melewati kalkulasi pencahayaan (*lighting updates*) yang berulang saat tidak ada perubahan blok di sekitar.
- **Async Memory Cleaner (Anti Lag Spike):**
  - Pembersihan memori Garbage Collector (GC) dipindahkan ke background daemon thread.
- **Dynamic 3 FPS Unfocused:**
  - Framerate otomatis turun ke **3 FPS** saat Alt-Tab/minimize.
- **Item Stack Merge Otomatis:**
  - Menggabungkan item jatuh sejenis di tanah dalam radius 2.5 blok.
- **Mob AI Throttling:**
  - Mengurangi frekuensi kalkulasi AI mob berjarak > 32 blok.
- **Network / Socket Optimizer (TCP_NODELAY):**
  - Mematikan Nagle's Algorithm untuk koneksi netty instan tanpa ping spike.
- **Fast Math (Trigonometri Table):**
  - Mengganti `sin` dan `cos` standar dengan tabel precomputed lookup table.
- **Enchant Glint Optimizer:**
  - Opsi menonaktifkan animasi glint ungu untuk GPU terintegrasi / Pojav.

---

### 4. 🔍 Smooth Zoom (Tombol `C`)
- Transisi zoom kamera halus (lerp) + Dynamic Scroll Zoom hingga 30x.

---

### 5. 💬 Smooth Chat Animation
- Animasi pesan chat baru meluncur halus ke atas (*slide-up easing*).

---

### 6. ⚡ Tombol Preset 1-Klik: "PRESET POJAV & LAPTOP KENTANG (BOOST MAX)"
Tersedia di **Menu Zay (`Z`) > Tab Optimasi**. Sekali klik langsung menerapkan seluruh konfigurasi performa maksimal.

---

## 📥 Cara Pemasangan (Instalasi)

1. Pastikan **Minecraft Forge 1.20.1 (versi 47.2.0 atau lebih baru)** sudah terpasang.
2. Build atau unduh file `.jar` mod Zaymax.
3. Salin file `.jar` ke folder mods Minecraft:
   - **Windows:** `%appdata%\.minecraft\mods`
   - **PojavLauncher (Android):** `/sdcard/Android/data/net.kdt.pojavlaunch/files/.minecraft/mods`
4. Jalankan Minecraft!
