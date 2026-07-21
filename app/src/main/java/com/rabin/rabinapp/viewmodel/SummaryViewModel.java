package com.rabin.rabinapp.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.rabin.rabinapp.model.SummaryItem;
import com.rabin.rabinapp.repository.HistoryRepository;
import com.rabin.rabinapp.database.entity.History;
import com.rabin.rabinapp.utils.ManualInputPDFGenerator;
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
        String path = ManualInputPDFGenerator.generatePDF(getApplication(), projectName, items, total);
        if (path != null) {
            pdfPath.setValue(path);
            pdfGenerated.setValue(true);
        } else {
            errorMessage.setValue("Failed to generate PDF");
            pdfGenerated.setValue(false);
        }
    }

    public void generateExcel(String projectName, List<SummaryItem> items, double total) {
        // Run in background thread to avoid blocking UI
        new Thread(() -> {
            try {
                android.util.Log.d("SummaryViewModel", "=== EXCEL GENERATION START ===");
                android.util.Log.d("SummaryViewModel", "Project: " + projectName);
                android.util.Log.d("SummaryViewModel", "Items: " + (items != null ? items.size() : 0));
                android.util.Log.d("SummaryViewModel", "Total: " + total);
                
                if (items == null || items.isEmpty()) {
                    android.util.Log.e("SummaryViewModel", "ERROR: Items list is null or empty");
                    errorMessage.postValue("Tidak ada data untuk diekspor");
                    excelGenerated.postValue(false);
                    return;
                }
                
                android.util.Log.d("SummaryViewModel", "Calling ExcelGenerator.generateExcel()...");
                String path = ExcelGenerator.generateExcel(getApplication(), projectName, items, total);
                android.util.Log.d("SummaryViewModel", "ExcelGenerator returned: " + (path != null ? path : "null"));
                
                if (path != null && !path.isEmpty()) {
                    android.util.Log.d("SummaryViewModel", "Excel generated successfully: " + path);
                    
                    // Verify file exists
                    java.io.File file = new java.io.File(path);
                    if (file.exists()) {
                        long fileSize = file.length();
                        android.util.Log.d("SummaryViewModel", "File verified - exists: true, size: " + fileSize + " bytes");
                        
                        if (fileSize > 0) {
                            android.util.Log.d("SummaryViewModel", "✓ SUCCESS - File is valid");
                            excelPath.postValue(path);
                            excelGenerated.postValue(true);
                        } else {
                            android.util.Log.e("SummaryViewModel", "✗ File exists but size is 0");
                            errorMessage.postValue("File Excel kosong (0 bytes)");
                            excelGenerated.postValue(false);
                        }
                    } else {
                        android.util.Log.e("SummaryViewModel", "✗ File does not exist: " + path);
                        errorMessage.postValue("File Excel tidak ditemukan di: " + path);
                        excelGenerated.postValue(false);
                    }
                } else {
                    android.util.Log.e("SummaryViewModel", "✗ Excel generation returned null or empty");
                    errorMessage.postValue("Gagal membuat file Excel. Periksa Logcat untuk detail (filter: ExcelGenerator)");
                    excelGenerated.postValue(false);
                }
            } catch (NoClassDefFoundError e) {
                android.util.Log.e("SummaryViewModel", "✗ NoClassDefFoundError - Library tidak ditemukan!");
                android.util.Log.e("SummaryViewModel", "Error: " + e.getMessage(), e);
                errorMessage.postValue("Error: Library Apache POI tidak ditemukan. Pastikan dependency sudah terinstall.");
                excelGenerated.postValue(false);
            } catch (Exception e) {
                android.util.Log.e("SummaryViewModel", "✗ EXCEPTION in generateExcel");
                android.util.Log.e("SummaryViewModel", "Error class: " + e.getClass().getName());
                android.util.Log.e("SummaryViewModel", "Error message: " + e.getMessage(), e);
                String errorMsg = "Error: " + (e.getMessage() != null ? e.getMessage() : "Unknown error");
                if (errorMsg.length() > 80) {
                    errorMsg = errorMsg.substring(0, 80) + "...";
                }
                errorMessage.postValue(errorMsg);
                excelGenerated.postValue(false);
            }
        }).start();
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

