package com.rabin.rabinapp.repository;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.rabin.rabinapp.database.AppDatabase;
import com.rabin.rabinapp.database.dao.ServiceDao;
import com.rabin.rabinapp.database.entity.ServiceEntity;
import com.rabin.rabinapp.model.ServiceItem;
import com.rabin.rabinapp.utils.JSONLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServiceRepository {
    private static final String TAG = "ServiceRepository";
    private ServiceDao serviceDao;
    private ExecutorService executorService;

    public ServiceRepository(Application application) {
        Log.d(TAG, "ServiceRepository constructor called");
        AppDatabase database = AppDatabase.getInstance(application);
        serviceDao = database.serviceDao();
        executorService = Executors.newSingleThreadExecutor();
        Log.d(TAG, "ServiceRepository initialized");
    }

    public LiveData<List<ServiceEntity>> getServicesByLocation(String location) {
        return serviceDao.getAllServicesByLocation(location);
    }

    public List<ServiceItem> getServices(Application application, String location) {
        // Try to get from Room first
        List<ServiceEntity> entities = serviceDao.getAllServicesByLocationSync(location);
        
        if (entities != null && !entities.isEmpty()) {
            Log.d(TAG, "Loaded " + entities.size() + " services from Room database for location: " + location);
            return convertEntitiesToItems(entities);
        }

        // If Room is empty, load from JSON and save to Room
        Log.d(TAG, "Room database is empty for location: " + location + ", loading from JSON...");
        String lang = com.rabin.rabinapp.utils.LocaleHelper.getLanguage(application);
        List<ServiceItem> items = JSONLoader.loadServices(application, location, lang);
        
        // Convert to entities and save to Room in background
        if (items != null && !items.isEmpty()) {
            executorService.execute(() -> {
                List<ServiceEntity> entitiesToSave = convertItemsToEntities(items, location);
                serviceDao.deleteAllByLocation(location);
                serviceDao.insertAll(entitiesToSave);
                Log.d(TAG, "Saved " + entitiesToSave.size() + " services to Room database for location: " + location);
            });
        }
        
        return items;
    }

    public void loadServicesFromJSONToDatabase(Application application, String location) {
        executorService.execute(() -> {
            Log.d(TAG, "=== Loading services from JSON to Room database for location: " + location + " ===");
            
            // Check if data already exists - ONLY load if database is empty
            int count = serviceDao.getServiceCountByLocation(location);
            Log.d(TAG, "Current service count in Room for " + location + ": " + count);
            
            // Verify data is not empty/corrupted even if count > 0
            List<ServiceEntity> existing = serviceDao.getAllServicesByLocationSync(location);
            boolean shouldLoad = (count == 0) || (existing == null || existing.isEmpty());
            
            if (!shouldLoad) {
                Log.d(TAG, "Services already exist in Room (" + count + " items), skipping JSON load");
                // Log first few items for verification
                if (existing != null && !existing.isEmpty()) {
                    Log.d(TAG, "Sample service items in Room:");
                    for (int i = 0; i < Math.min(3, existing.size()); i++) {
                        Log.d(TAG, "  - " + existing.get(i).getName() + " (" + existing.get(i).getCategory() + ")");
                    }
                }
                return;
            }
            
            if (count > 0 && (existing == null || existing.isEmpty())) {
                Log.w(TAG, "WARNING: Count > 0 but data is empty! Force reloading from JSON...");
            }
            
            // Load from JSON with language support - ONLY 1 file based on location + language
            String lang = com.rabin.rabinapp.utils.LocaleHelper.getLanguage(application);
            Log.d(TAG, "Loading services from JSON: location=" + location + ", language=" + lang);
            Log.d(TAG, "Will try to load: services_" + location.toLowerCase() + "_" + lang.toLowerCase() + ".json");
            
            List<ServiceItem> items = JSONLoader.loadServices(application, location, lang);
            
            Log.d(TAG, "JSONLoader returned " + (items != null ? items.size() : 0) + " items");
            
            if (items != null && !items.isEmpty()) {
                // Log first few items for verification
                Log.d(TAG, "Sample items from JSON:");
                for (int i = 0; i < Math.min(3, items.size()); i++) {
                    Log.d(TAG, "  - " + items.get(i).getName() + " (" + items.get(i).getCategory() + ")");
                }
                
                // CLEAR table first to prevent duplication
                Log.d(TAG, "Clearing existing services for location: " + location);
                serviceDao.deleteAllByLocation(location);
                
                // Convert and insert
                List<ServiceEntity> entities = convertItemsToEntities(items, location);
                Log.d(TAG, "Converted to " + entities.size() + " entities");
                
                if (entities.isEmpty()) {
                    Log.e(TAG, "✗ ERROR: Conversion resulted in 0 entities!");
                    return;
                }
                
                serviceDao.insertAll(entities);
                Log.d(TAG, "✓ SUCCESS: Loaded and saved " + entities.size() + " services from JSON to Room for location: " + location);
                
                // Verify insertion
                int newCount = serviceDao.getServiceCountByLocation(location);
                Log.d(TAG, "Verification: Room now has " + newCount + " services for location: " + location);
                
                if (newCount != entities.size()) {
                    Log.w(TAG, "⚠ WARNING: Expected " + entities.size() + " services but Room has " + newCount);
                }
                
                // Log first few inserted items
                List<ServiceEntity> verifyEntities = serviceDao.getAllServicesByLocationSync(location);
                if (verifyEntities != null && !verifyEntities.isEmpty()) {
                    Log.d(TAG, "Sample services in Room after insertion:");
                    for (int i = 0; i < Math.min(3, verifyEntities.size()); i++) {
                        Log.d(TAG, "  - " + verifyEntities.get(i).getName() + " (" + verifyEntities.get(i).getCategory() + ")");
                    }
                }
            } else {
                Log.e(TAG, "✗ ERROR: No services loaded from JSON for location: " + location);
                Log.e(TAG, "Check if file exists: res/raw/services_" + location.toLowerCase() + "_" + lang.toLowerCase() + ".json");
                Log.e(TAG, "Also check: res/raw/services_" + location.toLowerCase() + "_" + (lang.toLowerCase().equals("en") ? "id" : "en") + ".json");
                Log.e(TAG, "And: res/raw/services_" + location.toLowerCase() + ".json");
            }
        });
    }

    private List<ServiceItem> convertEntitiesToItems(List<ServiceEntity> entities) {
        List<ServiceItem> items = new ArrayList<>();
        for (ServiceEntity entity : entities) {
            ServiceItem item = new ServiceItem(
                    entity.getName(),
                    entity.getUnit(),
                    entity.getUnitPrice(),
                    entity.getCategory()
            );
            items.add(item);
        }
        return items;
    }

    private List<ServiceEntity> convertItemsToEntities(List<ServiceItem> items, String location) {
        List<ServiceEntity> entities = new ArrayList<>();
        for (ServiceItem item : items) {
            ServiceEntity entity = new ServiceEntity(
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
