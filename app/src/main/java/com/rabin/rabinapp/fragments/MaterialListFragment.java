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
import com.rabin.rabinapp.adapter.MaterialSimpleAdapter;
import com.rabin.rabinapp.model.MaterialItem;
import com.rabin.rabinapp.viewmodel.ManualInputViewModel;
import java.util.List;

public class MaterialListFragment extends Fragment {
    private RecyclerView rvMaterials;
    private TextInputEditText etSearch;
    private MaterialButton btnDone;
    private FloatingActionButton fabScrollToTop;
    private ManualInputViewModel viewModel;
    private MaterialSimpleAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_material_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvMaterials = view.findViewById(R.id.rvMaterials);
        etSearch = view.findViewById(R.id.etSearch);
        btnDone = view.findViewById(R.id.btnDone);
        fabScrollToTop = view.findViewById(R.id.fabScrollToTop);

        viewModel = new ViewModelProvider(requireActivity()).get(ManualInputViewModel.class);

        // Ensure data is loaded
        List<MaterialItem> currentMaterials = viewModel.materials.getValue();
        if (currentMaterials == null || currentMaterials.isEmpty()) {
            android.util.Log.d("MaterialListFragment", "No materials found, loading data...");
            viewModel.loadData();
        } else {
            android.util.Log.d("MaterialListFragment", "Materials available: " + currentMaterials.size() + " items");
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
        rvMaterials.setLayoutManager(layoutManager);
        adapter = new MaterialSimpleAdapter(new java.util.ArrayList<>(), (position, quantity) -> {
            if (viewModel.materials.getValue() != null) {
                List<MaterialItem> materials = viewModel.materials.getValue();
                if (position >= 0 && position < materials.size()) {
                    viewModel.updateMaterialQuantity(position, quantity);
                }
            }
        });
        rvMaterials.setAdapter(adapter);
        
        // Add scroll listener to show/hide scroll button
        rvMaterials.addOnScrollListener(new RecyclerView.OnScrollListener() {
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
                if (rvMaterials != null) {
                    rvMaterials.smoothScrollToPosition(0);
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
        viewModel.materials.observe(getViewLifecycleOwner(), materials -> {
            android.util.Log.d("MaterialListFragment", "Observer triggered - Materials: " + (materials != null ? materials.size() : 0) + " items");
            if (materials != null && adapter != null) {
                android.util.Log.d("MaterialListFragment", "Updating adapter with " + materials.size() + " items");
                adapter.updateMaterials(materials);
            } else {
                android.util.Log.w("MaterialListFragment", "Materials is null or adapter is null");
                if (materials == null) {
                    android.util.Log.w("MaterialListFragment", "Materials is null, triggering loadData()");
                    viewModel.loadData();
                }
            }
        });
        
        // Also observe immediately to get current value
        List<MaterialItem> currentMaterials = viewModel.materials.getValue();
        if (currentMaterials != null && !currentMaterials.isEmpty() && adapter != null) {
            android.util.Log.d("MaterialListFragment", "Setting initial data: " + currentMaterials.size() + " items");
            adapter.updateMaterials(currentMaterials);
        }
    }
}

