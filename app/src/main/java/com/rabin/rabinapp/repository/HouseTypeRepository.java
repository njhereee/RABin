package com.rabin.rabinapp.repository;

import android.content.Context;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.rabin.rabinapp.database.AppDatabase;
import com.rabin.rabinapp.database.dao.HouseTypeDao;
import com.rabin.rabinapp.database.entity.HouseType;
import com.rabin.rabinapp.database.entity.HouseTypeMaterial;
import com.rabin.rabinapp.database.entity.HouseTypeLabor;
import com.rabin.rabinapp.utils.HouseTypeJSONLoader;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HouseTypeRepository {
    private static final String TAG = "HouseTypeRepository";
    private HouseTypeDao houseTypeDao;
    private ExecutorService executorService;

    public HouseTypeRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        this.houseTypeDao = database.houseTypeDao();
        this.executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Import all house types from JSON files
     */
    public void importHouseTypesFromJSON(Context context, String location, ImportCallback callback) {
        executorService.execute(() -> {
            try {
                Log.d(TAG, "Starting import for location: " + location);
                
                // Load all house types from JSON
                List<HouseTypeJSONLoader.HouseTypeData> houseTypesData = 
                        HouseTypeJSONLoader.loadAllHouseTypes(context, location);
                
                if (houseTypesData.isEmpty()) {
                    Log.w(TAG, "No house types found to import");
                    if (callback != null) {
                        callback.onImportComplete(0, "No house types found to import");
                    }
                    return;
                }
                
                // Delete existing house types for this location
                houseTypeDao.deleteAllByLocation(location);
                
                int importedCount = 0;
                for (HouseTypeJSONLoader.HouseTypeData data : houseTypesData) {
                    try {
                        // Aggregate materials and labors
                        data = HouseTypeJSONLoader.aggregateHouseTypeData(data);
                        
                        // Verify house type data before insert
                        if (data.houseType == null) {
                            Log.e(TAG, "HouseType is null, skipping...");
                            continue;
                        }
                        
                        Log.d(TAG, "Inserting house type: " + data.houseType.getType() + 
                              " (Location: " + data.houseType.getLocation() + 
                              ", Category: " + data.houseType.getCategory() + ")");
                        
                        // Insert house type
                        long houseTypeId = houseTypeDao.insertHouseType(data.houseType);
                        Log.d(TAG, "Inserted house type with ID: " + houseTypeId);
                        
                        // Verify insertion
                        HouseType inserted = houseTypeDao.getHouseTypeById(houseTypeId);
                        if (inserted == null) {
                            Log.e(TAG, "ERROR: House type was not inserted! ID: " + houseTypeId);
                            continue;
                        }
                        
                        // Set houseTypeId for materials and labors
                        for (HouseTypeMaterial material : data.materials) {
                            material.setHouseTypeId(houseTypeId);
                        }
                        for (HouseTypeLabor labor : data.labors) {
                            labor.setHouseTypeId(houseTypeId);
                        }
                        
                        // Insert materials and labors
                        if (!data.materials.isEmpty()) {
                            try {
                                houseTypeDao.insertMaterials(data.materials);
                                Log.d(TAG, "Inserted " + data.materials.size() + " materials");
                            } catch (Exception e) {
                                Log.e(TAG, "Error inserting materials: " + e.getMessage(), e);
                            }
                        }
                        if (!data.labors.isEmpty()) {
                            try {
                                houseTypeDao.insertLabors(data.labors);
                                Log.d(TAG, "Inserted " + data.labors.size() + " labors");
                            } catch (Exception e) {
                                Log.e(TAG, "Error inserting labors: " + e.getMessage(), e);
                            }
                        }
                        
                        importedCount++;
                        Log.d(TAG, "✓ Successfully imported house type: " + data.houseType.getType() + 
                              " (Materials: " + data.materials.size() + 
                              ", Labors: " + data.labors.size() + ")");
                    } catch (Exception e) {
                        Log.e(TAG, "✗ Error importing house type: " + 
                              (data != null && data.houseType != null ? data.houseType.getType() : "Unknown"), e);
                        e.printStackTrace();
                    }
                }
                
                Log.d(TAG, "Import complete. Imported " + importedCount + " house types");
                
                // Verify data was inserted
                int countAfterImport = houseTypeDao.getHouseTypeCountByLocation(location);
                Log.d(TAG, "House type count in database after import: " + countAfterImport);
                
                // List all house types for debugging
                List<HouseType> allTypes = houseTypeDao.getAllHouseTypesByLocationSync(location);
                Log.d(TAG, "All house types in database for location '" + location + "':");
                for (HouseType ht : allTypes) {
                    Log.d(TAG, "  - " + ht.getType() + " (ID: " + ht.getId() + 
                          ", Location: " + ht.getLocation() + 
                          ", Category: " + ht.getCategory() + ")");
                }
                
                if (callback != null) {
                    String message = "Successfully imported " + importedCount + " house types";
                    if (countAfterImport != importedCount) {
                        message += " (Database count: " + countAfterImport + ")";
                    }
                    callback.onImportComplete(importedCount, message);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error importing house types: " + e.getMessage(), e);
                if (callback != null) {
                    callback.onImportComplete(0, "Error: " + e.getMessage());
                }
            }
        });
    }

    public LiveData<List<HouseType>> getAllHouseTypesByLocation(String location) {
        return houseTypeDao.getAllHouseTypesByLocation(location);
    }

    public List<HouseType> getAllHouseTypesByLocationSync(String location) {
        return houseTypeDao.getAllHouseTypesByLocationSync(location);
    }

    public HouseType getHouseTypeById(long id) {
        return houseTypeDao.getHouseTypeById(id);
    }

    public HouseType getHouseTypeByTypeAndLocation(String type, String location) {
        return houseTypeDao.getHouseTypeByTypeAndLocation(type, location);
    }

    public List<HouseTypeMaterial> getMaterialsByHouseTypeId(long houseTypeId) {
        return houseTypeDao.getMaterialsByHouseTypeId(houseTypeId);
    }

    public List<HouseTypeLabor> getLaborsByHouseTypeId(long houseTypeId) {
        return houseTypeDao.getLaborsByHouseTypeId(houseTypeId);
    }

    public void deleteHouseType(long id) {
        executorService.execute(() -> {
            houseTypeDao.deleteHouseType(id);
        });
    }

    public int getHouseTypeCountByLocation(String location) {
        return houseTypeDao.getHouseTypeCountByLocation(location);
    }

    public LiveData<List<HouseType>> getHouseTypesByLocationAndCategory(String location, String category) {
        return houseTypeDao.getHouseTypesByLocationAndCategory(location, category);
    }

    public LiveData<List<HouseType>> searchHouseTypes(String location, String query) {
        return houseTypeDao.searchHouseTypes(location, query);
    }

    public List<String> getCategoriesByLocation(String location) {
        return houseTypeDao.getCategoriesByLocation(location);
    }

    public interface ImportCallback {
        void onImportComplete(int count, String message);
    }
}

