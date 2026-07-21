package com.rabin.rabinapp.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.adapter.SummaryItemAdapter;
import com.rabin.rabinapp.model.MaterialItem;
import com.rabin.rabinapp.model.ServiceItem;
import com.rabin.rabinapp.model.SummaryItem;
import com.rabin.rabinapp.utils.CurrencyFormatter;
import com.rabin.rabinapp.viewmodel.ManualInputViewModel;
import com.rabin.rabinapp.viewmodel.SummaryViewModel;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import android.content.pm.ResolveInfo;

public class SummaryFragment extends Fragment {
    private RecyclerView rvSummary;
    private TextInputEditText etProjectName;
    private TextInputEditText etSearch;
    private TextView tvTotal;
    private MaterialButton btnGeneratePDF, btnGenerateExcel, btnSaveHistory;
    private SummaryViewModel summaryViewModel;
    private ManualInputViewModel manualInputViewModel;
    private List<SummaryItem> selectedItems;
    private SummaryItemAdapter adapter;
    private String pdfPath, excelPath;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_summary, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvSummary = view.findViewById(R.id.rvSummary);
        etProjectName = view.findViewById(R.id.etProjectName);
        etSearch = view.findViewById(R.id.etSearch);
        tvTotal = view.findViewById(R.id.tvTotal);
        btnGeneratePDF = view.findViewById(R.id.btnGeneratePDF);
        btnGenerateExcel = view.findViewById(R.id.btnGenerateExcel);
        btnSaveHistory = view.findViewById(R.id.btnSaveHistory);

        summaryViewModel = new ViewModelProvider(this).get(SummaryViewModel.class);
        manualInputViewModel = new ViewModelProvider(requireActivity()).get(ManualInputViewModel.class);

        // Get selected items from ViewModel (items with quantity > 0)
        selectedItems = getSelectedItemsFromViewModel();

        setupRecyclerView();
        setupSearch();
        calculateTotal();
        observeViewModel();
        setupListeners();
        
        // Observe ViewModel to refresh when quantities change
        manualInputViewModel.materials.observe(getViewLifecycleOwner(), materials -> {
            refreshSelectedItems();
        });
        
        manualInputViewModel.services.observe(getViewLifecycleOwner(), services -> {
            refreshSelectedItems();
        });
    }

    private void refreshSelectedItems() {
        selectedItems = getSelectedItemsFromViewModel();
        if (adapter != null) {
            adapter.updateItems(selectedItems);
        }
        calculateTotal();
    }

    private List<SummaryItem> getSelectedItemsFromViewModel() {
        List<SummaryItem> items = new ArrayList<>();
        
        // Get materials with quantity > 0
        List<MaterialItem> materials = manualInputViewModel.materials.getValue();
        if (materials != null) {
            for (MaterialItem material : materials) {
                if (material.getQuantity() > 0) {
                    items.add(new SummaryItem(
                            material.getName(),
                            material.getUnit(),
                            material.getQuantity(),
                            material.getUnitPrice(),
                            true
                    ));
                }
            }
        }
        
        // Get services with quantity > 0
        List<ServiceItem> services = manualInputViewModel.services.getValue();
        if (services != null) {
            for (ServiceItem service : services) {
                if (service.getQuantity() > 0) {
                    items.add(new SummaryItem(
                            service.getName(),
                            service.getUnit(),
                            service.getQuantity(),
                            service.getUnitPrice(),
                            false
                    ));
                }
            }
        }
        
        return items;
    }

    private void setupRecyclerView() {
        rvSummary.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new SummaryItemAdapter(selectedItems);
        rvSummary.setAdapter(adapter);
    }

    private void setupSearch() {
        if (etSearch != null && adapter != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String query = s.toString();
                    if (adapter != null) {
                        adapter.filter(query);
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void calculateTotal() {
        double total = 0;
        for (SummaryItem item : selectedItems) {
            total += item.getSubtotal();
        }
        tvTotal.setText(CurrencyFormatter.format(total));
    }

    private void observeViewModel() {
        summaryViewModel.pdfPath.observe(getViewLifecycleOwner(), path -> {
            if (path != null) {
                pdfPath = path;
                viewPdf(path);
            }
        });

        summaryViewModel.excelPath.observe(getViewLifecycleOwner(), path -> {
            android.util.Log.d("SummaryFragment", "excelPath observer triggered: " + (path != null ? path : "null"));
            if (path != null && !path.isEmpty()) {
                excelPath = path;
                android.util.Log.d("SummaryFragment", "Excel path received: " + path);
                // Re-enable button
                btnGenerateExcel.setEnabled(true);
                btnGenerateExcel.setText(getString(R.string.generate_excel));
                viewExcel(path);
            }
        });

        summaryViewModel.excelGenerated.observe(getViewLifecycleOwner(), generated -> {
            android.util.Log.d("SummaryFragment", "excelGenerated observer triggered: " + generated);
            if (generated != null) {
                if (!generated) {
                    android.util.Log.e("SummaryFragment", "Excel generation FAILED");
                    // Excel generation failed - re-enable button
                    btnGenerateExcel.setEnabled(true);
                    btnGenerateExcel.setText(getString(R.string.generate_excel));
                    Toast.makeText(requireContext(), 
                        getString(R.string.failed_generate_excel), 
                        Toast.LENGTH_LONG).show();
                } else {
                    android.util.Log.d("SummaryFragment", "Excel generation SUCCESS");
                }
            }
        });

        summaryViewModel.errorMessage.observe(getViewLifecycleOwner(), error -> {
            android.util.Log.e("SummaryFragment", "errorMessage observer triggered: " + (error != null ? error : "null"));
            if (error != null && !error.isEmpty()) {
                android.util.Log.e("SummaryFragment", "ERROR: " + error);
                // Re-enable button on error
                btnGenerateExcel.setEnabled(true);
                btnGenerateExcel.setText(getString(R.string.generate_excel));
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupListeners() {
        btnGeneratePDF.setOnClickListener(v -> {
            String projectName = etProjectName.getText().toString().trim();
            if (projectName.isEmpty()) {
                projectName = "Project " + System.currentTimeMillis();
            }
            double total = 0;
            for (SummaryItem item : selectedItems) {
                total += item.getSubtotal();
            }
            summaryViewModel.generatePDF(projectName, selectedItems, total);
        });

        btnGenerateExcel.setOnClickListener(v -> {
            android.util.Log.d("SummaryFragment", "=== GENERATE EXCEL BUTTON CLICKED ===");
            
            if (selectedItems == null || selectedItems.isEmpty()) {
                android.util.Log.e("SummaryFragment", "ERROR: No items selected");
                Toast.makeText(requireContext(), getString(R.string.no_data_to_export), Toast.LENGTH_SHORT).show();
                return;
            }
            
            android.util.Log.d("SummaryFragment", "Selected items count: " + selectedItems.size());
            
            String projectName = etProjectName.getText().toString().trim();
            if (projectName.isEmpty()) {
                projectName = "Project " + System.currentTimeMillis();
            }
            android.util.Log.d("SummaryFragment", "Project name: " + projectName);
            
            double total = 0;
            for (SummaryItem item : selectedItems) {
                total += item.getSubtotal();
            }
            android.util.Log.d("SummaryFragment", "Total: " + total);
            
            // Disable button while generating
            btnGenerateExcel.setEnabled(false);
            btnGenerateExcel.setText(getString(R.string.generating_excel));
            android.util.Log.d("SummaryFragment", "Button disabled, calling generateExcel...");
            
            summaryViewModel.generateExcel(projectName, selectedItems, total);
            android.util.Log.d("SummaryFragment", "generateExcel() called");
            
            // Re-enable button after a delay (will be re-enabled when excel is generated)
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                android.util.Log.d("SummaryFragment", "Re-enabling button after delay");
                btnGenerateExcel.setEnabled(true);
                btnGenerateExcel.setText(getString(R.string.generate_excel));
            }, 3000);
        });

        if (btnSaveHistory != null) {
            btnSaveHistory.setOnClickListener(v -> {
                saveToHistory();
            });
        }
    }

    private void viewPdf(String path) {
        File file = new File(path);
        if (!file.exists()) {
            Toast.makeText(requireContext(), getString(R.string.pdf_not_found), Toast.LENGTH_SHORT).show();
            return;
        }
        
        Intent intent = new Intent(Intent.ACTION_VIEW);
        Uri uri;
        try {
            uri = FileProvider.getUriForFile(requireContext(), 
                    requireContext().getPackageName() + ".fileprovider", file);
            intent.setDataAndType(uri, "application/pdf");
            intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
            Toast.makeText(requireContext(), "PDF generated successfully", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            // Fallback untuk Android versi lama
            try {
                uri = Uri.fromFile(file);
                intent.setDataAndType(uri, "application/pdf");
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                startActivity(intent);
                Toast.makeText(requireContext(), getString(R.string.pdf_generated), Toast.LENGTH_SHORT).show();
            } catch (Exception ex) {
                Toast.makeText(requireContext(), getString(R.string.no_pdf_viewer), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void viewExcel(String path) {
        android.util.Log.d("SummaryFragment", "viewExcel called with path: " + path);
        
        File file = new File(path);
        if (!file.exists()) {
            android.util.Log.e("SummaryFragment", "File does not exist: " + path);
            Toast.makeText(requireContext(), getString(R.string.excel_not_found), Toast.LENGTH_SHORT).show();
            return;
        }
        
        android.util.Log.d("SummaryFragment", "File exists, size: " + file.length() + " bytes");
        
        Intent intent = new Intent(Intent.ACTION_VIEW);
        Uri uri;
        try {
            // Use FileProvider for Android 7.0+
            uri = FileProvider.getUriForFile(requireContext(), 
                    requireContext().getPackageName() + ".fileprovider", file);
            android.util.Log.d("SummaryFragment", "FileProvider URI: " + uri.toString());
            
            intent.setDataAndType(uri, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            
            // Grant permission to all apps that can handle this intent
            List<ResolveInfo> resolveInfoList = requireContext().getPackageManager()
                    .queryIntentActivities(intent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY);
            for (ResolveInfo resolveInfo : resolveInfoList) {
                requireContext().grantUriPermission(
                        resolveInfo.activityInfo.packageName,
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }
            
            startActivity(intent);
            Toast.makeText(requireContext(), getString(R.string.excel_generated), Toast.LENGTH_SHORT).show();
            android.util.Log.d("SummaryFragment", "Excel opened successfully");
        } catch (Exception e) {
            android.util.Log.e("SummaryFragment", "Error opening Excel with FileProvider: " + e.getMessage());
            // Fallback untuk Android versi lama
            try {
                uri = Uri.fromFile(file);
                intent.setDataAndType(uri, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                startActivity(intent);
                Toast.makeText(requireContext(), getString(R.string.excel_generated), Toast.LENGTH_SHORT).show();
                android.util.Log.d("SummaryFragment", "Excel opened with fallback method");
            } catch (Exception ex) {
                android.util.Log.e("SummaryFragment", "Error opening Excel: " + ex.getMessage());
                Toast.makeText(requireContext(), getString(R.string.no_excel_viewer), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveToHistory() {
        String projectName = etProjectName.getText().toString().trim();
        if (projectName.isEmpty()) {
            projectName = "Project " + System.currentTimeMillis();
        }
        double total = 0;
        for (SummaryItem item : selectedItems) {
            total += item.getSubtotal();
        }
        summaryViewModel.saveToHistory(projectName, selectedItems, total, pdfPath, excelPath);
        Toast.makeText(requireContext(), getString(R.string.saved_to_history), Toast.LENGTH_SHORT).show();
    }
}
