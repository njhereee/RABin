package com.rabin.rabinapp.viewmodel;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import com.rabin.rabinapp.database.entity.MaterialEntity;
import com.rabin.rabinapp.database.entity.ServiceEntity;
import com.rabin.rabinapp.model.MaterialItem;
import com.rabin.rabinapp.model.ServiceItem;
import com.rabin.rabinapp.repository.MaterialRepository;
import com.rabin.rabinapp.repository.ServiceRepository;
import com.rabin.rabinapp.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class ManualInputViewModel extends AndroidViewModel {
    private static final String TAG = "ManualInputViewModel";
    private MaterialRepository materialRepository;
    private ServiceRepository serviceRepository;
    private SessionManager sessionManager;
    private ExecutorService executorService;
    private AtomicBoolean isLoadingData = new AtomicBoolean(false);
    
    // LiveData from Room (observable)
    private LiveData<List<MaterialEntity>> materialsEntities;
    private LiveData<List<ServiceEntity>> servicesEntities;
    
    // Transformed LiveData (for internal use)
    private LiveData<List<MaterialItem>> materialsFromRoom;
    private LiveData<List<ServiceItem>> servicesFromRoom;
    
    // Converted to MaterialItem/ServiceItem for UI (using MediatorLiveData to merge with quantities)
    public MediatorLiveData<List<MaterialItem>> materials;
    public MediatorLiveData<List<ServiceItem>> services;
    
    // Quantity tracking (stored separately as it's user input)
    private MutableLiveData<List<MaterialItem>> materialsWithQuantity = new MutableLiveData<>();
    private MutableLiveData<List<ServiceItem>> servicesWithQuantity = new MutableLiveData<>();
    
    public MutableLiveData<Double> totalAmount = new MutableLiveData<>();
    public MutableLiveData<Integer> selectedItemsCount = new MutableLiveData<>();
    public MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    public MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public ManualInputViewModel(Application application) {
        super(application);
        Log.d(TAG, "=== ManualInputViewModel CONSTRUCTOR STARTED ===");
        try {
            materialRepository = new MaterialRepository(application);
            serviceRepository = new ServiceRepository(application);
            sessionManager = new SessionManager(application);
            executorService = Executors.newSingleThreadExecutor();
            isLoading.setValue(false);
            Log.d(TAG, "ViewModel initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "ERROR in ViewModel constructor: " + e.getMessage(), e);
            throw e;
        }
        
        String location = sessionManager.getLocation();
        if (location == null || location.isEmpty()) {
            location = "Jakarta";
            sessionManager.setLocation(location);
        }
        
        // Store location for later use
        currentLocation = location;
        
        // Get LiveData from Room
        materialsEntities = materialRepository.getMaterialsByLocation(location);
        servicesEntities = serviceRepository.getServicesByLocation(location);
        
        // Transform entities to items for UI
        materialsFromRoom = Transformations.map(materialsEntities, entities -> {
            List<MaterialItem> items = new ArrayList<>();
            if (entities != null) {
                for (MaterialEntity entity : entities) {
                    MaterialItem item = new MaterialItem(
                            entity.getName(),
                            entity.getUnit(),
                            entity.getUnitPrice(),
                            entity.getCategory()
                    );
                    items.add(item);
                }
            }
            return items;
        });
        
        // Transform services entities to items for UI (use instance variable, not local)
        servicesFromRoom = Transformations.map(servicesEntities, entities -> {
            List<ServiceItem> items = new ArrayList<>();
            if (entities != null) {
                for (ServiceEntity entity : entities) {
                    ServiceItem item = new ServiceItem(
                            entity.getName(),
                            entity.getUnit(),
                            entity.getUnitPrice(),
                            entity.getCategory()
                    );
                    items.add(item);
                }
            }
            return items;
        });
        
        // Merge Room data with quantities using MediatorLiveData
        materials = new MediatorLiveData<List<MaterialItem>>();
        
        materials.addSource(materialsFromRoom, roomItems -> {
            // Always update, even if empty, to ensure UI gets notified
            if (roomItems != null) {
                List<MaterialItem> merged = mergeQuantities(roomItems, materialsWithQuantity.getValue());
                materials.setValue(merged);
                Log.d(TAG, "Materials from Room updated: " + roomItems.size() + " items");
            } else {
                materials.setValue(new ArrayList<>());
                Log.d(TAG, "Materials from Room is null");
            }
        });
        materials.addSource(materialsWithQuantity, quantities -> {
            List<MaterialItem> roomItems = materialsFromRoom.getValue();
            if (roomItems != null) {
                List<MaterialItem> merged = mergeQuantities(roomItems, quantities);
                materials.setValue(merged);
            }
        });
        
        services = new MediatorLiveData<List<ServiceItem>>();
        
        services.addSource(servicesFromRoom, roomItems -> {
            Log.d(TAG, "=== servicesFromRoom observer triggered ===");
            Log.d(TAG, "roomItems: " + (roomItems != null ? roomItems.size() + " items" : "null"));
            
            // Always update, even if empty, to ensure UI gets notified (same as materials)
            if (roomItems != null) {
                List<ServiceItem> merged = mergeServiceQuantities(roomItems, servicesWithQuantity.getValue());
                services.setValue(merged);
                Log.d(TAG, "✓ Services from Room updated: " + roomItems.size() + " items -> merged: " + merged.size() + " items");
                
                // Log first few items for verification
                if (merged.size() > 0) {
                    Log.d(TAG, "Sample merged services:");
                    for (int i = 0; i < Math.min(3, merged.size()); i++) {
                        Log.d(TAG, "  - " + merged.get(i).getName() + " (" + merged.get(i).getCategory() + ")");
                    }
                } else {
                    Log.w(TAG, "⚠ Merged services list is empty (roomItems was empty)");
                }
            } else {
                services.setValue(new ArrayList<>());
                Log.w(TAG, "⚠ Services from Room is null - setting empty list");
            }
        });
        services.addSource(servicesWithQuantity, quantities -> {
            List<ServiceItem> roomItems = servicesFromRoom.getValue();
            if (roomItems != null) {
                List<ServiceItem> merged = mergeServiceQuantities(roomItems, quantities);
                services.setValue(merged);
            }
        });
        
        // Initialize quantity tracking
        materialsWithQuantity.setValue(new ArrayList<>());
        servicesWithQuantity.setValue(new ArrayList<>());
        
        // Load data from Room/JSON if not already loaded
        // This ensures data is available when ViewModel is first created
        final String finalLocation = location; // Make final for lambda
        android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        mainHandler.postDelayed(() -> {
            // Check Room database directly instead of LiveData (which might be empty initially)
            com.rabin.rabinapp.database.AppDatabase db = com.rabin.rabinapp.database.AppDatabase.getInstance(getApplication());
            int materialCount = db.materialDao().getMaterialCountByLocation(finalLocation);
            int serviceCount = db.serviceDao().getServiceCountByLocation(finalLocation);
            
            Log.d(TAG, "ViewModel initialized - Room check: Materials: " + materialCount + ", Services: " + serviceCount);
            
            if (materialCount == 0 || serviceCount == 0) {
                Log.d(TAG, "Room database is empty, loading from JSON...");
                loadData();
            } else {
                Log.d(TAG, "Room database has data, LiveData will update automatically");
            }
        }, 500); // Increased delay to ensure Room is ready
    }
    
    // Helper to merge service quantities
    private List<ServiceItem> mergeServiceQuantities(List<ServiceItem> freshItems, List<ServiceItem> itemsWithQuantity) {
        if (freshItems == null) freshItems = new ArrayList<>();
        if (itemsWithQuantity == null || itemsWithQuantity.isEmpty()) return freshItems;
        
        // Create a map for quick lookup
        java.util.Map<String, Integer> quantityMap = new java.util.HashMap<>();
        for (ServiceItem item : itemsWithQuantity) {
            quantityMap.put(item.getName() + "|" + item.getUnit() + "|" + item.getCategory(), item.getQuantity());
        }
        
        // Apply quantities
        for (ServiceItem item : freshItems) {
            String key = item.getName() + "|" + item.getUnit() + "|" + item.getCategory();
            if (quantityMap.containsKey(key)) {
                item.setQuantity(quantityMap.get(key));
            }
        }
        
        return freshItems;
    }

    // Track if data has been loaded to prevent multiple loads
    private static final java.util.Set<String> loadedLocations = java.util.Collections.synchronizedSet(new java.util.HashSet<String>());
    private String currentLocation = null;
    
    public void loadData() {
        // Prevent multiple simultaneous loads
        if (isLoadingData.get()) {
            Log.d(TAG, "Data is already loading, skipping...");
            return;
        }
        
        String location = sessionManager.getLocation();
        if (location == null || location.isEmpty()) {
            location = "Jakarta";
            sessionManager.setLocation(location);
        }
        
        // Make location final for use in lambda
        final String finalLocation = location;
        
        // Check if data for this location has already been loaded
        String locationKey = finalLocation + "_" + com.rabin.rabinapp.utils.LocaleHelper.getLanguage(getApplication());
        if (loadedLocations.contains(locationKey) && currentLocation != null && currentLocation.equals(finalLocation)) {
            Log.d(TAG, "Data for location " + locationKey + " already loaded, skipping...");
            return;
        }
        
        // Check if executor service is still running
        if (executorService == null || executorService.isShutdown()) {
            Log.e(TAG, "Executor service is not available, recreating...");
            executorService = Executors.newSingleThreadExecutor();
        }
        
        Log.d(TAG, "Starting to load data from Room/JSON for location: " + finalLocation);
        isLoadingData.set(true);
        isLoading.setValue(true);
        errorMessage.setValue(null);
        currentLocation = finalLocation;
        
        try {
            executorService.execute(() -> {
                try {
                    Log.d(TAG, "Loading data for location: " + finalLocation);
                    
                    // Check Room database first - if data exists, don't load from JSON
                    int materialCount = materialRepository.getMaterialsByLocation(finalLocation).getValue() != null ? 
                        materialRepository.getMaterialsByLocation(finalLocation).getValue().size() : 0;
                    int serviceCount = serviceRepository.getServicesByLocation(finalLocation).getValue() != null ? 
                        serviceRepository.getServicesByLocation(finalLocation).getValue().size() : 0;
                    
                    // Use synchronous check
                    com.rabin.rabinapp.database.AppDatabase db = com.rabin.rabinapp.database.AppDatabase.getInstance(getApplication());
                    materialCount = db.materialDao().getMaterialCountByLocation(finalLocation);
                    serviceCount = db.serviceDao().getServiceCountByLocation(finalLocation);
                    
                    Log.d(TAG, "Room database check - Materials: " + materialCount + ", Services: " + serviceCount);
                    
                    // Load materials if empty
                    if (materialCount == 0) {
                        Log.d(TAG, "Materials are empty, loading from JSON...");
                        materialRepository.loadMaterialsFromJSONToDatabase(getApplication(), finalLocation);
                    }
                    
                    // Load services if empty - IMPORTANT: Check separately for services
                    if (serviceCount == 0) {
                        Log.d(TAG, "Services are empty, loading from JSON...");
                        serviceRepository.loadServicesFromJSONToDatabase(getApplication(), finalLocation);
                        
                        // Wait for services to load with retry mechanism
                        int maxRetries = 10;
                        int retryCount = 0;
                        int verifyServiceCount = 0;
                        while (retryCount < maxRetries && verifyServiceCount == 0) {
                            try {
                                Thread.sleep(500); // Wait 500ms between retries
                                verifyServiceCount = db.serviceDao().getServiceCountByLocation(finalLocation);
                                retryCount++;
                                Log.d(TAG, "Retry " + retryCount + "/" + maxRetries + " - Service count: " + verifyServiceCount);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                break;
                            }
                        }
                        
                        if (verifyServiceCount == 0) {
                            Log.e(TAG, "✗ ERROR: Services still empty after " + maxRetries + " retries!");
                        } else {
                            Log.d(TAG, "✓ Services loaded successfully: " + verifyServiceCount + " items");
                        }
                    }
                    
                    // Wait a bit more for Room to fully update
                    try {
                        Thread.sleep(1000); // Additional wait time
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    
                    // Verify data was loaded and force refresh LiveData
                    int verifyMaterialCount = db.materialDao().getMaterialCountByLocation(finalLocation);
                    int verifyServiceCount = db.serviceDao().getServiceCountByLocation(finalLocation);
                    Log.d(TAG, "Final check - Materials: " + verifyMaterialCount + ", Services: " + verifyServiceCount);
                    
                    // Force refresh LiveData by posting to main thread
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                        // Get fresh data from Room and update MediatorLiveData
                        List<MaterialEntity> freshMaterials = db.materialDao().getAllMaterialsByLocationSync(finalLocation);
                        List<ServiceEntity> freshServices = db.serviceDao().getAllServicesByLocationSync(finalLocation);
                        
                        Log.d(TAG, "Fresh data retrieved - Materials: " + (freshMaterials != null ? freshMaterials.size() : 0) + 
                            ", Services: " + (freshServices != null ? freshServices.size() : 0));
                        
                        if (freshMaterials != null && !freshMaterials.isEmpty()) {
                            List<MaterialItem> materialItems = new ArrayList<>();
                            for (MaterialEntity entity : freshMaterials) {
                                materialItems.add(new MaterialItem(
                                    entity.getName(),
                                    entity.getUnit(),
                                    entity.getUnitPrice(),
                                    entity.getCategory()
                                ));
                            }
                            materials.setValue(materialItems);
                            Log.d(TAG, "✓ Force updated materials LiveData: " + materialItems.size() + " items");
                        } else {
                            Log.w(TAG, "⚠ No materials found after loading");
                        }
                        
                        // ALWAYS update services LiveData, even if empty, to trigger observers
                        List<ServiceItem> serviceItems = new ArrayList<>();
                        if (freshServices != null && !freshServices.isEmpty()) {
                            for (ServiceEntity entity : freshServices) {
                                serviceItems.add(new ServiceItem(
                                    entity.getName(),
                                    entity.getUnit(),
                                    entity.getUnitPrice(),
                                    entity.getCategory()
                                ));
                            }
                            
                            Log.d(TAG, "=== FORCE UPDATING SERVICES LIVEDATA ===");
                            Log.d(TAG, "Service items created: " + serviceItems.size() + " items");
                            
                            // Log first few services for verification
                            if (serviceItems.size() > 0) {
                                Log.d(TAG, "Sample services before setting LiveData:");
                                for (int i = 0; i < Math.min(5, serviceItems.size()); i++) {
                                    Log.d(TAG, "  [" + i + "] " + serviceItems.get(i).getName() + 
                                        " | " + serviceItems.get(i).getCategory() + 
                                        " | " + serviceItems.get(i).getUnit() + 
                                        " | " + serviceItems.get(i).getUnitPrice());
                                }
                            }
                        } else {
                            Log.e(TAG, "✗✗✗ NO SERVICES FOUND AFTER LOADING - THIS IS THE PROBLEM! ✗✗✗");
                            Log.e(TAG, "  - Service count in Room: " + verifyServiceCount);
                            Log.e(TAG, "  - freshServices is " + (freshServices == null ? "null" : "empty"));
                            Log.e(TAG, "  - Location: " + finalLocation);
                            
                            // Try to load again with force reload
                            Log.e(TAG, "Attempting to force reload services from JSON...");
                            serviceRepository.loadServicesFromJSONToDatabase(getApplication(), finalLocation);
                            
                            // Wait a bit more and check again
                            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                                List<ServiceEntity> retryServices = db.serviceDao().getAllServicesByLocationSync(finalLocation);
                                if (retryServices != null && !retryServices.isEmpty()) {
                                    Log.d(TAG, "✓ Retry successful - found " + retryServices.size() + " services");
                                    List<ServiceItem> retryItems = new ArrayList<>();
                                    for (ServiceEntity entity : retryServices) {
                                        retryItems.add(new ServiceItem(
                                            entity.getName(),
                                            entity.getUnit(),
                                            entity.getUnitPrice(),
                                            entity.getCategory()
                                        ));
                                    }
                                    services.setValue(retryItems);
                                    servicesWithQuantity.setValue(new ArrayList<>());
                                    Log.d(TAG, "✓ Retry - Updated services LiveData: " + retryItems.size() + " items");
                                } else {
                                    Log.e(TAG, "✗ Retry failed - still no services");
                                }
                            }, 2000);
                        }
                        
                        // ALWAYS set value, even if empty, to ensure observers are notified
                        services.setValue(serviceItems);
                        servicesWithQuantity.setValue(new ArrayList<>());
                        Log.d(TAG, "✓ Force updated services LiveData: " + serviceItems.size() + " items");
                        
                        // Verify LiveData was updated
                        List<ServiceItem> verifyServices = services.getValue();
                        Log.d(TAG, "Verification - services.getValue(): " + (verifyServices != null ? verifyServices.size() : 0) + " items");
                        
                        // Force trigger observer by posting again
                        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                            List<ServiceItem> currentServices = services.getValue();
                            if (currentServices != null && !currentServices.isEmpty()) {
                                Log.d(TAG, "✓✓✓ Services LiveData is ready: " + currentServices.size() + " items ✓✓✓");
                            } else {
                                Log.w(TAG, "⚠ Services LiveData is still empty after force update");
                            }
                        });
                    });
                    
                    // Mark as loaded
                    loadedLocations.add(locationKey);
                    
                    Log.d(TAG, "Data loading completed. LiveData has been updated.");
                    
                } catch (Exception e) {
                    Log.e(TAG, "Error loading data: " + e.getMessage(), e);
                    errorMessage.postValue("Error loading data: " + e.getMessage());
                } finally {
                    Log.d(TAG, "Setting isLoading to false");
                    isLoading.postValue(false);
                    isLoadingData.set(false);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error executing load task: " + e.getMessage(), e);
            isLoading.setValue(false);
            isLoadingData.set(false);
            errorMessage.setValue("Error starting data load: " + e.getMessage());
        }
    }

    public void reloadData() {
        // Get new location from SessionManager
        String newLocation = sessionManager.getLocation();
        if (newLocation == null || newLocation.isEmpty()) {
            newLocation = "Jakarta";
            sessionManager.setLocation(newLocation);
        }
        
        // If location changed, update LiveData sources
        if (currentLocation == null || !currentLocation.equals(newLocation)) {
            Log.d(TAG, "Location changed from " + currentLocation + " to " + newLocation + ", updating LiveData sources");
            currentLocation = newLocation;
            
            // Update LiveData sources for new location
            materialsEntities = materialRepository.getMaterialsByLocation(newLocation);
            servicesEntities = serviceRepository.getServicesByLocation(newLocation);
            
            // Recreate Transformations
            materialsFromRoom = Transformations.map(materialsEntities, entities -> {
                List<MaterialItem> items = new ArrayList<>();
                if (entities != null) {
                    for (MaterialEntity entity : entities) {
                        MaterialItem item = new MaterialItem(
                                entity.getName(),
                                entity.getUnit(),
                                entity.getUnitPrice(),
                                entity.getCategory()
                        );
                        items.add(item);
                    }
                }
                return items;
            });
            
            servicesFromRoom = Transformations.map(servicesEntities, entities -> {
                List<ServiceItem> items = new ArrayList<>();
                if (entities != null) {
                    for (ServiceEntity entity : entities) {
                        ServiceItem item = new ServiceItem(
                                entity.getName(),
                                entity.getUnit(),
                                entity.getUnitPrice(),
                                entity.getCategory()
                        );
                        items.add(item);
                    }
                }
                return items;
            });
            
            // Remove all old sources (need to remove the transformed LiveData, not entities)
            // We need to remove the source that was added in constructor
            // Since we can't directly remove, we'll clear and re-add
            materials.removeSource(materialsFromRoom);
            services.removeSource(servicesFromRoom);
            
            // Add new sources
            materials.addSource(materialsFromRoom, roomItems -> {
                if (roomItems != null) {
                    List<MaterialItem> merged = mergeQuantities(roomItems, materialsWithQuantity.getValue());
                    materials.setValue(merged);
                    Log.d(TAG, "Materials from Room updated: " + roomItems.size() + " items");
                } else {
                    materials.setValue(new ArrayList<>());
                    Log.d(TAG, "Materials from Room is null");
                }
            });
            
            services.addSource(servicesFromRoom, roomItems -> {
                if (roomItems != null) {
                    List<ServiceItem> merged = mergeServiceQuantities(roomItems, servicesWithQuantity.getValue());
                    services.setValue(merged);
                    Log.d(TAG, "Services from Room updated: " + roomItems.size() + " items");
                } else {
                    services.setValue(new ArrayList<>());
                    Log.d(TAG, "Services from Room is null");
                }
            });
        }
        
        // Clear loaded locations to force reload
        loadedLocations.clear();
        // Reload data with new location
        loadData();
    }

    public void updateMaterialQuantity(int position, int quantity) {
        List<MaterialItem> materialList = materials.getValue();
        if (materialList != null && position >= 0 && position < materialList.size()) {
            MaterialItem item = materialList.get(position);
            if (item.getQuantity() != quantity) {
                item.setQuantity(quantity);
                // Update quantity tracking without triggering full list update
                List<MaterialItem> currentQuantities = materialsWithQuantity.getValue();
                if (currentQuantities == null) {
                    currentQuantities = new ArrayList<>();
                }
                // Find and update the item in quantity list
                boolean found = false;
                for (MaterialItem qItem : currentQuantities) {
                    if (qItem.getName().equals(item.getName()) && 
                        qItem.getUnit().equals(item.getUnit()) &&
                        qItem.getCategory().equals(item.getCategory())) {
                        qItem.setQuantity(quantity);
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    MaterialItem newItem = new MaterialItem(item.getName(), item.getUnit(), 
                        item.getUnitPrice(), item.getCategory());
                    newItem.setQuantity(quantity);
                    currentQuantities.add(newItem);
                }
                materialsWithQuantity.setValue(currentQuantities);
                updateTotal();
            }
        }
    }

    public void updateServiceQuantity(int position, int quantity) {
        List<ServiceItem> serviceList = services.getValue();
        if (serviceList != null && position >= 0 && position < serviceList.size()) {
            ServiceItem item = serviceList.get(position);
            if (item.getQuantity() != quantity) {
                item.setQuantity(quantity);
                // Update quantity tracking without triggering full list update
                List<ServiceItem> currentQuantities = servicesWithQuantity.getValue();
                if (currentQuantities == null) {
                    currentQuantities = new ArrayList<>();
                }
                // Find and update the item in quantity list
                boolean found = false;
                for (ServiceItem qItem : currentQuantities) {
                    if (qItem.getName().equals(item.getName()) && 
                        qItem.getUnit().equals(item.getUnit()) &&
                        qItem.getCategory().equals(item.getCategory())) {
                        qItem.setQuantity(quantity);
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    ServiceItem newItem = new ServiceItem(item.getName(), item.getUnit(), 
                        item.getUnitPrice(), item.getCategory());
                    newItem.setQuantity(quantity);
                    currentQuantities.add(newItem);
                }
                servicesWithQuantity.setValue(currentQuantities);
                updateTotal();
            }
        }
    }
    
    // Merge quantities from user input with fresh data from Room
    private List<MaterialItem> mergeQuantities(List<MaterialItem> freshItems, List<MaterialItem> itemsWithQuantity) {
        if (freshItems == null) freshItems = new ArrayList<>();
        if (itemsWithQuantity == null || itemsWithQuantity.isEmpty()) return freshItems;
        
        // Create a map for quick lookup
        java.util.Map<String, Integer> quantityMap = new java.util.HashMap<>();
        for (MaterialItem item : itemsWithQuantity) {
            quantityMap.put(item.getName() + "|" + item.getUnit() + "|" + item.getCategory(), item.getQuantity());
        }
        
        // Apply quantities
        for (MaterialItem item : freshItems) {
            String key = item.getName() + "|" + item.getUnit() + "|" + item.getCategory();
            if (quantityMap.containsKey(key)) {
                item.setQuantity(quantityMap.get(key));
            }
        }
        
        return freshItems;
    }

    private void updateTotal() {
        double total = 0;
        int count = 0;
        
        List<MaterialItem> materialList = materials.getValue();
        if (materialList != null) {
            for (MaterialItem item : materialList) {
                if (item.getQuantity() > 0) {
                    total += item.getSubtotal();
                    count++;
                }
            }
        }
        
        List<ServiceItem> serviceList = services.getValue();
        if (serviceList != null) {
            for (ServiceItem item : serviceList) {
                if (item.getQuantity() > 0) {
                    total += item.getSubtotal();
                    count++;
                }
            }
        }
        
        totalAmount.setValue(total);
        selectedItemsCount.setValue(count);
    }

    public List<com.rabin.rabinapp.model.SummaryItem> getSelectedItems() {
        List<com.rabin.rabinapp.model.SummaryItem> summaryItems = new ArrayList<>();
        
        List<MaterialItem> materialList = materials.getValue();
        if (materialList != null) {
            for (MaterialItem item : materialList) {
                if (item.getQuantity() > 0) {
                    summaryItems.add(new com.rabin.rabinapp.model.SummaryItem(
                            item.getName(),
                            item.getUnit(),
                            item.getQuantity(),
                            item.getUnitPrice(),
                            true
                    ));
                }
            }
        }
        
        List<ServiceItem> serviceList = services.getValue();
        if (serviceList != null) {
            for (ServiceItem item : serviceList) {
                if (item.getQuantity() > 0) {
                    summaryItems.add(new com.rabin.rabinapp.model.SummaryItem(
                            item.getName(),
                            item.getUnit(),
                            item.getQuantity(),
                            item.getUnitPrice(),
                            false
                    ));
                }
            }
        }
        
        return summaryItems;
    }

    /**
     * Load data from HouseType and auto-fill materials and services
     */
    public void loadFromHouseType(long houseTypeId) {
        executorService.execute(() -> {
            try {
                com.rabin.rabinapp.repository.HouseTypeRepository houseTypeRepo = 
                        new com.rabin.rabinapp.repository.HouseTypeRepository(getApplication());
                
                List<com.rabin.rabinapp.database.entity.HouseTypeMaterial> houseMaterials = 
                        houseTypeRepo.getMaterialsByHouseTypeId(houseTypeId);
                List<com.rabin.rabinapp.database.entity.HouseTypeLabor> houseLabors = 
                        houseTypeRepo.getLaborsByHouseTypeId(houseTypeId);
                
                // Get current materials and services
                List<MaterialItem> currentMaterials = materials.getValue();
                List<ServiceItem> currentServices = services.getValue();
                
                if (currentMaterials == null || currentServices == null) {
                    Log.w(TAG, "Materials or services not loaded yet, cannot auto-fill");
                    return;
                }
                
                // Create maps for quick lookup - use multiple keys for flexible matching
                java.util.Map<String, MaterialItem> materialMap = new java.util.HashMap<>();
                for (MaterialItem item : currentMaterials) {
                    // Add exact match key
                    String exactKey = item.getName().toLowerCase().trim() + "|" + item.getUnit().toLowerCase().trim();
                    materialMap.put(exactKey, item);
                    
                    // Add name-only key for partial matching
                    String nameKey = item.getName().toLowerCase().trim();
                    if (!materialMap.containsKey(nameKey)) {
                        materialMap.put(nameKey, item);
                    }
                }
                
                java.util.Map<String, ServiceItem> serviceMap = new java.util.HashMap<>();
                for (ServiceItem item : currentServices) {
                    // Add exact match key
                    String exactKey = item.getName().toLowerCase().trim() + "|" + item.getUnit().toLowerCase().trim();
                    serviceMap.put(exactKey, item);
                    
                    // Add name-only key for partial matching
                    String nameKey = item.getName().toLowerCase().trim();
                    if (!serviceMap.containsKey(nameKey)) {
                        serviceMap.put(nameKey, item);
                    }
                }
                
                // Match and set quantities for materials
                int matchedMaterials = 0;
                int unmatchedMaterials = 0;
                for (com.rabin.rabinapp.database.entity.HouseTypeMaterial houseMaterial : houseMaterials) {
                    String exactKey = houseMaterial.getName().toLowerCase().trim() + "|" + houseMaterial.getUnit().toLowerCase().trim();
                    String nameKey = houseMaterial.getName().toLowerCase().trim();
                    
                    MaterialItem matchedItem = null;
                    if (materialMap.containsKey(exactKey)) {
                        matchedItem = materialMap.get(exactKey);
                    } else if (materialMap.containsKey(nameKey)) {
                        matchedItem = materialMap.get(nameKey);
                    }
                    
                    if (matchedItem != null) {
                        // Convert double quantity to int (round to nearest)
                        int quantity = (int) Math.round(houseMaterial.getQuantity());
                        matchedItem.setQuantity(matchedItem.getQuantity() + quantity); // Add to existing quantity
                        matchedMaterials++;
                        Log.d(TAG, "Matched material: " + houseMaterial.getName() + " -> " + matchedItem.getName() + " (qty: " + quantity + ")");
                    } else {
                        unmatchedMaterials++;
                        Log.w(TAG, "No match found for material: " + houseMaterial.getName() + " (" + houseMaterial.getUnit() + ")");
                    }
                }
                
                // Match and set quantities for services/labors
                int matchedServices = 0;
                int unmatchedServices = 0;
                for (com.rabin.rabinapp.database.entity.HouseTypeLabor houseLabor : houseLabors) {
                    String exactKey = houseLabor.getName().toLowerCase().trim() + "|" + houseLabor.getUnit().toLowerCase().trim();
                    String nameKey = houseLabor.getName().toLowerCase().trim();
                    
                    ServiceItem matchedItem = null;
                    if (serviceMap.containsKey(exactKey)) {
                        matchedItem = serviceMap.get(exactKey);
                    } else if (serviceMap.containsKey(nameKey)) {
                        matchedItem = serviceMap.get(nameKey);
                    }
                    
                    if (matchedItem != null) {
                        // Convert double quantity to int (round to nearest)
                        int quantity = (int) Math.round(houseLabor.getQuantity());
                        matchedItem.setQuantity(matchedItem.getQuantity() + quantity); // Add to existing quantity
                        matchedServices++;
                        Log.d(TAG, "Matched labor: " + houseLabor.getName() + " -> " + matchedItem.getName() + " (qty: " + quantity + ")");
                    } else {
                        unmatchedServices++;
                        Log.w(TAG, "No match found for labor: " + houseLabor.getName() + " (" + houseLabor.getUnit() + ")");
                    }
                }
                
                // Update LiveData
                materialsWithQuantity.postValue(new ArrayList<>(currentMaterials));
                servicesWithQuantity.postValue(new ArrayList<>(currentServices));
                
                Log.d(TAG, "Auto-filled from HouseType: " + matchedMaterials + " materials matched, " + 
                      unmatchedMaterials + " unmatched; " + matchedServices + " services matched, " + 
                      unmatchedServices + " unmatched");
                
                // Show toast with results
                String resultMsg = "Auto-fill: " + matchedMaterials + " material, " + matchedServices + " upah";
                if (unmatchedMaterials > 0 || unmatchedServices > 0) {
                    resultMsg += " (" + (unmatchedMaterials + unmatchedServices) + " tidak ditemukan)";
                }
                android.widget.Toast.makeText(getApplication(), resultMsg, android.widget.Toast.LENGTH_LONG).show();
                
            } catch (Exception e) {
                Log.e(TAG, "Error loading from HouseType: " + e.getMessage(), e);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}
