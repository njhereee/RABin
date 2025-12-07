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
            if (path != null) {
                excelPath = path;
                viewExcel(path);
            }
        });

        summaryViewModel.errorMessage.observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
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
            String projectName = etProjectName.getText().toString().trim();
            if (projectName.isEmpty()) {
                projectName = "Project " + System.currentTimeMillis();
            }
            double total = 0;
            for (SummaryItem item : selectedItems) {
                total += item.getSubtotal();
            }
            summaryViewModel.generateExcel(projectName, selectedItems, total);
        });

        if (btnSaveHistory != null) {
            btnSaveHistory.setOnClickListener(v -> {
                saveToHistory();
            });
        }
    }

    private void viewPdf(String path) {
        File file = new File(path);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(Uri.fromFile(file), "application/pdf");
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
        try {
            startActivity(intent);
            Toast.makeText(requireContext(), "PDF generated successfully", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(requireContext(), "No PDF viewer found", Toast.LENGTH_SHORT).show();
        }
    }

    private void viewExcel(String path) {
        File file = new File(path);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(Uri.fromFile(file), "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
        try {
            startActivity(intent);
            Toast.makeText(requireContext(), "Excel generated successfully", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(requireContext(), "No Excel viewer found", Toast.LENGTH_SHORT).show();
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
        Toast.makeText(requireContext(), "Saved to history", Toast.LENGTH_SHORT).show();
    }
}
