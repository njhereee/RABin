# 📋 Dokumentasi Sistem Impor Tipe Rumah

## 🎯 Tujuan
Sistem ini memungkinkan aplikasi untuk memproses dan mengimpor data tipe rumah dari file JSON, kemudian menampilkannya dalam antarmuka pengguna dengan opsi untuk melihat dan menghitung total biaya berdasarkan tipe rumah yang dipilih.

---

## 📁 Struktur File JSON

### Lokasi File
File JSON harus berada di: `app/src/main/assets/tipe/`

### Format Nama File
- `RAB_Detail_Material_Upah_Tipe_21.json`
- `RAB_Detail_Material_Upah_Tipe_27.json`
- `RAB_Detail_Material_Upah_Tipe_30.json`
- `RAB_Detail_Material_Upah_Tipe_36.json`
- `RAB_Detail_Material_Upah_Tipe_45.json`
- `RAB_Detail_Material_Upah_Tipe_50.json`
- `RAB_Detail_Material_Upah_Tipe_54.json`
- `RAB_Detail_Material_Upah_Tipe_60.json`

### Struktur JSON yang Didukung
```json
{
  "tipe": "21",
  "luas_bangunan": 21,
  "satuan_luas": "m²",
  "deskripsi": "Rumah subsidi/budget, cocok untuk single atau pasangan baru",
  "spesifikasi": {
    "kamar_tidur": 1,
    "kamar_mandi": 1
  },
  "pekerjaan": [
    {
      "kategori": "A. PEKERJAAN PERSIAPAN",
      "items": [
        {
          "nama": "Pembersihan Lahan",
          "satuan": "m²",
          "volume": 21,
          "material": [
            {
              "jenis": "Kayu Meranti",
              "volume": 20,
              "satuan": "papan",
              "harga_satuan": 4500,
              "jumlah": 90000
            }
          ],
          "upah": [
            {
              "jenis": "Pekerja",
              "volume": 1,
              "satuan": "hari",
              "harga_satuan": 100000,
              "jumlah": 100000
            }
          ]
        }
      ]
    }
  ],
  "ringkasan_biaya": {
    "total_material": 40193700.0,
    "total_upah": 17467500,
    "grand_total": 69770052.0
  }
}
```

---

## 🗄️ Database Structure

### Entity: HouseType
- `id` (long, Primary Key)
- `type` (String) - "Tipe 21", "Tipe 27", dll
- `luasBangunan` (double)
- `satuanLuas` (String)
- `deskripsi` (String)
- `kamarTidur` (int)
- `kamarMandi` (int)
- `totalCost` (double)
- `totalMaterial` (double)
- `totalLabor` (double)
- `location` (String) - Jakarta/Riau
- `createdAt` (long)

### Entity: HouseTypeMaterial
- `id` (long, Primary Key)
- `houseTypeId` (long, Foreign Key)
- `name` (String)
- `unit` (String)
- `unitPrice` (double)
- `quantity` (double)
- `subtotal` (double)
- `category` (String)

### Entity: HouseTypeLabor
- `id` (long, Primary Key)
- `houseTypeId` (long, Foreign Key)
- `name` (String)
- `unit` (String)
- `unitPrice` (double)
- `quantity` (double)
- `subtotal` (double)
- `category` (String)

---

## 🔄 Alur Kerja Sistem

### 1. Import Data dari JSON
1. User membuka menu "Tipe Rumah"
2. Klik tombol "Import Data dari JSON"
3. Sistem membaca semua file JSON dari `assets/tipe/`
4. Data diproses dan disimpan ke Room Database
5. Data ditampilkan di RecyclerView

### 2. Pilih Tipe Rumah
1. User melihat daftar tipe rumah yang tersedia
2. Klik pada card tipe rumah yang diinginkan
3. Sistem navigasi ke Input Manual Fragment
4. Data material dan upah otomatis terisi (auto-fill)

### 3. Auto-Fill Data
1. Sistem mencocokkan nama material/upah dari tipe rumah dengan data di database
2. Quantity otomatis di-set sesuai data tipe rumah
3. User dapat melihat dan mengedit data di Material List dan Service List
4. Total biaya otomatis terhitung

### 4. Export ke PDF/Excel
1. User membuka Summary Fragment
2. Klik tombol "PDF" atau "Excel"
3. File di-generate dengan informasi:
   - Nama project
   - Tanggal
   - Daftar material dan upah
   - Total biaya
4. File tersimpan di folder Downloads

---

## 🛠️ Komponen Utama

### 1. HouseTypeJSONLoader
**File**: `utils/HouseTypeJSONLoader.java`
- Membaca file JSON dari assets folder
- Parse data JSON ke object HouseTypeData
- Aggregate material dan labor yang duplikat

### 2. HouseTypeRepository
**File**: `repository/HouseTypeRepository.java`
- Mengelola operasi database untuk tipe rumah
- Import data dari JSON ke database
- Query data tipe rumah, material, dan labor

### 3. HouseTypeViewModel
**File**: `viewmodel/HouseTypeViewModel.java`
- Mengelola state UI untuk tipe rumah
- Handle import process
- Provide LiveData untuk UI

### 4. HouseTypeFragment
**File**: `fragments/HouseTypeFragment.java`
- Menampilkan daftar tipe rumah
- Handle import button
- Navigasi ke Input Manual saat tipe dipilih

### 5. ManualInputViewModel
**File**: `viewmodel/ManualInputViewModel.java`
- Method `loadFromHouseType()` untuk auto-fill
- Matching material/labor dengan data tipe rumah
- Update quantity otomatis

---

## 📱 Cara Menggunakan

### Langkah 1: Import Data
1. Buka aplikasi
2. Buka drawer menu (hamburger icon)
3. Pilih "Tipe Rumah"
4. Klik tombol "Import Data dari JSON"
5. Tunggu proses import selesai (akan muncul toast notification)

### Langkah 2: Pilih Tipe Rumah
1. Setelah import, daftar tipe rumah akan muncul
2. Klik pada card tipe rumah yang diinginkan
3. Aplikasi akan navigasi ke Input Manual

### Langkah 3: Review dan Edit Data
1. Data material dan upah sudah otomatis terisi
2. User dapat melihat detail di Material List dan Service List
3. User dapat mengedit quantity jika diperlukan

### Langkah 4: Lihat Ringkasan
1. Klik tombol "Ringkasan" di Input Manual
2. Lihat total biaya dan daftar item
3. Masukkan nama project (opsional)

### Langkah 5: Export
1. Klik tombol "PDF" untuk generate PDF
2. Atau klik tombol "Excel" untuk generate Excel
3. File akan tersimpan dan otomatis dibuka

---

## 🔍 Fitur Matching Material/Labor

Sistem menggunakan **flexible matching** untuk mencocokkan data:
1. **Exact Match**: Nama + Unit (contoh: "Beton K-250" + "m³")
2. **Name Match**: Nama saja (contoh: "Beton K-250")

Jika tidak ditemukan match, item akan di-log sebagai warning dan tidak diisi.

---

## 📊 Fitur Export

### PDF Export
- Format: A4
- Berisi: Logo, judul, nama project, tanggal, tabel item, total
- Lokasi: `Downloads/RAB_[timestamp].pdf`

### Excel Export
- Format: .xlsx
- Berisi: Judul, nama project, tanggal, tabel dengan styling, total
- Lokasi: `Downloads/RAB_[timestamp].xlsx`

---

## ⚠️ Catatan Penting

1. **File JSON harus di assets/tipe/**: File tidak bisa di subfolder res/raw/
2. **Location-based**: Data dipisah per lokasi (Jakarta/Riau)
3. **Auto-aggregate**: Material/labor dengan nama sama akan di-aggregate
4. **Matching fleksibel**: Sistem akan mencoba match dengan berbagai cara
5. **Back Navigation**: Tombol back sudah diperbaiki untuk navigasi yang benar

---

## 🐛 Troubleshooting

### Data tidak muncul setelah import
- Cek logcat untuk error message
- Pastikan file JSON ada di `assets/tipe/`
- Pastikan format JSON benar
- Cek location setting (Jakarta/Riau)

### Auto-fill tidak bekerja
- Pastikan data material/service sudah ter-load
- Cek logcat untuk matching results
- Beberapa item mungkin tidak match karena nama berbeda

### Export gagal
- Pastikan permission storage sudah diberikan
- Cek folder Downloads dapat diakses
- Pastikan ada PDF/Excel viewer di device

---

**Last Updated**: 2024
**Version**: 1.0

