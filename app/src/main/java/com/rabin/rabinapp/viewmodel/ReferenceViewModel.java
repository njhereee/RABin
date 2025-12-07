package com.rabin.rabinapp.viewmodel;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.rabin.rabinapp.model.MaterialItem;
import com.rabin.rabinapp.model.ServiceItem;
import com.rabin.rabinapp.model.SummaryItem;
import com.rabin.rabinapp.repository.TemplateRepository;
import com.rabin.rabinapp.utils.JSONLoader;
import com.rabin.rabinapp.utils.LocaleHelper;
import com.rabin.rabinapp.utils.SessionManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReferenceViewModel extends AndroidViewModel {
    private static final String TAG = "ReferenceViewModel";
    
    private SessionManager sessionManager;
    private ExecutorService executorService;
    
    // LiveData for materials and services prices
    public MutableLiveData<List<MaterialItem>> materialPrices = new MutableLiveData<>();
    public MutableLiveData<List<ServiceItem>> servicePrices = new MutableLiveData<>();
    
    // LiveData for selected items
    public MutableLiveData<List<SummaryItem>> selectedItems = new MutableLiveData<>();
    
    // LiveData for totals
    public MutableLiveData<Double> totalMaterial = new MutableLiveData<>();
    public MutableLiveData<Double> totalService = new MutableLiveData<>();
    public MutableLiveData<Double> total = new MutableLiveData<>();
    
    // Loading states
    public MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    public MutableLiveData<String> errorMessage = new MutableLiveData<>();
    
    public ReferenceViewModel(Application application) {
        super(application);
        sessionManager = new SessionManager(application);
        executorService = Executors.newSingleThreadExecutor();
        isLoading.setValue(false);
    }
    
    /**
     * Load material prices from JSON based on region
     */
    public void loadMaterialPrices(String region) {
        executorService.execute(() -> {
            try {
                isLoading.postValue(true);
                Log.d(TAG, "Loading material prices for region: " + region);
                
                String lang = LocaleHelper.getLanguage(getApplication());
                List<MaterialItem> materials = JSONLoader.loadMaterials(getApplication(), region, lang);
                
                Handler mainHandler = new Handler(Looper.getMainLooper());
                mainHandler.post(() -> {
                    materialPrices.setValue(materials);
                    isLoading.setValue(false);
                    Log.d(TAG, "Loaded " + (materials != null ? materials.size() : 0) + " material prices");
                });
            } catch (Exception e) {
                Log.e(TAG, "Error loading material prices: " + e.getMessage(), e);
                errorMessage.postValue("Error loading material prices: " + e.getMessage());
                isLoading.postValue(false);
            }
        });
    }
    
    /**
     * Load service prices from JSON based on region
     */
    public void loadServicePrices(String region) {
        executorService.execute(() -> {
            try {
                Log.d(TAG, "Loading service prices for region: " + region);
                
                String lang = LocaleHelper.getLanguage(getApplication());
                List<ServiceItem> services = JSONLoader.loadServices(getApplication(), region, lang);
                
                Handler mainHandler = new Handler(Looper.getMainLooper());
                mainHandler.post(() -> {
                    servicePrices.setValue(services);
                    Log.d(TAG, "Loaded " + (services != null ? services.size() : 0) + " service prices");
                });
            } catch (Exception e) {
                Log.e(TAG, "Error loading service prices: " + e.getMessage(), e);
                errorMessage.postValue("Error loading service prices: " + e.getMessage());
            }
        });
    }
    
    /**
     * Load template based on building type ID
     */
    public void loadTemplate(String typeId) {
        executorService.execute(() -> {
            try {
                isLoading.postValue(true);
                Log.d(TAG, "Loading template for type: " + typeId);
                
                // Get region from SessionManager
                String region = sessionManager.getLocation();
                
                // Load prices first with language support
                String lang = LocaleHelper.getLanguage(getApplication());
                List<MaterialItem> materialPriceList = JSONLoader.loadMaterials(getApplication(), region, lang);
                List<ServiceItem> servicePriceList = JSONLoader.loadServices(getApplication(), region, lang);
                
                // Get template requirements
                Map<String, Integer> materialTemplate = TemplateRepository.getMaterialTemplate(typeId);
                Map<String, Integer> serviceTemplate = TemplateRepository.getServiceTemplate(typeId);
                
                // Combine template with prices
                List<SummaryItem> items = new ArrayList<>();
                double materialTotal = 0;
                double serviceTotal = 0;
                
                // Process materials
                Map<String, MaterialItem> materialPriceMap = createMaterialPriceMap(materialPriceList);
                for (Map.Entry<String, Integer> entry : materialTemplate.entrySet()) {
                    String materialName = entry.getKey();
                    int quantity = entry.getValue();
                    
                    MaterialItem priceItem = findMaterialByName(materialPriceMap, materialName);
                    if (priceItem != null) {
                        double unitPrice = priceItem.getUnitPrice();
                        double subtotal = quantity * unitPrice;
                        materialTotal += subtotal;
                        
                        SummaryItem summaryItem = new SummaryItem(
                            materialName,
                            priceItem.getUnit(),
                            quantity,
                            unitPrice,
                            true // isMaterial
                        );
                        items.add(summaryItem);
                        Log.d(TAG, "Added material: " + materialName + " x " + quantity + " = " + subtotal);
                    } else {
                        Log.w(TAG, "Material not found in price list: " + materialName);
                    }
                }
                
                // Process services
                Map<String, ServiceItem> servicePriceMap = createServicePriceMap(servicePriceList);
                for (Map.Entry<String, Integer> entry : serviceTemplate.entrySet()) {
                    String serviceName = entry.getKey();
                    int quantity = entry.getValue();
                    
                    ServiceItem priceItem = findServiceByName(servicePriceMap, serviceName);
                    if (priceItem != null) {
                        double unitPrice = priceItem.getUnitPrice();
                        double subtotal = quantity * unitPrice;
                        serviceTotal += subtotal;
                        
                        SummaryItem summaryItem = new SummaryItem(
                            serviceName,
                            priceItem.getUnit(),
                            quantity,
                            unitPrice,
                            false // isMaterial
                        );
                        items.add(summaryItem);
                        Log.d(TAG, "Added service: " + serviceName + " x " + quantity + " = " + subtotal);
                    } else {
                        Log.w(TAG, "Service not found in price list: " + serviceName);
                    }
                }
                
                double totalAmount = materialTotal + serviceTotal;
                
                // Create final copies for lambda
                final List<SummaryItem> finalItems = new ArrayList<>(items);
                final double finalMaterialTotal = materialTotal;
                final double finalServiceTotal = serviceTotal;
                final double finalTotalAmount = totalAmount;
                
                // Update LiveData on main thread
                Handler mainHandler = new Handler(Looper.getMainLooper());
                mainHandler.post(() -> {
                    selectedItems.setValue(finalItems);
                    totalMaterial.setValue(finalMaterialTotal);
                    totalService.setValue(finalServiceTotal);
                    total.setValue(finalTotalAmount);
                    isLoading.setValue(false);
                    Log.d(TAG, "Template loaded. Items: " + finalItems.size() + ", Total: " + finalTotalAmount);
                });
                
            } catch (Exception e) {
                Log.e(TAG, "Error loading template: " + e.getMessage(), e);
                errorMessage.postValue("Error loading template: " + e.getMessage());
                isLoading.postValue(false);
            }
        });
    }
    
    /**
     * Compute custom template based on area
     */
    public void computeCustomTemplate(double area) {
        executorService.execute(() -> {
            try {
                isLoading.postValue(true);
                Log.d(TAG, "Computing custom template for area: " + area);
                
                // Get region from SessionManager
                String region = sessionManager.getLocation();
                
                // Load prices first with language support
                String lang = LocaleHelper.getLanguage(getApplication());
                List<MaterialItem> materialPriceList = JSONLoader.loadMaterials(getApplication(), region, lang);
                List<ServiceItem> servicePriceList = JSONLoader.loadServices(getApplication(), region, lang);
                
                // Generate custom template
                Map<String, Integer> materialTemplate = TemplateRepository.generateCustomMaterials(area);
                Map<String, Integer> serviceTemplate = TemplateRepository.generateCustomServices(area);
                
                // Combine template with prices
                List<SummaryItem> items = new ArrayList<>();
                double materialTotal = 0;
                double serviceTotal = 0;
                
                // Process materials
                Map<String, MaterialItem> materialPriceMap = createMaterialPriceMap(materialPriceList);
                for (Map.Entry<String, Integer> entry : materialTemplate.entrySet()) {
                    String materialName = entry.getKey();
                    int quantity = entry.getValue();
                    
                    MaterialItem priceItem = findMaterialByName(materialPriceMap, materialName);
                    if (priceItem != null) {
                        double unitPrice = priceItem.getUnitPrice();
                        double subtotal = quantity * unitPrice;
                        materialTotal += subtotal;
                        
                        SummaryItem summaryItem = new SummaryItem(
                            materialName,
                            priceItem.getUnit(),
                            quantity,
                            unitPrice,
                            true
                        );
                        items.add(summaryItem);
                    }
                }
                
                // Process services
                Map<String, ServiceItem> servicePriceMap = createServicePriceMap(servicePriceList);
                for (Map.Entry<String, Integer> entry : serviceTemplate.entrySet()) {
                    String serviceName = entry.getKey();
                    int quantity = entry.getValue();
                    
                    ServiceItem priceItem = findServiceByName(servicePriceMap, serviceName);
                    if (priceItem != null) {
                        double unitPrice = priceItem.getUnitPrice();
                        double subtotal = quantity * unitPrice;
                        serviceTotal += subtotal;
                        
                        SummaryItem summaryItem = new SummaryItem(
                            serviceName,
                            priceItem.getUnit(),
                            quantity,
                            unitPrice,
                            false
                        );
                        items.add(summaryItem);
                    }
                }
                
                double totalAmount = materialTotal + serviceTotal;
                
                // Create final copies for lambda
                final List<SummaryItem> finalItems = new ArrayList<>(items);
                final double finalMaterialTotal = materialTotal;
                final double finalServiceTotal = serviceTotal;
                final double finalTotalAmount = totalAmount;
                
                // Update LiveData on main thread
                Handler mainHandler = new Handler(Looper.getMainLooper());
                mainHandler.post(() -> {
                    selectedItems.setValue(finalItems);
                    totalMaterial.setValue(finalMaterialTotal);
                    totalService.setValue(finalServiceTotal);
                    total.setValue(finalTotalAmount);
                    isLoading.setValue(false);
                    Log.d(TAG, "Custom template computed. Items: " + finalItems.size() + ", Total: " + finalTotalAmount);
                });
                
            } catch (Exception e) {
                Log.e(TAG, "Error computing custom template: " + e.getMessage(), e);
                errorMessage.postValue("Error computing custom template: " + e.getMessage());
                isLoading.setValue(false);
            }
        });
    }
    
    /**
     * Create a map of material names to MaterialItem for quick lookup
     */
    private Map<String, MaterialItem> createMaterialPriceMap(List<MaterialItem> materials) {
        Map<String, MaterialItem> map = new HashMap<>();
        if (materials != null) {
            for (MaterialItem item : materials) {
                map.put(item.getName().toLowerCase(), item);
                // Also add partial matches for common variations
                String name = item.getName();
                if (name.contains("Semen") && name.contains("Portland")) {
                    map.put("semen portland", item);
                } else if (name.contains("Pasir") && name.contains("Beton")) {
                    map.put("pasir beton", item);
                } else if (name.contains("Batu Bata") || name.contains("Bata Merah")) {
                    map.put("batu bata merah", item);
                } else if (name.contains("Keramik") && name.contains("Lantai")) {
                    map.put("keramik lantai", item);
                } else if (name.contains("Cat") && (name.contains("Tembok") || name.contains("Dinding"))) {
                    map.put("cat tembok", item);
                    map.put("cat dinding", item);
                } else if (name.contains("Besi") && name.contains("Beton")) {
                    map.put("besi beton", item);
                } else if (name.contains("Kayu") && name.contains("Balok")) {
                    map.put("kayu balok", item);
                } else if (name.contains("Atap") || name.contains("Genteng")) {
                    map.put("atap genteng", item);
                } else if (name.contains("Paku")) {
                    map.put("paku", item);
                } else if (name.contains("Semen") && name.contains("Mortar")) {
                    map.put("semen mortar", item);
                } else if (name.contains("Pipa") && name.contains("PVC")) {
                    map.put("pipa pvc", item);
                } else if (name.contains("Kabel") && name.contains("Listrik")) {
                    map.put("kabel listrik", item);
                } else if (name.contains("Kusen")) {
                    if (name.contains("Pintu")) {
                        map.put("kusen pintu", item);
                    } else if (name.contains("Jendela")) {
                        map.put("kusen jendela", item);
                    }
                } else if (name.contains("Closet") || name.contains("WC")) {
                    map.put("closet", item);
                } else if (name.contains("Wastafel")) {
                    map.put("wastafel", item);
                } else if (name.contains("Bathup") || name.contains("Bathtub")) {
                    map.put("bathup", item);
                } else if (name.contains("Rolling Door")) {
                    map.put("rolling door", item);
                } else if (name.contains("Tangga")) {
                    map.put("tangga", item);
                } else if (name.contains("Partisi") || name.contains("Gypsum")) {
                    map.put("partisi gypsum", item);
                } else if (name.contains("AC") || name.contains("Split")) {
                    map.put("ac split", item);
                } else if (name.contains("Lift")) {
                    map.put("lift", item);
                } else if (name.contains("Kamar Mandi")) {
                    map.put("kamar mandi", item);
                }
            }
        }
        return map;
    }
    
    /**
     * Create a map of service names to ServiceItem for quick lookup
     */
    private Map<String, ServiceItem> createServicePriceMap(List<ServiceItem> services) {
        Map<String, ServiceItem> map = new HashMap<>();
        if (services != null) {
            for (ServiceItem item : services) {
                map.put(item.getName().toLowerCase(), item);
                // Also add partial matches
                String name = item.getName();
                if (name.contains("Tukang") && name.contains("Bangunan")) {
                    map.put("tukang bangunan", item);
                } else if (name.contains("Kenek")) {
                    map.put("kenek", item);
                } else if (name.contains("Mandor")) {
                    map.put("mandor", item);
                } else if (name.contains("Tukang") && name.contains("Besi")) {
                    map.put("tukang besi", item);
                } else if (name.contains("Tukang") && name.contains("Kayu")) {
                    map.put("tukang kayu", item);
                } else if (name.contains("Tukang") && name.contains("Listrik")) {
                    map.put("tukang listrik", item);
                } else if (name.contains("Tukang") && name.contains("Pipa")) {
                    map.put("tukang pipa", item);
                } else if (name.contains("Tukang") && (name.contains("Pintu") || name.contains("Jendela"))) {
                    map.put("tukang pintu jendela", item);
                } else if (name.contains("Tukang") && (name.contains("Sanitair") || name.contains("Sanitasi"))) {
                    map.put("tukang sanitair", item);
                } else if (name.contains("Tukang") && name.contains("Rolling Door")) {
                    map.put("tukang rolling door", item);
                } else if (name.contains("Tukang") && name.contains("Tangga")) {
                    map.put("tukang tangga", item);
                } else if (name.contains("Tukang") && name.contains("Gypsum")) {
                    map.put("tukang gypsum", item);
                } else if (name.contains("Teknisi") && name.contains("AC")) {
                    map.put("teknisi ac", item);
                } else if (name.contains("Teknisi") && name.contains("Lift")) {
                    map.put("teknisi lift", item);
                }
            }
        }
        return map;
    }
    
    /**
     * Find material by name (fuzzy matching)
     */
    private MaterialItem findMaterialByName(Map<String, MaterialItem> priceMap, String materialName) {
        String lowerName = materialName.toLowerCase();
        
        // Exact match
        if (priceMap.containsKey(lowerName)) {
            return priceMap.get(lowerName);
        }
        
        // Try partial match
        for (Map.Entry<String, MaterialItem> entry : priceMap.entrySet()) {
            String key = entry.getKey();
            if (key.contains(lowerName) || lowerName.contains(key)) {
                return entry.getValue();
            }
        }
        
        // Try word-by-word matching
        String[] words = lowerName.split("\\s+");
        for (String word : words) {
            if (word.length() > 3) {
                for (Map.Entry<String, MaterialItem> entry : priceMap.entrySet()) {
                    if (entry.getKey().contains(word)) {
                        return entry.getValue();
                    }
                }
            }
        }
        
        return null;
    }
    
    /**
     * Find service by name (fuzzy matching)
     */
    private ServiceItem findServiceByName(Map<String, ServiceItem> priceMap, String serviceName) {
        String lowerName = serviceName.toLowerCase();
        
        // Exact match
        if (priceMap.containsKey(lowerName)) {
            return priceMap.get(lowerName);
        }
        
        // Try partial match
        for (Map.Entry<String, ServiceItem> entry : priceMap.entrySet()) {
            String key = entry.getKey();
            if (key.contains(lowerName) || lowerName.contains(key)) {
                return entry.getValue();
            }
        }
        
        // Try word-by-word matching
        String[] words = lowerName.split("\\s+");
        for (String word : words) {
            if (word.length() > 3) {
                for (Map.Entry<String, ServiceItem> entry : priceMap.entrySet()) {
                    if (entry.getKey().contains(word)) {
                        return entry.getValue();
                    }
                }
            }
        }
        
        return null;
    }
    
    /**
     * Get selected items as list
     */
    public List<SummaryItem> getSelectedItems() {
        List<SummaryItem> items = selectedItems.getValue();
        return items != null ? items : new ArrayList<>();
    }
    
    @Override
    protected void onCleared() {
        super.onCleared();
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}
