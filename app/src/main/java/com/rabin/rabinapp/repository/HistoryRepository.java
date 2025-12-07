package com.rabin.rabinapp.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import com.rabin.rabinapp.database.AppDatabase;
import com.rabin.rabinapp.database.dao.HistoryDao;
import com.rabin.rabinapp.database.entity.History;
import java.util.List;

public class HistoryRepository {
    private HistoryDao historyDao;

    public HistoryRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        this.historyDao = database.historyDao();
    }

    public long insertHistory(History history) {
        return historyDao.insert(history);
    }

    public LiveData<List<History>> getAllHistory() {
        return historyDao.getAllHistory();
    }

    public History getHistoryById(int id) {
        return historyDao.getHistoryById(id);
    }

    public void deleteHistory(int id) {
        historyDao.delete(id);
    }
}

