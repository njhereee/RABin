package com.rabin.rabinapp.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.lifecycle.LiveData;
import com.rabin.rabinapp.database.entity.HouseType;
import com.rabin.rabinapp.database.entity.HouseTypeMaterial;
import com.rabin.rabinapp.database.entity.HouseTypeLabor;
import java.util.List;

@Dao
public interface HouseTypeDao {
    @Insert
    long insertHouseType(HouseType houseType);

    @Insert
    void insertMaterials(List<HouseTypeMaterial> materials);

    @Insert
    void insertLabors(List<HouseTypeLabor> labors);

    @Query("SELECT * FROM house_types WHERE location = :location ORDER BY type ASC")
    LiveData<List<HouseType>> getAllHouseTypesByLocation(String location);

    @Query("SELECT * FROM house_types WHERE location = :location ORDER BY type ASC")
    List<HouseType> getAllHouseTypesByLocationSync(String location);

    @Query("SELECT * FROM house_types WHERE id = :id LIMIT 1")
    HouseType getHouseTypeById(long id);

    @Query("SELECT * FROM house_types WHERE type = :type AND location = :location LIMIT 1")
    HouseType getHouseTypeByTypeAndLocation(String type, String location);

    @Query("SELECT * FROM house_type_materials WHERE houseTypeId = :houseTypeId")
    List<HouseTypeMaterial> getMaterialsByHouseTypeId(long houseTypeId);

    @Query("SELECT * FROM house_type_labors WHERE houseTypeId = :houseTypeId")
    List<HouseTypeLabor> getLaborsByHouseTypeId(long houseTypeId);

    @Query("DELETE FROM house_types WHERE id = :id")
    void deleteHouseType(long id);

    @Query("DELETE FROM house_types WHERE location = :location")
    void deleteAllByLocation(String location);

    @Query("SELECT COUNT(*) FROM house_types WHERE location = :location")
    int getHouseTypeCountByLocation(String location);

    @Query("SELECT * FROM house_types WHERE location = :location AND category = :category ORDER BY type ASC")
    LiveData<List<HouseType>> getHouseTypesByLocationAndCategory(String location, String category);

    @Query("SELECT * FROM house_types WHERE location = :location AND (type LIKE '%' || :query || '%' OR deskripsi LIKE '%' || :query || '%') ORDER BY type ASC")
    LiveData<List<HouseType>> searchHouseTypes(String location, String query);

    @Query("SELECT DISTINCT category FROM house_types WHERE location = :location ORDER BY category ASC")
    List<String> getCategoriesByLocation(String location);
}

