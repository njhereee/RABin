package com.rabin.rabinapp.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.rabin.rabinapp.MainActivity;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.adapter.ServiceSimpleAdapter;
import com.rabin.rabinapp.model.ServiceItem;
import com.rabin.rabinapp.viewmodel.ManualInputViewModel;
import java.util.List;

public class ServiceListFragment extends Fragment {
    private RecyclerView rvServices;
    private TextInputEditText etSearch;
    private MaterialButton btnDone;
    private FloatingActionButton fabScrollToTop;
    private ManualInputViewModel viewModel;
    private ServiceSimpleAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_service_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvServices = view.findViewById(R.id.rvServices);
        etSearch = view.findViewById(R.id.etSearch);
        btnDone = view.findViewById(R.id.btnDone);
        fabScrollToTop = view.findViewById(R.id.fabScrollToTop);

        viewModel = new ViewModelProvider(requireActivity()).get(ManualInputViewModel.class);

        android.util.Log.d("ServiceListFragment", "=== ServiceListFragment onViewCreated ===");
        
        // Ensure data is loaded
        List<ServiceItem> currentServices = viewModel.services.getValue();
        android.util.Log.d("ServiceListFragment", "Current services from ViewModel: " + (currentServices != null ? currentServices.size() : 0) + " items");
        
        if (currentServices == null || currentServices.isEmpty()) {
            android.util.Log.w("ServiceListFragment", "⚠ No services found, triggering loadData()...");
            viewModel.loadData();
            
            // Wait a bit and check again
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                List<ServiceItem> servicesAfterLoad = viewModel.services.getValue();
                android.util.Log.d("ServiceListFragment", "Services after loadData(): " + (servicesAfterLoad != null ? servicesAfterLoad.size() : 0) + " items");
                if (servicesAfterLoad != null && !servicesAfterLoad.isEmpty() && adapter != null) {
                    android.util.Log.d("ServiceListFragment", "Updating adapter with delayed data: " + servicesAfterLoad.size() + " items");
                    adapter.updateServices(servicesAfterLoad);
                }
            }, 2000);
        } else {
            android.util.Log.d("ServiceListFragment", "✓ Services available: " + currentServices.size() + " items");
        }

        setupRecyclerView();
        setupSearch();
        setupScrollButton();
        observeViewModel();

        if (btnDone != null) {
            btnDone.setOnClickListener(v -> {
                if (getActivity() != null) {
                    getActivity().onBackPressed();
                }
            });
        }
    }

    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        rvServices.setLayoutManager(layoutManager);
        adapter = new ServiceSimpleAdapter(new java.util.ArrayList<>(), (position, quantity) -> {
            if (viewModel.services.getValue() != null) {
                List<ServiceItem> services = viewModel.services.getValue();
                if (position >= 0 && position < services.size()) {
                    viewModel.updateServiceQuantity(position, quantity);
                }
            }
        });
        rvServices.setAdapter(adapter);
        
        // Add scroll listener to show/hide scroll button
        rvServices.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (fabScrollToTop != null) {
                    if (layoutManager.findFirstVisibleItemPosition() > 5) {
                        // Show button when scrolled down
                        if (fabScrollToTop.getVisibility() != View.VISIBLE) {
                            fabScrollToTop.show();
                        }
                    } else {
                        // Hide button when near top
                        if (fabScrollToTop.getVisibility() == View.VISIBLE) {
                            fabScrollToTop.hide();
                        }
                    }
                }
            }
        });
    }
    
    private void setupScrollButton() {
        if (fabScrollToTop != null) {
            fabScrollToTop.setOnClickListener(v -> {
                if (rvServices != null) {
                    rvServices.smoothScrollToPosition(0);
                }
            });
        }
    }

    private void setupSearch() {
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (adapter != null) {
                        adapter.filter(s.toString());
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void observeViewModel() {
        android.util.Log.d("ServiceListFragment", "Setting up observer for services LiveData");
        
        viewModel.services.observe(getViewLifecycleOwner(), services -> {
            android.util.Log.d("ServiceListFragment", "=== Observer triggered ===");
            android.util.Log.d("ServiceListFragment", "Services: " + (services != null ? services.size() : 0) + " items");
            android.util.Log.d("ServiceListFragment", "Adapter: " + (adapter != null ? "exists" : "null"));
            
            if (services != null && !services.isEmpty()) {
                android.util.Log.d("ServiceListFragment", "✓ Services list is not empty, updating adapter");
                if (adapter != null) {
                    android.util.Log.d("ServiceListFragment", "Calling adapter.updateServices() with " + services.size() + " items");
                    adapter.updateServices(services);
                    
                    // Log first few items for verification
                    android.util.Log.d("ServiceListFragment", "Sample services in observer:");
                    for (int i = 0; i < Math.min(3, services.size()); i++) {
                        android.util.Log.d("ServiceListFragment", "  - " + services.get(i).getName() + " (" + services.get(i).getCategory() + ")");
                    }
                } else {
                    android.util.Log.e("ServiceListFragment", "✗ ERROR: Adapter is null!");
                }
            } else {
                android.util.Log.w("ServiceListFragment", "⚠ Services is null or empty");
                if (services == null) {
                    android.util.Log.w("ServiceListFragment", "Services is null, triggering loadData()");
                    viewModel.loadData();
                } else if (services.isEmpty()) {
                    android.util.Log.w("ServiceListFragment", "Services list is empty, triggering loadData()");
                    viewModel.loadData();
                }
            }
        });
        
        // Also observe immediately to get current value
        List<ServiceItem> currentServices = viewModel.services.getValue();
        android.util.Log.d("ServiceListFragment", "Immediate check - Current services: " + (currentServices != null ? currentServices.size() : 0) + " items");
        if (currentServices != null && !currentServices.isEmpty() && adapter != null) {
            android.util.Log.d("ServiceListFragment", "Setting initial data immediately: " + currentServices.size() + " items");
            adapter.updateServices(currentServices);
        } else {
            android.util.Log.w("ServiceListFragment", "No initial data available - will wait for observer");
        }
    }
}

