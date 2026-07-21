package com.rabin.rabinapp.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.rabin.rabinapp.database.dao.HistoryDao;
import com.rabin.rabinapp.database.dao.HouseTypeDao;
import com.rabin.rabinapp.database.dao.MaterialDao;
import com.rabin.rabinapp.database.dao.ServiceDao;
import com.rabin.rabinapp.database.dao.UserDao;
import com.rabin.rabinapp.database.entity.History;
import com.rabin.rabinapp.database.entity.HouseType;
import com.rabin.rabinapp.database.entity.HouseTypeMaterial;
import com.rabin.rabinapp.database.entity.HouseTypeLabor;
import com.rabin.rabinapp.database.entity.MaterialEntity;
import com.rabin.rabinapp.database.entity.ServiceEntity;
import com.rabin.rabinapp.database.entity.User;

@Database(entities = {User.class, History.class, MaterialEntity.class, ServiceEntity.class, 
        HouseType.class, HouseTypeMaterial.class, HouseTypeLabor.class}, version = 5, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract UserDao userDao();
    public abstract HistoryDao historyDao();
    public abstract MaterialDao materialDao();
    public abstract ServiceDao serviceDao();
    public abstract HouseTypeDao houseTypeDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "rabin_database")
                    .fallbackToDestructiveMigration() // For simplicity, will recreate tables on version change
                    .allowMainThreadQueries() // For simplicity, can be changed to use background threads
                    .build();
        }
        return instance;
    }
}

