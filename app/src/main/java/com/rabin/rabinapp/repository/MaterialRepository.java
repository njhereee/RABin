package com.rabin.rabinapp.repository;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.rabin.rabinapp.database.AppDatabase;
import com.rabin.rabinapp.database.dao.MaterialDao;
import com.rabin.rabinapp.database.entity.MaterialEntity;
import com.rabin.rabinapp.model.MaterialItem;
import com.rabin.rabinapp.utils.JSONLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MaterialRepository {
    private static final String TAG = "MaterialRepository";
    private MaterialDao materialDao;
    private ExecutorService executorService;

    public MaterialRepository(Application application) {
        Log.d(TAG, "MaterialRepository constructor called");
        AppDatabase database = AppDatabase.getInstance(application);
        materialDao = database.materialDao();
        executorService = Executors.newSingleThreadExecutor();
        Log.d(TAG, "MaterialRepository initialized");
    }

    public LiveData<List<MaterialEntity>> getMaterialsByLocation(String location) {
        return materialDao.getAllMaterialsByLocation(location);
    }

    public List<MaterialItem> getMaterials(Application application, String location) {
        // Try to get from Room first
        List<MaterialEntity> entities = materialDao.getAllMaterialsByLocationSync(location);
        
        if (entities != null && !entities.isEmpty()) {
            Log.d(TAG, "Loaded " + entities.size() + " materials from Room database for location: " + location);
            return convertEntitiesToItems(entities);
        }

        // If Room is empty, load from JSON and save to Room
        Log.d(TAG, "Room database is empty for location: " + location + ", loading from JSON...");
        String lang = com.rabin.rabinapp.utils.LocaleHelper.getLanguage(application);
        List<MaterialItem> items = JSONLoader.loadMaterials(application, location, lang);
        
        // Convert to entities and save to Room in background
        if (items != null && !items.isEmpty()) {
            executorService.execute(() -> {
                List<MaterialEntity> entitiesToSave = convertItemsToEntities(items, location);
                materialDao.deleteAllByLocation(location);
                materialDao.insertAll(entitiesToSave);
                Log.d(TAG, "Saved " + entitiesToSave.size() + " materials to Room database for location: " + location);
            });
        }
        
        return items;
    }

    public void loadMaterialsFromJSONToDatabase(Application application, String location) {
        executorService.execute(() -> {
            Log.d(TAG, "=== Loading materials from JSON to Room database for location: " + location + " ===");
            
            // Check if data already exists - ONLY load if database is empty
            int count = materialDao.getMaterialCountByLocation(location);
            Log.d(TAG, "Current material count in Room for " + location + ": " + count);
            
            if (count > 0) {
                Log.d(TAG, "Materials already exist in Room (" + count + " items), skipping JSON load");
                // Verify data is not empty/corrupted
                List<MaterialEntity> existing = materialDao.getAllMaterialsByLocationSync(location);
                if (existing == null || existing.isEmpty()) {
                    Log.w(TAG, "WARNING: Count > 0 but data is empty! Force reloading from JSON...");
                    // Force reload by continuing
                } else {
                    return;
                }
            }
            
            // Load from JSON with language support - ONLY 1 file based on location + language
            String lang = com.rabin.rabinapp.utils.LocaleHelper.getLanguage(application);
            Log.d(TAG, "Loading materials from JSON: location=" + location + ", language=" + lang);
            Log.d(TAG, "Will try to load: materials_" + location.toLowerCase() + "_" + lang.toLowerCase() + ".json");
            
            List<MaterialItem> items = JSONLoader.loadMaterials(application, location, lang);
            
            Log.d(TAG, "JSONLoader returned " + (items != null ? items.size() : 0) + " items");
            
            if (items != null && !items.isEmpty()) {
                // CLEAR table first to prevent duplication
                Log.d(TAG, "Clearing existing materials for location: " + location);
                materialDao.deleteAllByLocation(location);
                
                // Convert and insert
                List<MaterialEntity> entities = convertItemsToEntities(items, location);
                Log.d(TAG, "Converted to " + entities.size() + " entities");
                
                materialDao.insertAll(entities);
                Log.d(TAG, "✓ SUCCESS: Loaded and saved " + entities.size() + " materials from JSON to Room for location: " + location);
                
                // Verify insertion
                int newCount = materialDao.getMaterialCountByLocation(location);
                Log.d(TAG, "Verification: Room now has " + newCount + " materials for location: " + location);
            } else {
                Log.e(TAG, "✗ ERROR: No materials loaded from JSON for location: " + location);
                Log.e(TAG, "Check if file exists: res/raw/materials_" + location.toLowerCase() + "_" + lang.toLowerCase() + ".json");
            }
        });
    }

    private List<MaterialItem> convertEntitiesToItems(List<MaterialEntity> entities) {
        List<MaterialItem> items = new ArrayList<>();
        for (MaterialEntity entity : entities) {
            MaterialItem item = new MaterialItem(
                    entity.getName(),
                    entity.getUnit(),
                    entity.getUnitPrice(),
                    entity.getCategory()
            );
            items.add(item);
        }
        return items;
    }

    private List<MaterialEntity> convertItemsToEntities(List<MaterialItem> items, String location) {
        List<MaterialEntity> entities = new ArrayList<>();
        for (MaterialItem item : items) {
            MaterialEntity entity = new MaterialEntity(
                    item.getName(),
                    item.getUnit(),
                    item.getUnitPrice(),
                    item.getCategory(),
                    location
            );
            entities.add(entity);
        }
        return entities;
    }
}
