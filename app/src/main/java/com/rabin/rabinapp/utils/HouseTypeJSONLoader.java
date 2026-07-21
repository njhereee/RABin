package com.rabin.rabinapp.utils;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.rabin.rabinapp.database.entity.HouseType;
import com.rabin.rabinapp.database.entity.HouseTypeMaterial;
import com.rabin.rabinapp.database.entity.HouseTypeLabor;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HouseTypeJSONLoader {
    private static final String TAG = "HouseTypeJSONLoader";
    private static Gson gson = new Gson();

    public static class HouseTypeData {
        public HouseType houseType;
        public List<HouseTypeMaterial> materials;
        public List<HouseTypeLabor> labors;

        public HouseTypeData(HouseType houseType, List<HouseTypeMaterial> materials, List<HouseTypeLabor> labors) {
            this.houseType = houseType;
            this.materials = materials;
            this.labors = labors;
        }
    }

    /**
     * Load all house type JSON files from res/raw/tipe/ directory
     */
    public static List<HouseTypeData> loadAllHouseTypes(Context context, String location) {
        List<HouseTypeData> houseTypes = new ArrayList<>();
        
        try {
            // First, try to load from assets/tipe/ folder (preferred location)
            Log.d(TAG, "Trying to load from assets/tipe/ folder...");
            try {
                String[] assetFiles = context.getAssets().list("tipe");
                if (assetFiles != null && assetFiles.length > 0) {
                    Log.d(TAG, "Found " + assetFiles.length + " files in assets/tipe/");
                    for (String fileName : assetFiles) {
                        if (fileName.endsWith(".json") && (fileName.contains("Tipe_") || fileName.contains("tipe_"))) {
                            try {
                                Log.d(TAG, "Loading from assets: tipe/" + fileName);
                                InputStream is = context.getAssets().open("tipe/" + fileName);
                                BufferedReader reader = new BufferedReader(
                                        new InputStreamReader(is, StandardCharsets.UTF_8)
                                );
                                JsonObject jsonObject = gson.fromJson(reader, JsonObject.class);
                                reader.close();
                                is.close();
                                
                                HouseTypeData data = parseHouseTypeJSON(jsonObject, location);
                                if (data != null) {
                                    houseTypes.add(data);
                                    Log.d(TAG, "Successfully loaded from assets: " + fileName);
                                } else {
                                    Log.w(TAG, "Failed to parse data from assets: " + fileName);
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error loading from assets: " + fileName, e);
                            }
                        }
                    }
                } else {
                    Log.w(TAG, "No files found in assets/tipe/ folder");
                }
            } catch (Exception e) {
                Log.w(TAG, "Error listing assets/tipe: " + e.getMessage() + ". Trying res/raw/...");
            }
            
            // Fallback: Try to load from res/raw/ directory
            if (houseTypes.isEmpty()) {
                Log.d(TAG, "No files found in assets, trying res/raw/...");
                String[] knownTypes = {"21", "27", "30", "36", "45", "50", "54", "60"};
                
                for (String type : knownTypes) {
                // Try different naming patterns - Android resource names must be lowercase and use underscores
                String[] patterns = {
                    "rab_detail_material_upah_tipe_" + type.toLowerCase(),  // lowercase with underscores (most common)
                    "rab_detail_material_upah_tipe_" + type,  // with original case
                    "tipe_" + type.toLowerCase(),  // simple format lowercase
                    "tipe_" + type  // simple format
                };
                
                boolean loaded = false;
                for (String pattern : patterns) {
                    try {
                        int resId = context.getResources().getIdentifier(
                                pattern,
                                "raw",
                                context.getPackageName()
                        );
                        
                        if (resId != 0) {
                            Log.d(TAG, "Loading house type: " + type + " from pattern: " + pattern + " (resId: " + resId + ")");
                            HouseTypeData data = loadHouseTypeFromResource(context, resId, location);
                            if (data != null) {
                                houseTypes.add(data);
                                loaded = true;
                                Log.d(TAG, "Successfully loaded house type: " + type);
                                break;
                            } else {
                                Log.w(TAG, "Failed to parse data for type: " + type + " from pattern: " + pattern);
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error loading pattern " + pattern + " for type " + type + ": " + e.getMessage());
                    }
                }
                
                if (!loaded) {
                    Log.w(TAG, "Resource not found for type: " + type + ". Tried patterns: " + 
                          String.join(", ", patterns) + ". Make sure file is in res/raw/ with proper naming.");
                }
                }
            }
            
            Log.d(TAG, "Loaded " + houseTypes.size() + " house types");
        } catch (Exception e) {
            Log.e(TAG, "Error loading house types: " + e.getMessage(), e);
        }
        
        return houseTypes;
    }

    /**
     * Load a single house type from JSON resource
     */
    public static HouseTypeData loadHouseTypeFromResource(Context context, int resourceId, String location) {
        try {
            InputStream is = context.getResources().openRawResource(resourceId);
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8)
            );
            
            JsonObject jsonObject = gson.fromJson(reader, JsonObject.class);
            reader.close();
            is.close();
            
            return parseHouseTypeJSON(jsonObject, location);
        } catch (Exception e) {
            Log.e(TAG, "Error loading house type from resource: " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * Parse JSON object to HouseTypeData
     */
    private static HouseTypeData parseHouseTypeJSON(JsonObject jsonObject, String location) {
        try {
            // Extract basic info
            String type = jsonObject.has("tipe") ? jsonObject.get("tipe").getAsString() : "Unknown";
            double luasBangunan = jsonObject.has("luas_bangunan") ? jsonObject.get("luas_bangunan").getAsDouble() : 0;
            String satuanLuas = jsonObject.has("satuan_luas") ? jsonObject.get("satuan_luas").getAsString() : "m²";
            String deskripsi = jsonObject.has("deskripsi") ? jsonObject.get("deskripsi").getAsString() : "";
            
            // Extract spesifikasi
            int kamarTidur = 0;
            int kamarMandi = 0;
            if (jsonObject.has("spesifikasi")) {
                JsonObject spesifikasi = jsonObject.getAsJsonObject("spesifikasi");
                kamarTidur = spesifikasi.has("kamar_tidur") ? spesifikasi.get("kamar_tidur").getAsInt() : 0;
                kamarMandi = spesifikasi.has("kamar_mandi") ? spesifikasi.get("kamar_mandi").getAsInt() : 0;
            }
            
            // Extract ringkasan_biaya
            double totalCost = 0;
            double totalMaterial = 0;
            double totalLabor = 0;
            if (jsonObject.has("ringkasan_biaya")) {
                JsonObject ringkasan = jsonObject.getAsJsonObject("ringkasan_biaya");
                totalCost = ringkasan.has("grand_total") ? ringkasan.get("grand_total").getAsDouble() : 0;
                totalMaterial = ringkasan.has("total_material") ? ringkasan.get("total_material").getAsDouble() : 0;
                totalLabor = ringkasan.has("total_upah") ? ringkasan.get("total_upah").getAsDouble() : 0;
            }
            
            // Detect category from type or description
            String category = detectCategory("Tipe " + type, deskripsi);
            
            // Create HouseType
            HouseType houseType = new HouseType(
                    "Tipe " + type,
                    luasBangunan,
                    satuanLuas,
                    deskripsi,
                    kamarTidur,
                    kamarMandi,
                    totalCost,
                    totalMaterial,
                    totalLabor,
                    location,
                    category
            );
            
            // Extract materials and labors from pekerjaan
            List<HouseTypeMaterial> materials = new ArrayList<>();
            List<HouseTypeLabor> labors = new ArrayList<>();
            
            if (jsonObject.has("pekerjaan")) {
                JsonArray pekerjaanArray = jsonObject.getAsJsonArray("pekerjaan");
                
                for (JsonElement pekerjaanElement : pekerjaanArray) {
                    JsonObject pekerjaan = pekerjaanElement.getAsJsonObject();
                    String kategori = pekerjaan.has("kategori") ? pekerjaan.get("kategori").getAsString() : "";
                    
                    if (pekerjaan.has("items")) {
                        JsonArray items = pekerjaan.getAsJsonArray("items");
                        
                        for (JsonElement itemElement : items) {
                            JsonObject item = itemElement.getAsJsonObject();
                            
                            // Extract materials
                            if (item.has("material")) {
                                JsonArray materialArray = item.getAsJsonArray("material");
                                for (JsonElement materialElement : materialArray) {
                                    JsonObject material = materialElement.getAsJsonObject();
                                    String name = material.has("jenis") ? material.get("jenis").getAsString() : "";
                                    String unit = material.has("satuan") ? material.get("satuan").getAsString() : "";
                                    double unitPrice = material.has("harga_satuan") ? material.get("harga_satuan").getAsDouble() : 0;
                                    double quantity = material.has("volume") ? material.get("volume").getAsDouble() : 0;
                                    
                                    if (!name.isEmpty() && quantity > 0) {
                                        HouseTypeMaterial materialEntity = new HouseTypeMaterial(
                                                0, // Will be set after houseType is saved
                                                name,
                                                unit,
                                                unitPrice,
                                                quantity,
                                                kategori
                                        );
                                        materials.add(materialEntity);
                                    }
                                }
                            }
                            
                            // Extract labors
                            if (item.has("upah")) {
                                JsonArray laborArray = item.getAsJsonArray("upah");
                                for (JsonElement laborElement : laborArray) {
                                    JsonObject labor = laborElement.getAsJsonObject();
                                    String name = labor.has("jenis") ? labor.get("jenis").getAsString() : "";
                                    String unit = labor.has("satuan") ? labor.get("satuan").getAsString() : "";
                                    double unitPrice = labor.has("harga_satuan") ? labor.get("harga_satuan").getAsDouble() : 0;
                                    double quantity = labor.has("volume") ? labor.get("volume").getAsDouble() : 0;
                                    
                                    if (!name.isEmpty() && quantity > 0) {
                                        HouseTypeLabor laborEntity = new HouseTypeLabor(
                                                0, // Will be set after houseType is saved
                                                name,
                                                unit,
                                                unitPrice,
                                                quantity,
                                                kategori
                                        );
                                        labors.add(laborEntity);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            Log.d(TAG, "Parsed house type: " + houseType.getType() + 
                  " - Materials: " + materials.size() + ", Labors: " + labors.size());
            
            return new HouseTypeData(houseType, materials, labors);
            
        } catch (Exception e) {
            Log.e(TAG, "Error parsing house type JSON: " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * Aggregate materials and labors by name (combine duplicates)
     */
    public static HouseTypeData aggregateHouseTypeData(HouseTypeData data) {
        // Aggregate materials by name
        Map<String, HouseTypeMaterial> materialMap = new HashMap<>();
        for (HouseTypeMaterial material : data.materials) {
            String key = material.getName() + "_" + material.getUnit();
            if (materialMap.containsKey(key)) {
                HouseTypeMaterial existing = materialMap.get(key);
                existing.setQuantity(existing.getQuantity() + material.getQuantity());
            } else {
                HouseTypeMaterial newMaterial = new HouseTypeMaterial(
                        material.getHouseTypeId(),
                        material.getName(),
                        material.getUnit(),
                        material.getUnitPrice(),
                        material.getQuantity(),
                        material.getCategory()
                );
                materialMap.put(key, newMaterial);
            }
        }
        
        // Aggregate labors by name
        Map<String, HouseTypeLabor> laborMap = new HashMap<>();
        for (HouseTypeLabor labor : data.labors) {
            String key = labor.getName() + "_" + labor.getUnit();
            if (laborMap.containsKey(key)) {
                HouseTypeLabor existing = laborMap.get(key);
                existing.setQuantity(existing.getQuantity() + labor.getQuantity());
            } else {
                HouseTypeLabor newLabor = new HouseTypeLabor(
                        labor.getHouseTypeId(),
                        labor.getName(),
                        labor.getUnit(),
                        labor.getUnitPrice(),
                        labor.getQuantity(),
                        labor.getCategory()
                );
                laborMap.put(key, newLabor);
            }
        }
        
        return new HouseTypeData(
                data.houseType,
                new ArrayList<>(materialMap.values()),
                new ArrayList<>(laborMap.values())
        );
    }

    /**
     * Detect category from type name and description
     */
    private static String detectCategory(String type, String description) {
        String combined = (type + " " + (description != null ? description : "")).toLowerCase();
        
        if (combined.contains("ruko") || combined.contains("gedung") || 
            combined.contains("kantor") || combined.contains("komersial")) {
            return "Komersial";
        } else if (combined.contains("apartemen") || combined.contains("kost") || 
                   combined.contains("vertikal")) {
            return "Vertikal";
        } else {
            return "Rumah Tinggal";
        }
    }
}

