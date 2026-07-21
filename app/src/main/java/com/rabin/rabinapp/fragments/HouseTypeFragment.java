package com.rabin.rabinapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.adapter.HouseTypeAdapter;
import com.rabin.rabinapp.database.entity.HouseType;
import com.rabin.rabinapp.viewmodel.HouseTypeViewModel;
import com.rabin.rabinapp.utils.SessionManager;
import androidx.lifecycle.LiveData;
import java.util.List;

public class HouseTypeFragment extends Fragment {
    private HouseTypeViewModel viewModel;
    private RecyclerView rvHouseTypes;
    private MaterialButton btnImport;
    private LinearProgressIndicator progressIndicator;
    private HouseTypeAdapter adapter;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_house_type, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(HouseTypeViewModel.class);
        sessionManager = new SessionManager(requireContext());

        rvHouseTypes = view.findViewById(R.id.rvHouseTypes);
        btnImport = view.findViewById(R.id.btnImport);
        progressIndicator = view.findViewById(R.id.progressIndicator);

        setupRecyclerView();
        setupListeners();
        observeViewModel();

        // Load house types
        String location = sessionManager.getLocation();
        if (location == null || location.isEmpty()) {
            location = "Jakarta";
        }
        loadHouseTypes(location);
    }

    private void setupRecyclerView() {
        rvHouseTypes.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new HouseTypeAdapter(houseType -> {
            // Handle house type selection
            onHouseTypeSelected(houseType);
        });
        rvHouseTypes.setAdapter(adapter);
    }

    private void setupListeners() {
        btnImport.setOnClickListener(v -> {
            String location = sessionManager.getLocation();
            if (location == null || location.isEmpty()) {
                location = "Jakarta";
            }
            importHouseTypes(location);
        });
    }

    private void observeViewModel() {
        String location = sessionManager.getLocation();
        if (location == null || location.isEmpty()) {
            location = "Jakarta";
            sessionManager.setLocation(location);
        }
        
        // Make final for use in lambda
        final String finalLocation = location;
        
        android.util.Log.d("HouseTypeFragment", "========================================");
        android.util.Log.d("HouseTypeFragment", "Setting up observer for location: " + finalLocation);
        
        // Check count immediately (synchronous)
        int initialCount = viewModel.getHouseTypeCount(finalLocation);
        android.util.Log.d("HouseTypeFragment", "Initial house type count in database: " + initialCount);
        
        // Also check all locations to see if data exists elsewhere
        int countJakarta = viewModel.getHouseTypeCount("Jakarta");
        int countRiau = viewModel.getHouseTypeCount("Riau");
        android.util.Log.d("HouseTypeFragment", "Count Jakarta: " + countJakarta + ", Count Riau: " + countRiau);
        
        android.util.Log.d("HouseTypeFragment", "========================================");
        
        // Observe LiveData
        LiveData<List<HouseType>> houseTypesLiveData = viewModel.getAllHouseTypes(finalLocation);
        houseTypesLiveData.observe(getViewLifecycleOwner(), houseTypes -> {
            android.util.Log.d("HouseTypeFragment", "=== Observer triggered ===");
            android.util.Log.d("HouseTypeFragment", "House types: " + (houseTypes != null ? houseTypes.size() : 0) + " items");
            android.util.Log.d("HouseTypeFragment", "Adapter: " + (adapter != null ? "exists" : "null"));
            android.util.Log.d("HouseTypeFragment", "Location filter: " + finalLocation);
            
            if (houseTypes != null && !houseTypes.isEmpty()) {
                android.util.Log.d("HouseTypeFragment", "✓ House types list is not empty, updating adapter");
                if (adapter != null) {
                    android.util.Log.d("HouseTypeFragment", "Calling adapter.updateHouseTypes() with " + houseTypes.size() + " items");
                    adapter.updateHouseTypes(houseTypes);
                    
                    // Log first few items for verification
                    android.util.Log.d("HouseTypeFragment", "Sample house types in observer:");
                    for (int i = 0; i < Math.min(3, houseTypes.size()); i++) {
                        HouseType ht = houseTypes.get(i);
                        android.util.Log.d("HouseTypeFragment", "  - " + ht.getType() + 
                            " (Location: " + ht.getLocation() + 
                            ", Category: " + ht.getCategory() + 
                            ", ID: " + ht.getId() + ")");
                    }
                } else {
                    android.util.Log.e("HouseTypeFragment", "✗ ERROR: Adapter is null!");
                }
                
                rvHouseTypes.setVisibility(View.VISIBLE);
                View emptyState = getView().findViewById(R.id.emptyState);
                if (emptyState != null) {
                    emptyState.setVisibility(View.GONE);
                }
            } else {
                android.util.Log.w("HouseTypeFragment", "⚠ House types is null or empty");
                
                // Try to get data directly (synchronous) as fallback
                List<HouseType> directData = viewModel.getAllHouseTypesSync(finalLocation);
                android.util.Log.d("HouseTypeFragment", "Direct query result: " + (directData != null ? directData.size() : 0) + " items");
                if (directData != null && !directData.isEmpty() && adapter != null) {
                    android.util.Log.d("HouseTypeFragment", "Using direct query data as fallback");
                    adapter.updateHouseTypes(directData);
                    rvHouseTypes.setVisibility(View.VISIBLE);
                    View emptyState = getView().findViewById(R.id.emptyState);
                    if (emptyState != null) {
                        emptyState.setVisibility(View.GONE);
                    }
                } else {
                    rvHouseTypes.setVisibility(View.GONE);
                    View emptyState = getView().findViewById(R.id.emptyState);
                    if (emptyState != null) {
                        emptyState.setVisibility(View.VISIBLE);
                    }
                }
            }
        });

        viewModel.isLoading.observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null) {
                android.util.Log.d("HouseTypeFragment", "Loading state: " + isLoading);
                progressIndicator.setVisibility(isLoading ? View.VISIBLE : View.GONE);
                btnImport.setEnabled(!isLoading);
            }
        });

        viewModel.importMessage.observe(getViewLifecycleOwner(), message -> {
            if (message != null && !message.isEmpty()) {
                android.util.Log.d("HouseTypeFragment", "Import message: " + message);
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                if (message.contains("Successfully") || message.contains("imported")) {
                    // LiveData should automatically update, but let's verify and force refresh
                    android.util.Log.d("HouseTypeFragment", "Import successful, forcing refresh...");
                    
                    String loc = sessionManager.getLocation();
                    if (loc == null || loc.isEmpty()) {
                        loc = "Jakarta";
                        sessionManager.setLocation(loc);
                    }
                    
                    // Make final for use in lambda
                    final String finalLoc = loc;
                    
                    // Wait a bit for database to commit, then check
                    rvHouseTypes.postDelayed(() -> {
                        int count = viewModel.getHouseTypeCount(finalLoc);
                        android.util.Log.d("HouseTypeFragment", "Current house type count in database: " + count);
                        
                        // Force refresh by getting data directly
                        List<HouseType> directData = viewModel.getAllHouseTypesSync(finalLoc);
                        android.util.Log.d("HouseTypeFragment", "Direct query after import: " + 
                            (directData != null ? directData.size() : 0) + " items");
                        
                        if (directData != null && !directData.isEmpty() && adapter != null) {
                            android.util.Log.d("HouseTypeFragment", "Force updating adapter with direct data");
                            adapter.updateHouseTypes(directData);
                            rvHouseTypes.setVisibility(View.VISIBLE);
                            View emptyState = getView().findViewById(R.id.emptyState);
                            if (emptyState != null) {
                                emptyState.setVisibility(View.GONE);
                            }
                        }
                    }, 500); // Wait 500ms for database commit
                }
            }
        });
    }

    private void loadHouseTypes(String location) {
        android.util.Log.d("HouseTypeFragment", "loadHouseTypes called for location: " + location);
        // Data will be loaded via LiveData observer automatically
        // But let's verify the count
        int count = viewModel.getHouseTypeCount(location);
        android.util.Log.d("HouseTypeFragment", "House type count in database: " + count);
    }

    private void importHouseTypes(String location) {
        viewModel.importHouseTypes(location);
    }

    private void onHouseTypeSelected(HouseType houseType) {
        // Navigate to HouseTypeDetailFragment to show detailed report
        if (getActivity() instanceof com.rabin.rabinapp.MainActivity) {
            HouseTypeDetailFragment detailFragment = new HouseTypeDetailFragment();
            Bundle bundle = new Bundle();
            
            // Extract number from house type (e.g., "Tipe 21" -> "21")
            String typeNumber = houseType.getType();
            if (typeNumber.startsWith("Tipe ")) {
                typeNumber = typeNumber.substring(5).trim();
            } else if (typeNumber.startsWith("Tipe")) {
                typeNumber = typeNumber.substring(4).trim();
            } else {
                typeNumber = typeNumber.replaceAll("[^0-9]", "").trim();
            }
            
            // Pass both the full type name and the extracted number
            bundle.putString("houseType", houseType.getType());
            bundle.putString("houseTypeNumber", typeNumber);
            
            android.util.Log.d("HouseTypeFragment", "Navigating to detail for type: " + houseType.getType() + ", number: " + typeNumber);
            
            detailFragment.setArguments(bundle);
            // Add to back stack so user can go back to HouseTypeFragment
            ((com.rabin.rabinapp.MainActivity) getActivity()).replaceFragment(detailFragment, true);
            
            Toast.makeText(requireContext(), 
                    getString(R.string.loading_data, houseType.getType()), 
                    Toast.LENGTH_SHORT).show();
        }
    }
}

