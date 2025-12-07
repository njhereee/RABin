package com.rabin.rabinapp.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.rabin.rabinapp.model.SummaryItem;
import com.rabin.rabinapp.repository.HistoryRepository;
import com.rabin.rabinapp.database.entity.History;
import com.rabin.rabinapp.utils.PDFGenerator;
import com.rabin.rabinapp.utils.ExcelGenerator;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;

public class SummaryViewModel extends AndroidViewModel {
    private HistoryRepository historyRepository;
    public MutableLiveData<Boolean> pdfGenerated = new MutableLiveData<>();
    public MutableLiveData<Boolean> excelGenerated = new MutableLiveData<>();
    public MutableLiveData<String> pdfPath = new MutableLiveData<>();
    public MutableLiveData<String> excelPath = new MutableLiveData<>();
    public MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public SummaryViewModel(Application application) {
        super(application);
        historyRepository = new HistoryRepository(application);
    }

    public void generatePDF(String projectName, List<SummaryItem> items, double total) {
        String path = PDFGenerator.generatePDF(getApplication(), projectName, items, total);
        if (path != null) {
            pdfPath.setValue(path);
            pdfGenerated.setValue(true);
        } else {
            errorMessage.setValue("Failed to generate PDF");
            pdfGenerated.setValue(false);
        }
    }

    public void generateExcel(String projectName, List<SummaryItem> items, double total) {
        String path = ExcelGenerator.generateExcel(getApplication(), projectName, items, total);
        if (path != null) {
            excelPath.setValue(path);
            excelGenerated.setValue(true);
        } else {
            errorMessage.setValue("Failed to generate Excel");
            excelGenerated.setValue(false);
        }
    }

    public void saveToHistory(String projectName, List<SummaryItem> items, double total, String pdfPath, String excelPath) {
        // Convert items to JSON string
        Gson gson = new Gson();
        String itemsJson = gson.toJson(items);
        
        History history = new History(
                projectName,
                System.currentTimeMillis(),
                total,
                pdfPath,
                excelPath,
                itemsJson
        );
        historyRepository.insertHistory(history);
    }
}

