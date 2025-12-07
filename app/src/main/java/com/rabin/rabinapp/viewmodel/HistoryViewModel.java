package com.rabin.rabinapp.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.rabin.rabinapp.database.entity.History;
import com.rabin.rabinapp.repository.HistoryRepository;
import java.util.List;

public class HistoryViewModel extends AndroidViewModel {
    private HistoryRepository historyRepository;
    private LiveData<List<History>> historyList;

    public HistoryViewModel(Application application) {
        super(application);
        historyRepository = new HistoryRepository(application);
        historyList = historyRepository.getAllHistory();
    }

    public LiveData<List<History>> getHistoryList() {
        return historyList;
    }

    public History getHistoryById(int id) {
        return historyRepository.getHistoryById(id);
    }

    public void deleteHistory(int id) {
        historyRepository.deleteHistory(id);
    }
}

