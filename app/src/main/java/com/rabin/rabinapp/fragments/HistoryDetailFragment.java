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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.adapter.SummaryItemAdapter;
import com.rabin.rabinapp.database.entity.History;
import com.rabin.rabinapp.model.SummaryItem;
import com.rabin.rabinapp.utils.CurrencyFormatter;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryDetailFragment extends Fragment {
    private RecyclerView rvSummary;
    private TextInputEditText etSearch;
    private TextView tvTitle, tvDate, tvTotal;
    private MaterialButton btnViewPDF, btnViewExcel;
    private History history;
    private List<SummaryItem> items;
    private SummaryItemAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvSummary = view.findViewById(R.id.rvSummary);
        etSearch = view.findViewById(R.id.etSearch);
        tvTitle = view.findViewById(R.id.tvTitle);
        tvDate = view.findViewById(R.id.tvDate);
        tvTotal = view.findViewById(R.id.tvTotal);
        btnViewPDF = view.findViewById(R.id.btnViewPDF);
        btnViewExcel = view.findViewById(R.id.btnViewExcel);

        // Get History from arguments
        Bundle args = getArguments();
        if (args != null) {
            history = (History) args.getSerializable("history");
        }

        if (history == null) {
            Toast.makeText(requireContext(), getString(R.string.history_not_found), Toast.LENGTH_SHORT).show();
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
            return;
        }

        // Load items from JSON
        items = loadItemsFromJson(history.getItemsJson());

        // Setup UI
        setupUI();
        setupRecyclerView();
        setupSearch();
        setupListeners();
    }

    private List<SummaryItem> loadItemsFromJson(String itemsJson) {
        if (itemsJson == null || itemsJson.isEmpty()) {
            return new ArrayList<>();
        }
        
        try {
            Gson gson = new Gson();
            Type listType = new TypeToken<List<SummaryItem>>(){}.getType();
            List<SummaryItem> items = gson.fromJson(itemsJson, listType);
            return items != null ? items : new ArrayList<>();
        } catch (Exception e) {
            android.util.Log.e("HistoryDetailFragment", "Error parsing items JSON: " + e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    private void setupUI() {
        // Set title
        tvTitle.setText(history.getTitle());
        
        // Set date
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault());
        tvDate.setText(sdf.format(new Date(history.getDate())));
        
        // Set total
        tvTotal.setText(CurrencyFormatter.format(history.getTotalAmount()));
        
        // Show/hide PDF button
        if (history.getPdfPath() != null && !history.getPdfPath().isEmpty()) {
            btnViewPDF.setVisibility(View.VISIBLE);
        } else {
            btnViewPDF.setVisibility(View.GONE);
        }
        
        // Show/hide Excel button
        if (history.getExcelPath() != null && !history.getExcelPath().isEmpty()) {
            btnViewExcel.setVisibility(View.VISIBLE);
        } else {
            btnViewExcel.setVisibility(View.GONE);
        }
    }

    private void setupRecyclerView() {
        rvSummary.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new SummaryItemAdapter(items);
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

    private void setupListeners() {
        btnViewPDF.setOnClickListener(v -> {
            if (history.getPdfPath() != null) {
                viewFile(history.getPdfPath(), "application/pdf", "PDF");
            }
        });

        btnViewExcel.setOnClickListener(v -> {
            if (history.getExcelPath() != null) {
                viewFile(history.getExcelPath(), "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "Excel");
            }
        });
    }

    private void viewFile(String filePath, String mimeType, String fileType) {
        File file = new File(filePath);
        if (file.exists()) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(Uri.fromFile(file), mimeType);
            intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
            try {
                startActivity(intent);
                Toast.makeText(requireContext(), getString(R.string.file_opened, fileType), Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(requireContext(), getString(R.string.no_file_viewer, fileType), Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(requireContext(), getString(R.string.file_not_found, fileType), Toast.LENGTH_SHORT).show();
        }
    }
}

