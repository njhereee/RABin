package com.rabin.rabinapp.viewmodel;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.rabin.rabinapp.database.entity.HouseType;
import com.rabin.rabinapp.database.entity.HouseTypeMaterial;
import com.rabin.rabinapp.database.entity.HouseTypeLabor;
import com.rabin.rabinapp.repository.HouseTypeRepository;
import com.rabin.rabinapp.utils.SessionManager;
import java.util.List;

public class HouseTypeViewModel extends AndroidViewModel {
    private static final String TAG = "HouseTypeViewModel";
    private HouseTypeRepository repository;
    private SessionManager sessionManager;
    
    public MutableLiveData<Boolean> isLoading = new MutableLiveData<>();
    public MutableLiveData<String> importMessage = new MutableLiveData<>();
    public MutableLiveData<Integer> importedCount = new MutableLiveData<>();

    public HouseTypeViewModel(Application application) {
        super(application);
        repository = new HouseTypeRepository(application);
        sessionManager = new SessionManager(application);
    }

    public void importHouseTypes(String location) {
        isLoading.setValue(true);
        importMessage.setValue("Importing house types...");
        
        repository.importHouseTypesFromJSON(getApplication(), location, new HouseTypeRepository.ImportCallback() {
            @Override
            public void onImportComplete(int count, String message) {
                isLoading.postValue(false);
                importMessage.postValue(message);
                importedCount.postValue(count);
                Log.d(TAG, "Import complete: " + message);
            }
        });
    }

    public LiveData<List<HouseType>> getAllHouseTypes(String location) {
        return repository.getAllHouseTypesByLocation(location);
    }

    public List<HouseType> getAllHouseTypesSync(String location) {
        return repository.getAllHouseTypesByLocationSync(location);
    }

    public HouseType getHouseTypeById(long id) {
        return repository.getHouseTypeById(id);
    }

    public HouseType getHouseTypeByTypeAndLocation(String type, String location) {
        return repository.getHouseTypeByTypeAndLocation(type, location);
    }

    public List<HouseTypeMaterial> getMaterialsByHouseTypeId(long houseTypeId) {
        return repository.getMaterialsByHouseTypeId(houseTypeId);
    }

    public List<HouseTypeLabor> getLaborsByHouseTypeId(long houseTypeId) {
        return repository.getLaborsByHouseTypeId(houseTypeId);
    }

    public void deleteHouseType(long id) {
        repository.deleteHouseType(id);
    }

    public int getHouseTypeCount(String location) {
        return repository.getHouseTypeCountByLocation(location);
    }

    public LiveData<List<HouseType>> getHouseTypesByCategory(String location, String category) {
        return repository.getHouseTypesByLocationAndCategory(location, category);
    }

    public LiveData<List<HouseType>> searchHouseTypes(String location, String query) {
        return repository.searchHouseTypes(location, query);
    }

    public List<String> getCategories(String location) {
        return repository.getCategoriesByLocation(location);
    }
}

