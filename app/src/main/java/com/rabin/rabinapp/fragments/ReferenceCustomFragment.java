package com.rabin.rabinapp.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.ContentLoadingProgressBar;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.rabin.rabinapp.MainActivity;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.viewmodel.ReferenceViewModel;

public class ReferenceCustomFragment extends Fragment {
    private ReferenceViewModel viewModel;
    private TextInputLayout tilLuasBangunan;
    private TextInputEditText etLuasBangunan;
    private MaterialButton btnContinue;
    private ContentLoadingProgressBar progressBar;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reference_custom, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        tilLuasBangunan = view.findViewById(R.id.tilLuasBangunan);
        etLuasBangunan = view.findViewById(R.id.etLuasBangunan);
        btnContinue = view.findViewById(R.id.btnContinue);
        progressBar = view.findViewById(R.id.progressBar);
        
        viewModel = new ViewModelProvider(this).get(ReferenceViewModel.class);
        
        setupListeners();
        observeViewModel();
    }
    
    private void setupListeners() {
        btnContinue.setOnClickListener(v -> {
            String luasStr = etLuasBangunan.getText().toString().trim();
            
            if (TextUtils.isEmpty(luasStr)) {
                tilLuasBangunan.setError(getString(R.string.error_area_required));
                return;
            }
            
            try {
                double luas = Double.parseDouble(luasStr);
                if (luas <= 0) {
                    tilLuasBangunan.setError(getString(R.string.error_area_invalid));
                    return;
                }
                
                tilLuasBangunan.setError(null);
                viewModel.computeCustomTemplate(luas);
            } catch (NumberFormatException e) {
                tilLuasBangunan.setError(getString(R.string.error_area_invalid));
            }
        });
    }
    
    private void observeViewModel() {
        // Observe loading state
        viewModel.isLoading.observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null && progressBar != null) {
                if (isLoading) {
                    progressBar.setVisibility(View.VISIBLE);
                    btnContinue.setEnabled(false);
                } else {
                    progressBar.setVisibility(View.GONE);
                    btnContinue.setEnabled(true);
                }
            }
        });
        
        // Observe selected items
        viewModel.selectedItems.observe(getViewLifecycleOwner(), items -> {
            if (items != null && !items.isEmpty()) {
                navigateToSummary(items);
            }
        });
        
        // Observe error messages
        viewModel.errorMessage.observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private void navigateToSummary(java.util.List<com.rabin.rabinapp.model.SummaryItem> items) {
        if (getActivity() instanceof MainActivity) {
            SummaryFragment summaryFragment = new SummaryFragment();
            Bundle bundle = new Bundle();
            bundle.putSerializable("selectedItems", new java.util.ArrayList<>(items));
            summaryFragment.setArguments(bundle);
            ((MainActivity) getActivity()).replaceFragment(summaryFragment);
        }
    }
}

