<div align="center">

# 🏗️ RABin — Smart Building Budget Plan ✨

**Aplikasi mobile Android pintar untuk menghitung dan mengelola Rencana Anggaran Biaya (RAB) konstruksi secara otomatis, cepat, dan akurat!** 🏡📐  
*Smart Android mobile app to calculate and manage construction Cost Estimate Plans (RAB) automatically, quickly, and accurately!*

[![Bahasa Indonesia](https://img.shields.io/badge/Baca%20dalam-Bahasa%20Indonesia-FF6B6B?style=for-the-badge)](#bahasa-indonesia)
[![English](https://img.shields.io/badge/Read%20in-English-4ECDC4?style=for-the-badge)](#english)

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-99.2%25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-0.8%25-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Database](https://img.shields.io/badge/Database-SQLite%20%26%20Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![Export](https://img.shields.io/badge/Export-PDF%20%26%20Excel-E34F26?style=for-the-badge&logo=adobeacrobatreader&logoColor=white)

</div>

---

<a name="bahasa-indonesia"></a>

## 🇮🇩 Bahasa Indonesia

### 👋 HALOO! Selamat Datang di RABin! 🌟

Menghitung Rencana Anggaran Biaya (RAB) bangunan secara manual di Excel sering memakan waktu, rawan salah hitung, dan sulit menyesuaikan perbedaan harga material di tiap daerah. **RABin** hadir sebagai solusi digital di genggamanmu untuk menghitung anggaran konstruksi secara otomatis, cepat, dan akurat! 📱💡

Dikembangkan sebagai proyek *Android Mobile Programming*, **RABin** membantu arsitek, kontraktor, mahasiswa, hingga masyarakat umum dalam merencanakan anggaran proyek bangunan secara lebih praktis dan transparan.

### ✨ Fitur Utama

* 🗺️ **Harga Berbasis Lokasi:** Harga material dan upah tenaga kerja otomatis menyesuaikan lokasi proyekmu *(uji coba awal mencakup wilayah **Riau** & **DKI Jakarta**)*.
* ⚡ **Dua Mode Perhitungan:**
  * **Mode RABin (Otomatis):** Pilih template tipe bangunan umum (seperti Rumah Tipe 21, 36, 45, atau Apartemen) untuk mendapatkan estimasi biaya secara instan! 🏠
  * **Mode Manual:** Bebas masukkan daftar material, satuan, jumlah kebutuhan, serta upah tukang/mandor sesuai spesifikasi proyekmu. 🛠️
* 📄 **Ekspor Laporan Instan:** Ubah hasil perhitungan RAB menjadi dokumen laporan **PDF** (serta dukungan Excel) yang siap diunduh dan dibagikan. 📥
* 🔐 **Akun & Riwayat Proyek:** Sistem Login & Registrasi lengkap dengan riwayat proyek agar seluruh rancangan anggaranmu tersimpan rapi dan dapat dibuka kembali kapan saja. 📂

### 📱 Alur Aplikasi & Navigasi Layar

1. **Splash & Autentikasi:** Layar pembuka dengan logo RABin, dilanjutkan halaman **Login** dan **Register** akun pengguna.
2. **Halaman Utama (Home):** Pilih lokasi proyek *(Riau / Jakarta)*, lalu pilih mode perhitungan (**Input Manually** atau **Choose Building Type**).
3. **Perhitungan & Ringkasan (Summary):** Masukkan detail material & jasa (atau pilih tipe bangunan), cek rincian total biaya di halaman **Summary**, lalu klik **Generate** untuk mengunduh laporan PDF.
4. **Menu Navigasi Samping:** Akses cepat ke fitur **Edit Profile**, **Change Password**, **Settings**, **History**, dan **Logout**.

### 📚 Dokumentasi Tambahan di Repositori

Cek juga beberapa file dokumentasi teknis yang tersedia di dalam repositori ini:

* [`SISTEM_IMPOR_TIPE_RUMAH.md`](./SISTEM_IMPOR_TIPE_RUMAH.md) — Penjelasan sistem impor template tipe rumah.
* [`VERIFIKASI_PEMROSESAN_DATA.md`](./VERIFIKASI_PEMROSESAN_DATA.md) — Catatan verifikasi pemrosesan dan perhitungan data.
* [`LAPORAN_STRUKTUR_DATA.md`](./LAPORAN_STRUKTUR_DATA.md) — Ringkasan struktur data aplikasi.
* [`QUICK_REFERENCE.md`](./QUICK_REFERENCE.md) — Panduan referensi cepat.
* [`CARA_MENGGUNAKAN_BACKUP.md`](./CARA_MENGGUNAKAN_BACKUP.md) — Panduan menggunakan dan memulihkan file *backup*.

### 🛠️ Teknologi & Tools yang Digunakan

| Kategori | Teknologi / Tools |
| :--- | :--- |
| **IDE & Platform** | Android Studio (Android Mobile) |
| **Bahasa Pemrograman** | Java (99.2%) & Kotlin (0.8%) |
| **Database & Cloud** | SQLite & Firebase |
| **Desain UI/UX** | Figma & Material Design Components |
| **Generator Laporan** | iText (PDF) & Excel |

### 🚀 Cara Menjalankan Proyek

1. **Clone repositori ini** ke komputer lokalmu:
   git clone https://github.com/njhereee/RABin.git
2. **Buka Android Studio**, pilih `Open an existing project`, lalu arahkan ke folder hasil *clone* `RABin`.
3. Tunggu hingga proses **Gradle Sync** selesai mengunduh seluruh *dependencies*.
4. Jalankan aplikasi menggunakan **Android Emulator** atau perangkat Android fisik melalui kabel USB *(pastikan USB Debugging aktif)*. 🎉

### 🌟 Rencana Pengembangan ke Depan

* 🔄 **Sinkronisasi Harga Real-Time:** Pembaruan harga material bangunan secara *real-time* untuk seluruh provinsi di Indonesia.
* 📐 **Integrasi CAD:** Integrasi langsung dengan file desain **AutoCAD** atau **SketchUp** untuk menghitung volume kebutuhan material secara otomatis.

---

<a name="english"></a>

## 🇬🇧 English

### 👋 HELLOO! Welcome to RABin! 🌟

Calculating a construction Cost Estimate Plan (*Rencana Anggaran Biaya* / RAB) manually in spreadsheets is often time-consuming, prone to calculation errors, and difficult to adjust across different regional material prices. **RABin** solves this by bringing automated, accurate construction budgeting right to your Android device! 📱💡

Built as an *Android Mobile Programming* project, **RABin** helps architects, contractors, engineering students, and homeowners plan construction budgets more efficiently and transparently.

### ✨ What's Special? (Key Features)

* 🗺️ **Location-Based Pricing:** Material and labor unit prices automatically adjust to your project's region *(initial rollout covers **Riau** & **DKI Jakarta**)*.
* ⚡ **Two Calculation Modes:**
  * **RABin Mode (Automatic):** Select standard building templates (such as Type 21, 36, 45 houses, or Apartments) and let the app generate cost estimates instantly! 🏠
  * **Manual Mode:** Custom-enter building materials, units, quantities, and labor wages tailored to your exact project requirements. 🛠️
* 📄 **Instant PDF & Excel Export:** Generate ready-to-share **PDF** reports (with Excel support) containing itemized materials, labor breakdowns, and total project costs. 📥
* 🔐 **Account & Project History:** Built-in user authentication and history tracking so all your past estimates remain saved, organized, and easy to review anytime. 📂

### 📱 App Flow & Screen Navigation

1. **Splash & Auth Screens:** Opening splash logo followed by **Login** and **Register** screens.
2. **Home Screen:** Pick your project region *(Riau / Jakarta)* and choose between **Input Manually** or **Choose Building Type** (Automatic Mode).
3. **Calculation & Summary:** Input material & labor items (or pick a building template), review the full cost breakdown on the **Summary** screen, and tap **Generate** to export the report.
4. **Navigation Drawer:** Quick access to **Edit Profile**, **Change Password**, **Settings**, **History**, and **Logout**.

### 📚 Repository Documentation

Explore the additional technical and project documentation files included in this repository:

* [`SISTEM_IMPOR_TIPE_RUMAH.md`](./SISTEM_IMPOR_TIPE_RUMAH.md) — Documentation on the house-type template import system.
* [`VERIFIKASI_PEMROSESAN_DATA.md`](./VERIFIKASI_PEMROSESAN_DATA.md) — Data processing and calculation verification notes.
* [`LAPORAN_STRUKTUR_DATA.md`](./LAPORAN_STRUKTUR_DATA.md) — Overview of the application's data structures.
* [`QUICK_REFERENCE.md`](./QUICK_REFERENCE.md) — Quick reference guide for developers and users.
* [`CARA_MENGGUNAKAN_BACKUP.md`](./CARA_MENGGUNAKAN_BACKUP.md) — Instructions for restoring and using backup files.

### 🛠️ Tech Stack & Tools

| Category | Technology / Tools |
| :--- | :--- |
| **IDE & Platform** | Android Studio (Android Mobile) |
| **Languages** | Java (99.2%) & Kotlin (0.8%) |
| **Database & Cloud** | SQLite & Firebase |
| **UI/UX Design** | Figma & Material Design Components |
| **Report Generator** | iText (PDF) & Excel Export |

### 🚀 How to Run the Project

1. **Clone this repository** to your local machine:
   git clone https://github.com/njhereee/RABin.git
2. **Open Android Studio**, select `Open an existing project`, and navigate to the cloned `RABin` folder.
3. Wait for **Gradle Sync** to finish downloading all dependencies.
4. Run the app on an **Android Emulator** or a physical Android device via USB *(ensure USB Debugging is enabled)*. 🎉

### 🌟 Future Roadmap

* 🔄 **Real-Time Price Sync:** Live building material price updates across all provinces in Indonesia.
* 📐 **CAD Integration:** Direct integration with **AutoCAD** or **SketchUp** drawings to calculate material volumes automatically.

---

<div align="center">

### 👥 Developed by Group 6 (Meteor) ☄️
**Faculty of Computing — President University**

**Project Leader:** Wesnita Ruth Angie

*Habib Al Azhar • Mahader • Tatia Rohmatul Alsyifa • Vellanie Lawrence • Wesnita Ruth Angie*

</div>
