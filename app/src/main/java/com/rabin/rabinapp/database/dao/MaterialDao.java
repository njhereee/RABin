package com.rabin.rabinapp.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import com.rabin.rabinapp.database.entity.MaterialEntity;
import java.util.List;

@Dao
public interface MaterialDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(MaterialEntity material);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<MaterialEntity> materials);

    @Query("SELECT * FROM materials WHERE location = :location ORDER BY category, name")
    LiveData<List<MaterialEntity>> getAllMaterialsByLocation(String location);

    @Query("SELECT * FROM materials WHERE location = :location ORDER BY category, name")
    List<MaterialEntity> getAllMaterialsByLocationSync(String location);

    @Query("SELECT COUNT(*) FROM materials WHERE location = :location")
    int getMaterialCountByLocation(String location);

    @Query("DELETE FROM materials WHERE location = :location")
    void deleteAllByLocation(String location);

    @Query("SELECT DISTINCT category FROM materials WHERE location = :location ORDER BY category")
    List<String> getCategoriesByLocation(String location);
}

