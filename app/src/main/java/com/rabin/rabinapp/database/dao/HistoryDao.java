package com.rabin.rabinapp.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.lifecycle.LiveData;
import com.rabin.rabinapp.database.entity.History;
import java.util.List;

@Dao
public interface HistoryDao {
    @Insert
    long insert(History history);

    @Query("SELECT * FROM history ORDER BY date DESC")
    LiveData<List<History>> getAllHistory();

    @Query("SELECT * FROM history WHERE id = :id LIMIT 1")
    History getHistoryById(int id);

    @Query("DELETE FROM history WHERE id = :id")
    void delete(int id);
}

