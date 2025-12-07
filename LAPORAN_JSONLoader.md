# LAPORAN ANALISIS KODE: JSONLoader.java

## 📋 RINGKASAN EKSEKUTIF

**File:** `JSONLoader.java`  
**Package:** `com.rabin.rabinapp.utils`  
**Fungsi Utama:** Utility class untuk memuat data material dan jasa dari file JSON yang disimpan di folder `res/raw/` aplikasi Android.

---

## 🎯 TUJUAN DAN KEGUNAAN

### 1. **Fungsi Utama**
Kelas `JSONLoader` digunakan untuk:
- Memuat data **Material** (bahan/material konstruksi) dari file JSON
- Memuat data **Service** (jasa/pekerjaan) dari file JSON
- Mendukung multiple lokasi (Jakarta, Riau, dll)
- Mengkonversi data JSON menjadi objek Java (`MaterialItem` dan `ServiceItem`)

### 2. **Konteks Aplikasi**
Berdasarkan analisis codebase, aplikasi ini adalah **RABin** (Rencana Anggaran Biaya) yang digunakan untuk:
- Menghitung biaya proyek konstruksi
- Mengelola daftar material dan jasa berdasarkan lokasi
- Menyimpan data harga material dan jasa per lokasi

### 3. **Alur Data**
```
File JSON (res/raw/) 
    ↓
JSONLoader.loadMaterials() / loadServices()
    ↓
List<MaterialItem> / List<ServiceItem>
    ↓
MaterialRepository / ServiceRepository
    ↓
Room Database (untuk caching)
    ↓
ViewModel → UI (Fragment/Activity)
```

---

## 📐 DESAIN ARSITEKTUR

### 1. **Design Pattern**
- **Utility Class Pattern**: Kelas statis dengan method statis, tidak perlu diinstansiasi
- **Single Responsibility**: Setiap method hanya bertanggung jawab untuk satu tugas
- **Error Handling**: Try-catch dengan logging yang komprehensif

### 2. **Struktur Kelas**

```java
public class JSONLoader {
    // Konstanta
    private static final String TAG = "JSONLoader";
    private static Gson gson = new Gson();
    
    // Method Utama
    public static List<MaterialItem> loadMaterials(Context, String location)
    public static List<ServiceItem> loadServices(Context, String location)
}
```

### 3. **Dependencies**
- **Gson**: Library Google untuk parsing JSON
- **Android Context**: Untuk mengakses resources aplikasi
- **Model Classes**: `MaterialItem` dan `ServiceItem`

---

## 🧠 LOGIKA IMPLEMENTASI

### **Method 1: `loadMaterials()`**

#### **Lokasi Logika: Baris 21-128**

#### **Alur Eksekusi:**

1. **Inisialisasi (Baris 22-23)**
   ```java
   List<MaterialItem> materials = new ArrayList<>();
   InputStream is = null;
   ```
   - Membuat list kosong untuk menyimpan hasil
   - Inisialisasi InputStream untuk membaca file

2. **Konversi Nama File (Baris 25-28)**
   ```java
   String locationLower = location.toLowerCase();
   String resourceName = "materials_" + locationLower;
   ```
   - **Logika:** Mengkonversi lokasi ke lowercase
   - **Format:** `materials_jakarta.json`, `materials_riau.json`
   - **Design Decision:** Konsistensi penamaan file

3. **Pencarian Resource ID (Baris 33-44)**
   ```java
   int resId = context.getResources().getIdentifier(
       resourceName, "raw", context.getPackageName()
   );
   ```
   - **Logika:** Mencari ID resource berdasarkan nama
   - **Error Handling:** Jika `resId == 0`, file tidak ditemukan
   - **Return:** List kosong jika file tidak ada

4. **Membaca dan Parsing JSON (Baris 48-50)**
   ```java
   is = context.getResources().openRawResource(resId);
   JsonObject jsonObject = gson.fromJson(
       new InputStreamReader(is, StandardCharsets.UTF_8), 
       JsonObject.class
   );
   ```
   - **Logika:** Membuka file dari `res/raw/` dan parse ke `JsonObject`
   - **Encoding:** UTF-8 untuk mendukung karakter khusus

5. **Dua Pass Processing (Baris 58-107)**

   **Pass 1: Counting (Baris 58-66)**
   ```java
   for (String key : jsonObject.keySet()) {
       JsonArray array = jsonObject.getAsJsonArray(key);
       if (array != null) {
           totalExpectedItems += array.size();
       }
   }
   ```
   - **Logika:** Menghitung total item yang diharapkan
   - **Tujuan:** Validasi jumlah item yang dimuat

   **Pass 2: Loading (Baris 68-107)**
   ```java
   for (String key : jsonObject.keySet()) {
       JsonArray array = jsonObject.getAsJsonArray(key);
       for (JsonElement element : array) {
           JsonObject item = element.getAsJsonObject();
           MaterialItem material = new MaterialItem(
               item.get("name").getAsString(),
               item.get("unit").getAsString(),
               item.get("unit_price").getAsDouble(),
               item.get("category").getAsString()
           );
           materials.add(material);
       }
   }
   ```
   - **Logika:** Iterasi setiap kategori dan item
   - **Mapping:** JSON field → MaterialItem constructor
   - **Error Handling:** Try-catch per item, skip jika error

6. **Logging dan Monitoring (Baris 52-112)**
   - Log jumlah kategori
   - Log progress setiap 1000 item
   - Log 3 item pertama untuk debugging
   - Warning jika jumlah item tidak sesuai

7. **Error Handling (Baris 113-126)**
   ```java
   catch (OutOfMemoryError e) {
       // Handle memory issues
   } catch (Exception e) {
       // Handle general errors
   } finally {
       // Close stream
   }
   ```
   - **OutOfMemoryError:** Untuk file JSON yang sangat besar
   - **Finally Block:** Memastikan stream ditutup

### **Method 2: `loadServices()`**

#### **Lokasi Logika: Baris 130-237**

#### **Struktur Identik dengan `loadMaterials()`**
- Alur eksekusi sama persis
- Perbedaan hanya pada:
  - Nama file: `services_` instead of `materials_`
  - Return type: `List<ServiceItem>` instead of `List<MaterialItem>`
  - Constructor: `ServiceItem()` instead of `MaterialItem()`

---

## 📊 STRUKTUR DATA

### **Format JSON yang Diharapkan:**

```json
{
  "Kategori 1": [
    {
      "name": "Nama Material",
      "unit": "kg",
      "unit_price": 50000.0,
      "category": "Kategori 1"
    }
  ],
  "Kategori 2": [
    // ... items
  ]
}
```

### **Model Output:**

**MaterialItem:**
- `name` (String): Nama material
- `unit` (String): Satuan (kg, m, pcs, dll)
- `unitPrice` (double): Harga per satuan
- `category` (String): Kategori material
- `quantity` (int): Jumlah (default 0)

**ServiceItem:**
- Struktur identik dengan MaterialItem

---

## 🔍 POIN-POIN DESAIN PENTING

### 1. **Static Methods**
- **Alasan:** Utility class, tidak perlu state
- **Keuntungan:** Mudah dipanggil tanpa instansiasi
- **Lokasi:** Baris 19, 21, 130

### 2. **Resource Naming Convention**
- **Pattern:** `{type}_{location}.json`
- **Contoh:** `materials_jakarta.json`, `services_riau.json`
- **Lokasi:** Baris 28, 137

### 3. **Two-Pass Processing**
- **Pass 1:** Counting untuk validasi
- **Pass 2:** Actual loading
- **Alasan:** Deteksi early jika ada masalah dengan jumlah data
- **Lokasi:** Baris 58-66 (counting), 68-107 (loading)

### 4. **Comprehensive Logging**
- **Level:** Debug, Warning, Error
- **Konten:** Progress, errors, warnings
- **Tujuan:** Memudahkan debugging dan monitoring
- **Lokasi:** Tersebar di seluruh method

### 5. **Error Resilience**
- **Per-item error handling:** Item yang error tidak menghentikan proses
- **Graceful degradation:** Return partial results jika ada error
- **Lokasi:** Baris 96-101, 205-210

### 6. **Resource Management**
- **Finally block:** Memastikan stream ditutup
- **Null check:** Cek null sebelum close
- **Lokasi:** Baris 118-125, 227-234

---

## 🎨 PEMISAHAN DESIGN vs LOGIC

### **DESIGN (Struktur & Arsitektur):**
- **Baris 17-19:** Deklarasi class, konstanta, dan Gson instance
- **Baris 21, 130:** Method signatures (public API)
- **Baris 25-28, 134-137:** Naming convention dan format file
- **Baris 33-44, 142-153:** Resource lookup pattern
- **Baris 118-125, 227-234:** Resource management pattern (finally block)

### **LOGIC (Alur & Proses):**
- **Baris 48-50, 157-159:** File reading dan JSON parsing
- **Baris 58-66, 167-173:** Counting logic (pass 1)
- **Baris 68-107, 177-216:** Item loading logic (pass 2)
- **Baris 74-95, 183-204:** Item parsing dan object creation
- **Baris 96-101, 205-210:** Error handling per item
- **Baris 109-112, 218-221:** Validation dan reporting
- **Baris 113-117, 222-226:** Exception handling

---

## 🔗 INTEGRASI DENGAN KOMPONEN LAIN

### **1. Repository Layer**
- **MaterialRepository:** Memanggil `JSONLoader.loadMaterials()`
- **ServiceRepository:** Memanggil `JSONLoader.loadServices()`
- **Fungsi:** Bridge antara JSON file dan Room database

### **2. ViewModel Layer**
- **ManualInputViewModel:** Menggunakan Repository yang memanggil JSONLoader
- **ReferenceViewModel:** Mungkin juga menggunakan JSONLoader

### **3. UI Layer**
- **InputManualFragment:** Menampilkan data yang dimuat oleh JSONLoader
- **Adapter:** MaterialAdapter dan ServiceAdapter menampilkan data

---

## ⚠️ POTENSI MASALAH & SOLUSI

### 1. **OutOfMemoryError**
- **Penyebab:** File JSON terlalu besar
- **Solusi:** Sudah di-handle dengan catch block khusus
- **Lokasi:** Baris 113-114, 222-223

### 2. **File Tidak Ditemukan**
- **Penyebab:** Nama file tidak sesuai atau file tidak ada
- **Solusi:** Return empty list, log error
- **Lokasi:** Baris 39-44, 148-153

### 3. **Data Tidak Valid**
- **Penyebab:** Format JSON tidak sesuai atau field missing
- **Solusi:** Skip item yang error, continue dengan item lain
- **Lokasi:** Baris 96-101, 205-210

### 4. **Stream Tidak Ditutup**
- **Penyebab:** Exception sebelum close
- **Solusi:** Finally block memastikan stream ditutup
- **Lokasi:** Baris 118-125, 227-234

---

## 📈 METRIK & MONITORING

### **Logging Points:**
1. **Start Loading:** Baris 30-31, 139-140
2. **Resource Found:** Baris 46, 155
3. **JSON Parsed:** Baris 52, 161
4. **Category Processing:** Baris 72, 181
5. **Progress (every 1000):** Baris 93-94, 202-203
6. **Completion:** Baris 109, 218
7. **Warnings:** Baris 110-112, 219-221
8. **Errors:** Baris 40-42, 96-100, 113-116, 149-151, 205-209, 222-225

---

## ✅ KESIMPULAN

### **Kekuatan:**
1. ✅ Error handling yang komprehensif
2. ✅ Logging yang detail untuk debugging
3. ✅ Resource management yang proper
4. ✅ Support multiple locations
5. ✅ Graceful error handling (tidak crash jika ada error)

### **Area untuk Improvement:**
1. 🔄 Code duplication antara `loadMaterials()` dan `loadServices()` - bisa di-refactor dengan generic method
2. 🔄 Bisa menggunakan async/background thread untuk file besar
3. 🔄 Bisa menambahkan caching mechanism di level JSONLoader

### **Penggunaan:**
Kelas ini adalah **core utility** untuk aplikasi RABin, digunakan setiap kali aplikasi perlu memuat data material dan jasa dari file JSON. Data ini kemudian disimpan ke Room database untuk akses yang lebih cepat di kemudian hari.

---

**Dibuat:** $(date)  
**File yang Dianalisis:** `JSONLoader.java`  
**Total Baris:** 239 baris

