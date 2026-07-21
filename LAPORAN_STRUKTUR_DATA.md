# LAPORAN STRUKTUR DATA APLIKASI RABin

## 📋 DAFTAR ISI
1. [Database Schema (Room Database)](#1-database-schema-room-database)
2. [Model Classes](#2-model-classes)
3. [JSON Data Structure](#3-json-data-structure)
4. [Session Management](#4-session-management)
5. [Data Flow](#5-data-flow)

---

## 1. DATABASE SCHEMA (ROOM DATABASE)

### 1.1 AppDatabase
- **Nama Database**: `rabin_database`
- **Version**: 3
- **Entities**: User, History, MaterialEntity, ServiceEntity

### 1.2 Tabel: `users`
**Entity**: `User.java`

| Field | Type | Constraints | Deskripsi |
|-------|------|-------------|-----------|
| id | int | PRIMARY KEY, AUTO_INCREMENT | ID unik user |
| email | String | UNIQUE | Email user |
| username | String | - | Username user |
| passwordHash | String | - | Hash password (SHA-256) |

**DAO Operations**:
- `insert(User user)` - Insert user baru
- `getUserByEmail(String email)` - Cari user berdasarkan email
- `getUserById(int id)` - Cari user berdasarkan ID
- `emailExists(String email)` - Cek apakah email sudah terdaftar

---

### 1.3 Tabel: `materials`
**Entity**: `MaterialEntity.java`

| Field | Type | Constraints | Deskripsi |
|-------|------|-------------|-----------|
| id | long | PRIMARY KEY, AUTO_INCREMENT | ID unik material |
| name | String | INDEX (location, name) | Nama material |
| unit | String | - | Satuan (kg, m, pcs, dll) |
| unitPrice | double | - | Harga per satuan |
| category | String | - | Kategori material |
| location | String | INDEX (location, name) | Lokasi (Jakarta/Riau) |

**Unique Constraint**: `(location, name)` - Material dengan nama sama di lokasi sama tidak bisa duplikat

**DAO Operations**:
- `insert(MaterialEntity material)` - Insert material
- `insertAll(List<MaterialEntity> materials)` - Insert banyak material
- `getAllMaterialsByLocation(String location)` - Get semua material per lokasi (LiveData)
- `getAllMaterialsByLocationSync(String location)` - Get semua material per lokasi (sync)
- `getMaterialCountByLocation(String location)` - Hitung jumlah material per lokasi
- `deleteAllByLocation(String location)` - Hapus semua material per lokasi
- `getCategoriesByLocation(String location)` - Get daftar kategori per lokasi

---

### 1.4 Tabel: `services`
**Entity**: `ServiceEntity.java`

| Field | Type | Constraints | Deskripsi |
|-------|------|-------------|-----------|
| id | long | PRIMARY KEY, AUTO_INCREMENT | ID unik service |
| name | String | INDEX (location, name) | Nama jasa/service |
| unit | String | - | Satuan (hari, jam, dll) |
| unitPrice | double | - | Harga per satuan |
| category | String | - | Kategori jasa |
| location | String | INDEX (location, name) | Lokasi (Jakarta/Riau) |

**Unique Constraint**: `(location, name)` - Service dengan nama sama di lokasi sama tidak bisa duplikat

**DAO Operations**:
- `insert(ServiceEntity service)` - Insert service
- `insertAll(List<ServiceEntity> services)` - Insert banyak service
- `getAllServicesByLocation(String location)` - Get semua service per lokasi (LiveData)
- `getAllServicesByLocationSync(String location)` - Get semua service per lokasi (sync)
- `getServiceCountByLocation(String location)` - Hitung jumlah service per lokasi
- `deleteAllByLocation(String location)` - Hapus semua service per lokasi
- `getCategoriesByLocation(String location)` - Get daftar kategori per lokasi

---

### 1.5 Tabel: `history`
**Entity**: `History.java`

| Field | Type | Constraints | Deskripsi |
|-------|------|-------------|-----------|
| id | int | PRIMARY KEY, AUTO_INCREMENT | ID unik history |
| title | String | - | Judul perhitungan |
| date | long | - | Timestamp (milliseconds) |
| totalAmount | double | - | Total biaya |
| pdfPath | String | - | Path file PDF yang dihasilkan |
| excelPath | String | - | Path file Excel yang dihasilkan |
| itemsJson | String | - | JSON string berisi list SummaryItem |

**DAO Operations**:
- `insert(History history)` - Insert history baru
- `getAllHistory()` - Get semua history (LiveData, urut tanggal DESC)
- `getHistoryById(int id)` - Get history berdasarkan ID
- `delete(int id)` - Hapus history

---

## 2. MODEL CLASSES

### 2.1 MaterialItem
**File**: `model/MaterialItem.java`

**Fields**:
- `name` (String) - Nama material
- `unit` (String) - Satuan
- `unitPrice` (double) - Harga per satuan
- `category` (String) - Kategori
- `quantity` (int) - Jumlah yang dipilih (default: 0)

**Methods**:
- `getSubtotal()` - Menghitung subtotal (quantity × unitPrice)

**Kegunaan**: Model untuk menampilkan dan memanipulasi data material di UI

---

### 2.2 ServiceItem
**File**: `model/ServiceItem.java`

**Fields**:
- `name` (String) - Nama jasa
- `unit` (String) - Satuan
- `unitPrice` (double) - Harga per satuan
- `category` (String) - Kategori
- `quantity` (int) - Jumlah yang dipilih (default: 0)

**Methods**:
- `getSubtotal()` - Menghitung subtotal (quantity × unitPrice)

**Kegunaan**: Model untuk menampilkan dan memanipulasi data jasa di UI

---

### 2.3 SummaryItem
**File**: `model/SummaryItem.java` (implements Serializable)

**Fields**:
- `name` (String) - Nama item
- `unit` (String) - Satuan
- `quantity` (int) - Jumlah
- `unitPrice` (double) - Harga per satuan
- `subtotal` (double) - Subtotal (auto-calculated)
- `isMaterial` (boolean) - true untuk material, false untuk service

**Methods**:
- Constructor otomatis menghitung subtotal
- Setter untuk quantity dan unitPrice otomatis update subtotal

**Kegunaan**: Model untuk ringkasan perhitungan, bisa disimpan ke History sebagai JSON

---

## 3. JSON DATA STRUCTURE

### 3.1 File JSON Materials
**Lokasi**: `res/raw/`

**Format Nama File**:
- `materials_jakarta_id.json` - Material Jakarta (Bahasa Indonesia)
- `materials_jakarta_en.json` - Material Jakarta (English)
- `materials_jakarta.json` - Material Jakarta (default)
- `materials_riau_id.json` - Material Riau (Bahasa Indonesia)
- `materials_riau_en.json` - Material Riau (English)
- `materials_riau.json` - Material Riau (default)

**Struktur JSON**:
```json
{
  "Kategori 1": [
    {
      "nama": "Nama Material",
      "satuan": "kg",
      "harga_satuan": 50000.0,
      "kategori": "Kategori 1"
    },
    ...
  ],
  "Kategori 2": [
    ...
  ]
}
```

**Format Alternatif (English)**:
```json
{
  "Category 1": [
    {
      "name": "Material Name",
      "unit": "kg",
      "unit_price": 50000.0,
      "category": "Category 1"
    },
    ...
  ]
}
```

**Field Mapping**:
- Indonesian: `nama`, `satuan`, `harga_satuan`, `kategori`
- English: `name`, `unit`, `unit_price`, `category`

---

### 3.2 File JSON Services
**Lokasi**: `res/raw/`

**Format Nama File**:
- `services_jakarta_id.json` - Service Jakarta (Bahasa Indonesia)
- `services_jakarta_en.json` - Service Jakarta (English)
- `services_jakarta.json` - Service Jakarta (default)
- `services_riau_id.json` - Service Riau (Bahasa Indonesia)
- `services_riau_en.json` - Service Riau (English)
- `services_riau.json` - Service Riau (default)

**Struktur JSON**: Sama dengan Materials

---

### 3.3 JSONLoader
**File**: `utils/JSONLoader.java`

**Fungsi**:
- Load materials dari JSON file berdasarkan location dan language
- Load services dari JSON file berdasarkan location dan language
- Support fallback mechanism:
  1. Coba load file dengan language yang diminta
  2. Jika tidak ada, coba load dengan language alternatif
  3. Jika masih tidak ada, coba load file default (tanpa suffix language)

**Methods**:
- `loadMaterials(Context, String location, String lang)` - Load materials
- `loadServices(Context, String location, String lang)` - Load services

---

## 4. SESSION MANAGEMENT

### 4.1 SessionManager
**File**: `utils/SessionManager.java`

**Storage**: SharedPreferences (nama: `RABinSession`)

**Data yang Disimpan**:
- `userId` (int) - ID user yang login
- `email` (String) - Email user
- `username` (String) - Username user
- `isLoggedIn` (boolean) - Status login
- `location` (String) - Lokasi yang dipilih (Jakarta/Riau)

**Methods**:
- `saveUserSession(int userId, String email, String username)` - Simpan session user
- `isLoggedIn()` - Cek status login
- `getUserId()` - Get user ID
- `getEmail()` - Get email
- `getUsername()` - Get username
- `setLocation(String location)` - Set lokasi
- `getLocation()` - Get lokasi
- `logout()` - Clear session

---

## 5. DATA FLOW

### 5.1 Flow Data Materials/Services

```
JSON File (res/raw/)
    ↓
JSONLoader.loadMaterials() / loadServices()
    ↓
List<MaterialItem> / List<ServiceItem>
    ↓
MaterialRepository / ServiceRepository
    ↓
MaterialDao / ServiceDao
    ↓
Room Database (MaterialEntity / ServiceEntity)
    ↓
ViewModel (ManualInputViewModel)
    ↓
Fragment (MaterialListFragment / ServiceListFragment)
    ↓
Adapter (MaterialAdapter / ServiceAdapter)
    ↓
UI (RecyclerView)
```

### 5.2 Flow Data History

```
SummaryFragment
    ↓
List<SummaryItem> (dari MaterialItem & ServiceItem)
    ↓
Convert to JSON String
    ↓
History Entity (dengan itemsJson)
    ↓
HistoryDao.insert()
    ↓
Room Database (history table)
    ↓
HistoryViewModel
    ↓
HistoryFragment
    ↓
HistoryAdapter
    ↓
UI (RecyclerView)
```

### 5.3 Flow Data User

```
RegisterActivity / LoginActivity
    ↓
UserRepository
    ↓
UserDao
    ↓
Room Database (users table)
    ↓
SessionManager (save session)
    ↓
SharedPreferences
```

---

## 6. CATATAN PENTING

### 6.1 Index & Constraints
- **Materials & Services**: Unique constraint pada `(location, name)` untuk mencegah duplikasi
- **Index**: `location` dan `name` di-index untuk performa query

### 6.2 Language Support
- Support 2 bahasa: Indonesia (id) dan English (en)
- Fallback mechanism: jika file dengan language yang diminta tidak ada, akan coba load file dengan language alternatif

### 6.3 Location Support
- Support 2 lokasi: Jakarta dan Riau
- Data materials dan services dipisah per lokasi
- User bisa ganti lokasi melalui SessionManager

### 6.4 Data Persistence
- **Room Database**: Untuk data yang perlu persist (materials, services, users, history)
- **SharedPreferences**: Untuk session management
- **JSON Files**: Untuk initial data loading

### 6.5 Data Conversion
- **MaterialEntity ↔ MaterialItem**: Conversion dilakukan di Repository
- **ServiceEntity ↔ ServiceItem**: Conversion dilakukan di Repository
- **SummaryItem → JSON**: Untuk menyimpan ke History
- **JSON → SummaryItem**: Untuk load dari History

---

## 7. REPOSITORY PATTERN

### 7.1 MaterialRepository
- Load data dari JSON → Convert ke MaterialEntity → Save ke Room
- Get data dari Room → Convert ke MaterialItem → Return ke ViewModel

### 7.2 ServiceRepository
- Sama dengan MaterialRepository, untuk Service

### 7.3 HistoryRepository
- Save History dengan itemsJson (JSON string dari List<SummaryItem>)
- Load History dan parse itemsJson kembali ke List<SummaryItem>

### 7.4 UserRepository
- Handle user registration dan login
- Password di-hash dengan SHA-256 sebelum disimpan

---

**Dokumen ini dibuat untuk dokumentasi struktur data aplikasi RABin**
**Last Updated**: 2024

