package com.rabin.rabinapp.utils;

import android.content.Context;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.rabin.rabinapp.model.MaterialItem;
import com.rabin.rabinapp.model.ServiceItem;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class JSONLoader {
    private static final String TAG = "JSONLoader";
    private static Gson gson = new Gson();

    public static List<MaterialItem> loadMaterials(Context context, String location) {
        // Default to Indonesian if no language specified
        return loadMaterials(context, location, "in");
    }

    public static List<MaterialItem> loadMaterials(Context context, String location, String lang) {
        List<MaterialItem> materials = new ArrayList<>();
        InputStream is = null;
        try {
            // Normalize location and language
            // Format: materials_jakarta_id.json, materials_jakarta_en.json
            //         materials_riau_id.json, materials_riau_en.json
            String locationLower = location.toLowerCase().trim();
            String langLower = lang.toLowerCase().trim();
            
            // Ensure language code is correct: "id" for Indonesian, "en" for English
            // Convert "in" to "id" if needed (Android locale code vs our file naming)
            if (langLower.equals("in")) {
                langLower = "id";
            }
            
            String resourceName = "materials_" + locationLower + "_" + langLower;
            
            Log.d("JSON", "=== Loading Materials ===");
            Log.d("JSON", "Location: " + location + " -> " + locationLower);
            Log.d("JSON", "Language: " + lang + " -> " + langLower);
            Log.d("JSON", "Trying file: res/raw/" + resourceName + ".json");
            
            int resId = context.getResources().getIdentifier(
                    resourceName,
                    "raw",
                    context.getPackageName()
            );
            
            // Fallback 1: Try fallback language (id if en, en if id)
            if (resId == 0) {
                String fallbackLang = langLower.equals("en") ? "id" : "en";
                String fallbackResourceName = "materials_" + locationLower + "_" + fallbackLang;
                Log.d(TAG, "Primary file not found, trying fallback: " + fallbackResourceName + ".json");
                
                resId = context.getResources().getIdentifier(
                        fallbackResourceName,
                        "raw",
                        context.getPackageName()
                );
                
                if (resId != 0) {
                    resourceName = fallbackResourceName;
                    Log.d(TAG, "✓ Using fallback language file: " + fallbackResourceName + ".json");
                }
            }
            
            // Fallback 2: Try default file (without language suffix)
            if (resId == 0) {
                String defaultResourceName = "materials_" + locationLower;
                Log.d(TAG, "Fallback language not found, trying default: " + defaultResourceName + ".json");
                
                resId = context.getResources().getIdentifier(
                        defaultResourceName,
                        "raw",
                        context.getPackageName()
                );
                
                if (resId != 0) {
                    resourceName = defaultResourceName;
                    Log.d(TAG, "✓ Using default file: " + defaultResourceName + ".json");
                }
            }
            
            if (resId == 0) {
                Log.e(TAG, "✗ ERROR: Resource not found!");
                Log.e(TAG, "Expected file: res/raw/" + resourceName + ".json");
                Log.e(TAG, "Tried primary: materials_" + locationLower + "_" + langLower + ".json");
                Log.e(TAG, "Tried fallback: materials_" + locationLower + "_" + (langLower.equals("en") ? "id" : "en") + ".json");
                Log.e(TAG, "Tried default: materials_" + locationLower + ".json");
                return materials;
            }
            
            Log.d(TAG, "✓ Found resource ID: " + resId + " for " + resourceName + ".json");
            
            Log.d(TAG, "Found resource ID: " + resId + " for " + resourceName);
            
            // Use BufferedReader for better performance with large files
            is = context.getResources().openRawResource(resId);
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(is, StandardCharsets.UTF_8),
                8192 // 8KB buffer
            );
            JsonObject jsonObject = gson.fromJson(reader, JsonObject.class);
            reader.close();
            is.close();
            
            Log.d(TAG, "JSON file parsed successfully. Number of categories: " + jsonObject.keySet().size());

            int itemCount = 0;
            int errorCount = 0;
            int totalExpectedItems = 0;
            
            // First pass: count total items
            for (String key : jsonObject.keySet()) {
                JsonArray array = jsonObject.getAsJsonArray(key);
                if (array != null) {
                    totalExpectedItems += array.size();
                }
            }
            
            Log.d(TAG, "Total expected items from all categories: " + totalExpectedItems);
            
            // Second pass: load all items
            for (String key : jsonObject.keySet()) {
                JsonArray array = jsonObject.getAsJsonArray(key);
                if (array != null) {
                    Log.d(TAG, "Processing category: " + key + " with " + array.size() + " items");
                    int categoryItemCount = 0;
                    for (JsonElement element : array) {
                        try {
                            JsonObject item = element.getAsJsonObject();
                            
                            // Support both formats: English ("name", "unit", "unit_price", "category") 
                            // and Indonesian ("nama", "satuan", "harga_satuan", "kategori")
                            String name = "";
                            try {
                                if (item.has("name") && item.get("name") != null && !item.get("name").isJsonNull()) {
                                    name = item.get("name").getAsString();
                                } else if (item.has("nama") && item.get("nama") != null && !item.get("nama").isJsonNull()) {
                                    name = item.get("nama").getAsString();
                                }
                            } catch (Exception e) {
                                Log.w(TAG, "Error getting name field: " + e.getMessage());
                            }
                            
                            String unit = "";
                            try {
                                if (item.has("unit") && item.get("unit") != null && !item.get("unit").isJsonNull()) {
                                    unit = item.get("unit").getAsString();
                                } else if (item.has("satuan") && item.get("satuan") != null && !item.get("satuan").isJsonNull()) {
                                    unit = item.get("satuan").getAsString();
                                }
                            } catch (Exception e) {
                                Log.w(TAG, "Error getting unit field: " + e.getMessage());
                            }
                            
                            double price = 0.0;
                            try {
                                if (item.has("unit_price") && item.get("unit_price") != null && !item.get("unit_price").isJsonNull()) {
                                    price = item.get("unit_price").getAsDouble();
                                } else if (item.has("harga_satuan") && item.get("harga_satuan") != null && !item.get("harga_satuan").isJsonNull()) {
                                    price = item.get("harga_satuan").getAsDouble();
                                }
                            } catch (Exception e) {
                                Log.w(TAG, "Error getting price field: " + e.getMessage());
                            }
                            
                            String category = "";
                            try {
                                if (item.has("category") && item.get("category") != null && !item.get("category").isJsonNull()) {
                                    category = item.get("category").getAsString();
                                } else if (item.has("kategori") && item.get("kategori") != null && !item.get("kategori").isJsonNull()) {
                                    category = item.get("kategori").getAsString();
                                }
                            } catch (Exception e) {
                                Log.w(TAG, "Error getting category field: " + e.getMessage());
                            }
                            
                            // Skip if required fields are missing
                            if (name.isEmpty() || unit.isEmpty() || category.isEmpty()) {
                                Log.w(TAG, "Skipping item with missing required fields. Name: '" + name + "', Unit: '" + unit + "', Category: '" + category + "'");
                                continue;
                            }
                            
                            MaterialItem material = new MaterialItem(name, unit, price, category);
                            materials.add(material);
                            itemCount++;
                            categoryItemCount++;
                            
                            // Log first few items
                            if (itemCount <= 3) {
                                Log.d(TAG, "Loaded material #" + itemCount + ": " + material.getName());
                            }
                            
                            // Log progress every 500 items for better monitoring
                            if (itemCount % 500 == 0) {
                                Log.d(TAG, "Loaded " + itemCount + " materials...");
                            }
                        } catch (Exception e) {
                            errorCount++;
                            Log.w(TAG, "Error parsing material item #" + (itemCount + 1) + " in category " + key + ": " + e.getMessage(), e);
                            // Log the problematic element for debugging
                            Log.w(TAG, "Problematic element: " + element.toString());
                        }
                    }
                    Log.d(TAG, "Category '" + key + "' completed: " + categoryItemCount + "/" + array.size() + " items loaded");
                } else {
                    Log.w(TAG, "Category " + key + " has null array");
                }
            }
            
            Log.d(TAG, "✓ Loading completed: " + materials.size() + " materials loaded, " + errorCount + " errors");
            if (materials.size() != totalExpectedItems) {
                Log.w(TAG, "⚠ WARNING: Expected " + totalExpectedItems + " items but loaded " + materials.size() + " items (" + (totalExpectedItems - materials.size()) + " items missing)");
            }
        } catch (OutOfMemoryError e) {
            Log.e(TAG, "OutOfMemoryError loading materials: " + e.getMessage());
        } catch (Exception e) {
            Log.e(TAG, "Error loading materials: " + e.getMessage(), e);
            e.printStackTrace();
        } finally {
            if (is != null) {
                try {
                    is.close();
                } catch (Exception e) {
                    Log.w(TAG, "Error closing stream: " + e.getMessage());
                }
            }
        }
        return materials;
    }

    public static List<ServiceItem> loadServices(Context context, String location) {
        // Default to Indonesian if no language specified
        return loadServices(context, location, "in");
    }

    public static List<ServiceItem> loadServices(Context context, String location, String lang) {
        List<ServiceItem> services = new ArrayList<>();
        InputStream is = null;
        try {
            // Normalize location and language
            // Format: services_jakarta_id.json, services_jakarta_en.json
            //         services_riau_id.json, services_riau_en.json
            String locationLower = location.toLowerCase().trim();
            String langLower = lang.toLowerCase().trim();
            
            // Ensure language code is correct: "id" for Indonesian, "en" for English
            // Convert "in" to "id" if needed (Android locale code vs our file naming)
            if (langLower.equals("in")) {
                langLower = "id";
            }
            
            String resourceName = "services_" + locationLower + "_" + langLower;
            
            Log.d("JSON", "=== Loading Services ===");
            Log.d("JSON", "Location: " + location + " -> " + locationLower);
            Log.d("JSON", "Language: " + lang + " -> " + langLower);
            Log.d("JSON", "Trying file: res/raw/" + resourceName + ".json");
            
            int resId = context.getResources().getIdentifier(
                    resourceName,
                    "raw",
                    context.getPackageName()
            );
            
            // Fallback 1: Try fallback language (id if en, en if id)
            if (resId == 0) {
                String fallbackLang = langLower.equals("en") ? "id" : "en";
                String fallbackResourceName = "services_" + locationLower + "_" + fallbackLang;
                Log.d(TAG, "Primary file not found, trying fallback: " + fallbackResourceName + ".json");
                
                resId = context.getResources().getIdentifier(
                        fallbackResourceName,
                        "raw",
                        context.getPackageName()
                );
                
                if (resId != 0) {
                    resourceName = fallbackResourceName;
                    Log.d(TAG, "✓ Using fallback language file: " + fallbackResourceName + ".json");
                }
            }
            
            // Fallback 2: Try default file (without language suffix)
            if (resId == 0) {
                String defaultResourceName = "services_" + locationLower;
                Log.d(TAG, "Fallback language not found, trying default: " + defaultResourceName + ".json");
                
                resId = context.getResources().getIdentifier(
                        defaultResourceName,
                        "raw",
                        context.getPackageName()
                );
                
                if (resId != 0) {
                    resourceName = defaultResourceName;
                    Log.d(TAG, "✓ Using default file: " + defaultResourceName + ".json");
                }
            }
            
            if (resId == 0) {
                Log.e(TAG, "✗ ERROR: Resource not found!");
                Log.e(TAG, "Expected file: res/raw/" + resourceName + ".json");
                Log.e(TAG, "Tried primary: services_" + locationLower + "_" + langLower + ".json");
                Log.e(TAG, "Tried fallback: services_" + locationLower + "_" + (langLower.equals("en") ? "id" : "en") + ".json");
                Log.e(TAG, "Tried default: services_" + locationLower + ".json");
                return services;
            }
            
            Log.d(TAG, "✓ Found resource ID: " + resId + " for " + resourceName + ".json");
            
            // Use BufferedReader for better performance with large files
            JsonObject jsonObject = null;
            try {
                is = context.getResources().openRawResource(resId);
                BufferedReader reader = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8),
                    8192 // 8KB buffer
                );
                jsonObject = gson.fromJson(reader, JsonObject.class);
                reader.close();
                is.close();
                Log.d(TAG, "JSON file parsed successfully. Number of categories: " + jsonObject.keySet().size());
            } catch (com.google.gson.JsonSyntaxException | com.google.gson.stream.MalformedJsonException e) {
                Log.e(TAG, "✗ ERROR: Malformed JSON in file " + resourceName + ".json");
                Log.e(TAG, "Error details: " + e.getMessage());
                Log.e(TAG, "This file has invalid JSON format. Please check the file for syntax errors.");
                
                // Try to close stream if still open
                if (is != null) {
                    try {
                        is.close();
                    } catch (Exception ex) {
                        Log.w(TAG, "Error closing stream: " + ex.getMessage());
                    }
                }
                
                // Try fallback files
                Log.w(TAG, "Attempting to use fallback files...");
                
                // Fallback 1: Try fallback language
                String fallbackLang = langLower.equals("en") ? "id" : "en";
                String fallbackResourceName = "services_" + locationLower + "_" + fallbackLang;
                int fallbackResId = context.getResources().getIdentifier(
                    fallbackResourceName,
                    "raw",
                    context.getPackageName()
                );
                
                if (fallbackResId != 0) {
                    Log.d(TAG, "Trying fallback language file: " + fallbackResourceName + ".json");
                    try {
                        is = context.getResources().openRawResource(fallbackResId);
                        BufferedReader fallbackReader = new BufferedReader(
                            new InputStreamReader(is, StandardCharsets.UTF_8),
                            8192
                        );
                        jsonObject = gson.fromJson(fallbackReader, JsonObject.class);
                        fallbackReader.close();
                        is.close();
                        Log.d(TAG, "✓ Successfully loaded fallback language file: " + fallbackResourceName + ".json");
                    } catch (Exception fallbackError) {
                        Log.e(TAG, "✗ Fallback language file also failed: " + fallbackError.getMessage());
                        is = null;
                    }
                }
                
                // Fallback 2: Try default file (without language suffix)
                if (jsonObject == null) {
                    String defaultResourceName = "services_" + locationLower;
                    int defaultResId = context.getResources().getIdentifier(
                        defaultResourceName,
                        "raw",
                        context.getPackageName()
                    );
                    
                    if (defaultResId != 0) {
                        Log.d(TAG, "Trying default file: " + defaultResourceName + ".json");
                        try {
                            is = context.getResources().openRawResource(defaultResId);
                            BufferedReader defaultReader = new BufferedReader(
                                new InputStreamReader(is, StandardCharsets.UTF_8),
                                8192
                            );
                            jsonObject = gson.fromJson(defaultReader, JsonObject.class);
                            defaultReader.close();
                            is.close();
                            Log.d(TAG, "✓ Successfully loaded default file: " + defaultResourceName + ".json");
                        } catch (Exception defaultError) {
                            Log.e(TAG, "✗ Default file also failed: " + defaultError.getMessage());
                            return services; // Return empty list if all fallbacks fail
                        }
                    } else {
                        Log.e(TAG, "✗ No fallback files available. Returning empty list.");
                        return services; // Return empty list
                    }
                }
            }
            
            if (jsonObject == null) {
                Log.e(TAG, "✗ ERROR: Could not parse JSON from any available file");
                return services; // Return empty list
            }

            int itemCount = 0;
            int errorCount = 0;
            int totalExpectedItems = 0;
            
            // First pass: count total items
            for (String key : jsonObject.keySet()) {
                JsonArray array = jsonObject.getAsJsonArray(key);
                if (array != null) {
                    totalExpectedItems += array.size();
                }
            }
            
            Log.d(TAG, "Total expected services from all categories: " + totalExpectedItems);
            
            // Second pass: load all items
            for (String key : jsonObject.keySet()) {
                JsonArray array = jsonObject.getAsJsonArray(key);
                if (array != null) {
                    Log.d(TAG, "Processing category: " + key + " with " + array.size() + " items");
                    int categoryItemCount = 0;
                    for (JsonElement element : array) {
                        try {
                            JsonObject item = element.getAsJsonObject();
                            
                            // Support both formats: English ("name", "unit", "unit_price", "category") 
                            // and Indonesian ("nama", "satuan", "harga_satuan", "kategori")
                            String name = "";
                            try {
                                if (item.has("name") && item.get("name") != null && !item.get("name").isJsonNull()) {
                                    name = item.get("name").getAsString();
                                } else if (item.has("nama") && item.get("nama") != null && !item.get("nama").isJsonNull()) {
                                    name = item.get("nama").getAsString();
                                }
                            } catch (Exception e) {
                                Log.w(TAG, "Error getting name field: " + e.getMessage());
                            }
                            
                            String unit = "";
                            try {
                                if (item.has("unit") && item.get("unit") != null && !item.get("unit").isJsonNull()) {
                                    unit = item.get("unit").getAsString();
                                } else if (item.has("satuan") && item.get("satuan") != null && !item.get("satuan").isJsonNull()) {
                                    unit = item.get("satuan").getAsString();
                                }
                            } catch (Exception e) {
                                Log.w(TAG, "Error getting unit field: " + e.getMessage());
                            }
                            
                            double price = 0.0;
                            try {
                                if (item.has("unit_price") && item.get("unit_price") != null && !item.get("unit_price").isJsonNull()) {
                                    price = item.get("unit_price").getAsDouble();
                                } else if (item.has("harga_satuan") && item.get("harga_satuan") != null && !item.get("harga_satuan").isJsonNull()) {
                                    price = item.get("harga_satuan").getAsDouble();
                                }
                            } catch (Exception e) {
                                Log.w(TAG, "Error getting price field: " + e.getMessage());
                            }
                            
                            String category = "";
                            try {
                                if (item.has("category") && item.get("category") != null && !item.get("category").isJsonNull()) {
                                    category = item.get("category").getAsString();
                                } else if (item.has("kategori") && item.get("kategori") != null && !item.get("kategori").isJsonNull()) {
                                    category = item.get("kategori").getAsString();
                                }
                            } catch (Exception e) {
                                Log.w(TAG, "Error getting category field: " + e.getMessage());
                            }
                            
                            // Skip if required fields are missing
                            if (name.isEmpty() || unit.isEmpty() || category.isEmpty()) {
                                Log.w(TAG, "Skipping service item with missing required fields. Name: '" + name + "', Unit: '" + unit + "', Category: '" + category + "'");
                                continue;
                            }
                            
                            ServiceItem service = new ServiceItem(name, unit, price, category);
                            services.add(service);
                            itemCount++;
                            categoryItemCount++;
                            
                            // Log first few items
                            if (itemCount <= 3) {
                                Log.d(TAG, "Loaded service #" + itemCount + ": " + service.getName());
                            }
                            
                            // Log progress every 500 items for better monitoring
                            if (itemCount % 500 == 0) {
                                Log.d(TAG, "Loaded " + itemCount + " services...");
                            }
                        } catch (Exception e) {
                            errorCount++;
                            Log.w(TAG, "Error parsing service item #" + (itemCount + 1) + " in category " + key + ": " + e.getMessage(), e);
                            // Log the problematic element for debugging
                            Log.w(TAG, "Problematic element: " + element.toString());
                        }
                    }
                    Log.d(TAG, "Category '" + key + "' completed: " + categoryItemCount + "/" + array.size() + " services loaded");
                } else {
                    Log.w(TAG, "Category " + key + " has null array");
                }
            }
            
            Log.d(TAG, "✓ Loading completed: " + services.size() + " services loaded, " + errorCount + " errors");
            if (services.size() != totalExpectedItems) {
                Log.w(TAG, "⚠ WARNING: Expected " + totalExpectedItems + " services but loaded " + services.size() + " services (" + (totalExpectedItems - services.size()) + " services missing)");
            }
        } catch (OutOfMemoryError e) {
            Log.e(TAG, "OutOfMemoryError loading services: " + e.getMessage());
        } catch (Exception e) {
            Log.e(TAG, "Error loading services: " + e.getMessage(), e);
            e.printStackTrace();
        } finally {
            if (is != null) {
                try {
                    is.close();
                } catch (Exception e) {
                    Log.w(TAG, "Error closing stream: " + e.getMessage());
                }
            }
        }
        return services;
    }
}
