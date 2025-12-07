package com.rabin.rabinapp.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.rabin.rabinapp.database.entity.ServiceEntity;
import java.util.List;

@Dao
public interface ServiceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ServiceEntity service);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ServiceEntity> services);

    @Query("SELECT * FROM services WHERE location = :location ORDER BY category, name")
    LiveData<List<ServiceEntity>> getAllServicesByLocation(String location);

    @Query("SELECT * FROM services WHERE location = :location ORDER BY category, name")
    List<ServiceEntity> getAllServicesByLocationSync(String location);

    @Query("SELECT COUNT(*) FROM services WHERE location = :location")
    int getServiceCountByLocation(String location);

    @Query("DELETE FROM services WHERE location = :location")
    void deleteAllByLocation(String location);

    @Query("SELECT DISTINCT category FROM services WHERE location = :location ORDER BY category")
    List<String> getCategoriesByLocation(String location);
}

