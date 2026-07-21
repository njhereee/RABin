package com.rabin.rabinapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.button.MaterialButton;
import com.rabin.rabinapp.MainActivity;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.model.MaterialItem;
import com.rabin.rabinapp.model.ServiceItem;
import com.rabin.rabinapp.viewmodel.ManualInputViewModel;
import java.util.List;

public class InputManualFragment extends Fragment {
    private MaterialCardView cardMaterial, cardService;
    private MaterialButton btnSummary;
    private ManualInputViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_input_manual, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        android.util.Log.e("InputManualFragment", "========================================");
        android.util.Log.e("InputManualFragment", "onViewCreated STARTED");
        android.util.Log.e("InputManualFragment", "========================================");

        cardMaterial = view.findViewById(R.id.cardMaterial);
        cardService = view.findViewById(R.id.cardService);
        btnSummary = view.findViewById(R.id.btnSummary);
        
        android.util.Log.d("InputManualFragment", "Views initialized");

        viewModel = new ViewModelProvider(requireActivity()).get(ManualInputViewModel.class);
        android.util.Log.d("InputManualFragment", "ViewModel obtained");

        // Always ensure data is loaded first
        android.util.Log.d("InputManualFragment", "Checking data availability...");
        
        // Check current values
        List<MaterialItem> currentMaterials = viewModel.materials.getValue();
        List<ServiceItem> currentServices = viewModel.services.getValue();
        
        if (currentMaterials == null || currentMaterials.isEmpty() ||
            currentServices == null || currentServices.isEmpty()) {
            android.util.Log.d("InputManualFragment", "Data not available, loading from Room/JSON...");
            viewModel.loadData();
        } else {
            android.util.Log.d("InputManualFragment", "Data already available - Materials: " + 
                currentMaterials.size() + ", Services: " + currentServices.size());
        }
        
        // Check if houseTypeId is passed (from HouseTypeFragment)
        Bundle args = getArguments();
        if (args != null && args.containsKey("houseTypeId")) {
            long houseTypeId = args.getLong("houseTypeId");
            String houseType = args.getString("houseType", "");
            android.util.Log.d("InputManualFragment", "House type selected: " + houseType + " (ID: " + houseTypeId + ")");
            
            // Wait for both materials and services to be loaded, then auto-fill
            final long finalHouseTypeId = houseTypeId;
            final boolean[] materialsLoaded = {false};
            final boolean[] servicesLoaded = {false};
            
            viewModel.materials.observe(getViewLifecycleOwner(), materials -> {
                if (materials != null && !materials.isEmpty()) {
                    android.util.Log.d("InputManualFragment", "Materials loaded: " + materials.size() + " items");
                    materialsLoaded[0] = true;
                    if (materialsLoaded[0] && servicesLoaded[0]) {
                        android.util.Log.d("InputManualFragment", "Both materials and services loaded, auto-filling from house type...");
                        viewModel.loadFromHouseType(finalHouseTypeId);
                    }
                }
            });
            
            viewModel.services.observe(getViewLifecycleOwner(), services -> {
                if (services != null && !services.isEmpty()) {
                    android.util.Log.d("InputManualFragment", "Services loaded: " + services.size() + " items");
                    servicesLoaded[0] = true;
                    if (materialsLoaded[0] && servicesLoaded[0]) {
                        android.util.Log.d("InputManualFragment", "Both materials and services loaded, auto-filling from house type...");
                        viewModel.loadFromHouseType(finalHouseTypeId);
                    }
                }
            });
        } else {
            // Observe materials and services normally (without auto-fill)
            viewModel.materials.observe(getViewLifecycleOwner(), materials -> {
                if (materials != null && !materials.isEmpty()) {
                    android.util.Log.d("InputManualFragment", "Materials loaded: " + materials.size() + " items");
                }
            });
            
            viewModel.services.observe(getViewLifecycleOwner(), services -> {
                if (services != null && !services.isEmpty()) {
                    android.util.Log.d("InputManualFragment", "Services loaded: " + services.size() + " items");
                }
            });
        }

        // Setup click listeners
        if (cardMaterial != null) {
            cardMaterial.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).replaceFragment(new MaterialListFragment());
                }
            });
        }

        if (cardService != null) {
            cardService.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).replaceFragment(new ServiceListFragment());
                }
            });
        }

        if (btnSummary != null) {
            btnSummary.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).replaceFragment(new SummaryFragment());
                }
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Data is already cached in Room, no need to reload
        android.util.Log.d("InputManualFragment", "onResume - Data should already be loaded from Room");
    }
}
