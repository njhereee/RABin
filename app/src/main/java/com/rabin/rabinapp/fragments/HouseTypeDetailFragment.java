package com.rabin.rabinapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.adapter.WorkCategoryAdapter;
import com.rabin.rabinapp.model.WorkDetail;
import com.rabin.rabinapp.utils.CurrencyFormatter;
import com.rabin.rabinapp.utils.SessionManager;
import com.rabin.rabinapp.utils.WorkDetailJSONLoader;
import com.rabin.rabinapp.utils.WorkDetailPDFGenerator;
import com.rabin.rabinapp.utils.WorkDetailExcelGenerator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HouseTypeDetailFragment extends Fragment {
    private TextView tvTitle, tvDescription, tvLuas, tvKamar, tvTotalMaterial, tvTotalUpah, 
                     tvSubtotalMaterialUpah, tvOverheadProfit, tvPpn, tvGrandTotal, 
                     tvBiayaPerMeter, tvPersentaseMaterial, tvPersentaseUpah;
    private RecyclerView rvWorkCategories;
    private MaterialButton btnGeneratePDF, btnGenerateExcel;
    private LinearProgressIndicator progressIndicator;
    private WorkDetail workDetail;
    private String houseTypeNumber;
    private SessionManager sessionManager;
    private ExecutorService executorService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_house_type_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        executorService = Executors.newSingleThreadExecutor();

        // Get arguments
        Bundle args = getArguments();
        if (args != null) {
            // Try to get houseTypeNumber directly first
            houseTypeNumber = args.getString("houseTypeNumber");
            
            // If not provided, extract from houseType string
            if (houseTypeNumber == null || houseTypeNumber.isEmpty()) {
                String houseType = args.getString("houseType", "");
                android.util.Log.d("HouseTypeDetailFragment", "Received houseType: " + houseType);
                
                // Extract number from "Tipe 21" -> "21"
                if (houseType != null && !houseType.isEmpty()) {
                    if (houseType.startsWith("Tipe ")) {
                        houseTypeNumber = houseType.substring(5).trim();
                    } else if (houseType.startsWith("Tipe")) {
                        houseTypeNumber = houseType.substring(4).trim();
                    } else {
                        // Extract any numbers from the string
                        houseTypeNumber = houseType.replaceAll("[^0-9]", "").trim();
                    }
                }
            }
            
            android.util.Log.d("HouseTypeDetailFragment", "Extracted houseTypeNumber: " + houseTypeNumber);
        }

        if (houseTypeNumber == null || houseTypeNumber.isEmpty()) {
            android.util.Log.e("HouseTypeDetailFragment", "Invalid house type number");
            Toast.makeText(requireContext(), getString(R.string.invalid_house_type), Toast.LENGTH_SHORT).show();
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
            return;
        }

        // Initialize views
        tvTitle = view.findViewById(R.id.tvTitle);
        tvDescription = view.findViewById(R.id.tvDescription);
        tvLuas = view.findViewById(R.id.tvLuas);
        tvKamar = view.findViewById(R.id.tvKamar);
        tvTotalMaterial = view.findViewById(R.id.tvTotalMaterial);
        tvTotalUpah = view.findViewById(R.id.tvTotalUpah);
        tvSubtotalMaterialUpah = view.findViewById(R.id.tvSubtotalMaterialUpah);
        tvOverheadProfit = view.findViewById(R.id.tvOverheadProfit);
        tvPpn = view.findViewById(R.id.tvPpn);
        tvGrandTotal = view.findViewById(R.id.tvGrandTotal);
        tvBiayaPerMeter = view.findViewById(R.id.tvBiayaPerMeter);
        tvPersentaseMaterial = view.findViewById(R.id.tvPersentaseMaterial);
        tvPersentaseUpah = view.findViewById(R.id.tvPersentaseUpah);
        rvWorkCategories = view.findViewById(R.id.rvWorkCategories);
        btnGeneratePDF = view.findViewById(R.id.btnGeneratePDF);
        btnGenerateExcel = view.findViewById(R.id.btnGenerateExcel);
        progressIndicator = view.findViewById(R.id.progressIndicator);

        // Load work detail
        loadWorkDetail();

        // Setup listeners
        btnGeneratePDF.setOnClickListener(v -> generatePDF());
        btnGenerateExcel.setOnClickListener(v -> generateExcel());
    }

    private void loadWorkDetail() {
        progressIndicator.setVisibility(View.VISIBLE);
        
        executorService.execute(() -> {
            String location = sessionManager.getLocation();
            if (location == null || location.isEmpty()) {
                location = "Jakarta";
            }

            android.util.Log.d("HouseTypeDetailFragment", "Loading work detail for type: " + houseTypeNumber + ", location: " + location);
            workDetail = WorkDetailJSONLoader.loadWorkDetail(requireContext(), houseTypeNumber, location);

            requireActivity().runOnUiThread(() -> {
                progressIndicator.setVisibility(View.GONE);
                
                if (workDetail != null) {
                    android.util.Log.d("HouseTypeDetailFragment", "========================================");
                    android.util.Log.d("HouseTypeDetailFragment", "WORK DETAIL LOADED SUCCESSFULLY");
                    android.util.Log.d("HouseTypeDetailFragment", "========================================");
                    android.util.Log.d("HouseTypeDetailFragment", "Type: " + workDetail.getTipe());
                    android.util.Log.d("HouseTypeDetailFragment", "Grand Total: " + workDetail.getGrandTotal());
                    
                    // Verifikasi lengkap semua data
                    com.rabin.rabinapp.utils.WorkDetailDataVerifier.verifyAllData(workDetail);
                    com.rabin.rabinapp.utils.WorkDetailDataVerifier.printCompleteSummary(workDetail);
                    
                    // Log semua kategori yang ter-load
                    if (workDetail.getPekerjaan() != null) {
                        android.util.Log.d("HouseTypeDetailFragment", "Total categories loaded: " + workDetail.getPekerjaan().size());
                        for (int i = 0; i < workDetail.getPekerjaan().size(); i++) {
                            WorkDetail.WorkCategory cat = workDetail.getPekerjaan().get(i);
                            android.util.Log.d("HouseTypeDetailFragment", "  Category #" + (i + 1) + ": " + cat.getKategori() + 
                                      " (" + (cat.getItems() != null ? cat.getItems().size() : 0) + " items)");
                        }
                    } else {
                        android.util.Log.e("HouseTypeDetailFragment", "ERROR: pekerjaan list is NULL!");
                    }
                    
                    displayWorkDetail();
                } else {
                    android.util.Log.e("HouseTypeDetailFragment", "Failed to load work detail from JSON file: RAB_Detail_Material_Upah_Tipe_" + houseTypeNumber + ".json");
                    Toast.makeText(requireContext(), getString(R.string.failed_load_detail) + ": RAB_Detail_Material_Upah_Tipe_" + houseTypeNumber + ".json", Toast.LENGTH_LONG).show();
                    if (getActivity() != null) {
                        getActivity().onBackPressed();
                    }
                }
            });
        });
    }

    private void displayWorkDetail() {
        // Set header info
        tvTitle.setText(getString(R.string.type) + " " + workDetail.getTipe());
        tvDescription.setText(workDetail.getDeskripsi());
        tvLuas.setText(workDetail.getLuasBangunan() + " " + workDetail.getSatuanLuas());
        tvKamar.setText(getString(R.string.room_format, workDetail.getKamarTidur(), workDetail.getKamarMandi()));
        
        // Set totals lengkap
        tvTotalMaterial.setText(CurrencyFormatter.format(workDetail.getTotalMaterial()));
        tvTotalUpah.setText(CurrencyFormatter.format(workDetail.getTotalUpah()));
        tvSubtotalMaterialUpah.setText(CurrencyFormatter.format(workDetail.getSubtotalMaterialUpah()));
        tvOverheadProfit.setText(CurrencyFormatter.format(workDetail.getOverheadProfit()));
        tvPpn.setText(CurrencyFormatter.format(workDetail.getPpn()));
        tvGrandTotal.setText(CurrencyFormatter.format(workDetail.getGrandTotal()));
        tvBiayaPerMeter.setText(CurrencyFormatter.format(workDetail.getBiayaPerMeter()));
        tvPersentaseMaterial.setText(workDetail.getPersentaseMaterial() + "%");
        tvPersentaseUpah.setText(workDetail.getPersentaseUpah() + "%");

        // Setup RecyclerView
        List<WorkDetail.WorkCategory> pekerjaanList = workDetail.getPekerjaan();
        android.util.Log.d("HouseTypeDetailFragment", "========================================");
        android.util.Log.d("HouseTypeDetailFragment", "SETTING UP RECYCLERVIEW");
        android.util.Log.d("HouseTypeDetailFragment", "Total categories: " + (pekerjaanList != null ? pekerjaanList.size() : 0));
        
        if (pekerjaanList != null) {
            for (int i = 0; i < pekerjaanList.size(); i++) {
                WorkDetail.WorkCategory cat = pekerjaanList.get(i);
                android.util.Log.d("HouseTypeDetailFragment", "  Category #" + (i + 1) + ": " + cat.getKategori() + 
                          " (" + (cat.getItems() != null ? cat.getItems().size() : 0) + " items)");
            }
        }
        android.util.Log.d("HouseTypeDetailFragment", "========================================");
        
        // Setup RecyclerView dengan LinearLayoutManager
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        rvWorkCategories.setLayoutManager(layoutManager);
        
        // Pastikan RecyclerView bisa scroll
        rvWorkCategories.setNestedScrollingEnabled(false);
        
        WorkCategoryAdapter adapter = new WorkCategoryAdapter(pekerjaanList);
        rvWorkCategories.setAdapter(adapter);
        
        // Force RecyclerView to refresh dan request layout
        adapter.notifyDataSetChanged();
        rvWorkCategories.post(() -> {
            rvWorkCategories.requestLayout();
            android.util.Log.d("HouseTypeDetailFragment", "RecyclerView layout requested. Item count: " + adapter.getItemCount());
        });
        
        android.util.Log.d("HouseTypeDetailFragment", "RecyclerView adapter set with " + 
                          (pekerjaanList != null ? pekerjaanList.size() : 0) + " categories");
        android.util.Log.d("HouseTypeDetailFragment", "Adapter getItemCount: " + adapter.getItemCount());
    }

    private void generatePDF() {
        if (workDetail == null) {
            Toast.makeText(requireContext(), getString(R.string.no_data_to_export), Toast.LENGTH_SHORT).show();
            return;
        }

        progressIndicator.setVisibility(View.VISIBLE);
        btnGeneratePDF.setEnabled(false);
        btnGeneratePDF.setText(getString(R.string.generating_pdf));

        executorService.execute(() -> {
            try {
                String path = WorkDetailPDFGenerator.generatePDF(requireContext(), workDetail);
                
                requireActivity().runOnUiThread(() -> {
                    progressIndicator.setVisibility(View.GONE);
                    btnGeneratePDF.setEnabled(true);
                    btnGeneratePDF.setText(getString(R.string.generate_pdf));
                    
                    if (path != null && !path.isEmpty()) {
                        viewPDF(path);
                    } else {
                        Toast.makeText(requireContext(), getString(R.string.failed_generate_pdf), Toast.LENGTH_LONG).show();
                        android.util.Log.e("HouseTypeDetailFragment", "PDF generation returned null or empty path");
                    }
                });
            } catch (Exception e) {
                android.util.Log.e("HouseTypeDetailFragment", "Error generating PDF: " + e.getMessage(), e);
                requireActivity().runOnUiThread(() -> {
                    progressIndicator.setVisibility(View.GONE);
                    btnGeneratePDF.setEnabled(true);
                    btnGeneratePDF.setText(getString(R.string.generate_pdf));
                    Toast.makeText(requireContext(), getString(R.string.failed_generate_pdf) + ": " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void generateExcel() {
        if (workDetail == null) {
            Toast.makeText(requireContext(), "Data belum dimuat", Toast.LENGTH_SHORT).show();
            return;
        }

        progressIndicator.setVisibility(View.VISIBLE);
        btnGenerateExcel.setEnabled(false);

        executorService.execute(() -> {
            String path = WorkDetailExcelGenerator.generateExcel(requireContext(), workDetail);
            
            requireActivity().runOnUiThread(() -> {
                progressIndicator.setVisibility(View.GONE);
                btnGenerateExcel.setEnabled(true);
                
                if (path != null) {
                    viewExcel(path);
                } else {
                    Toast.makeText(requireContext(), getString(R.string.failed_generate_excel), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void viewPDF(String path) {
        java.io.File file = new java.io.File(path);
        if (!file.exists()) {
            Toast.makeText(requireContext(), getString(R.string.pdf_not_found), Toast.LENGTH_SHORT).show();
            return;
        }

        android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW);
        android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(
            requireContext(),
            requireContext().getPackageName() + ".fileprovider",
            file
        );
        intent.setDataAndType(uri, "application/pdf");
        intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NO_HISTORY);
        
        try {
            startActivity(intent);
            Toast.makeText(requireContext(), getString(R.string.pdf_generated), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(requireContext(), getString(R.string.no_pdf_viewer), Toast.LENGTH_SHORT).show();
        }
    }

    private void viewExcel(String path) {
        java.io.File file = new java.io.File(path);
        if (!file.exists()) {
            Toast.makeText(requireContext(), getString(R.string.excel_not_found), Toast.LENGTH_SHORT).show();
            return;
        }

        android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW);
        android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(
            requireContext(),
            requireContext().getPackageName() + ".fileprovider",
            file
        );
        intent.setDataAndType(uri, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NO_HISTORY);
        
        try {
            startActivity(intent);
            Toast.makeText(requireContext(), getString(R.string.excel_generated), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(requireContext(), getString(R.string.no_excel_viewer), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}

