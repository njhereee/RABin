package com.rabin.rabinapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.ContentLoadingProgressBar;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.rabin.rabinapp.MainActivity;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.viewmodel.ReferenceViewModel;
import android.text.Editable;
import android.text.TextWatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class ReferenceFragment extends Fragment {
    private ReferenceViewModel viewModel;
    private ContentLoadingProgressBar progressBar;
    private TextInputEditText etSearchBuilding;
    private List<MaterialCardView> allCards;
    private Map<MaterialCardView, String> cardToNameMap;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reference, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Redirect to HouseTypeFragment to avoid duplication
        // HouseTypeFragment now handles all building types from database
        if (getActivity() instanceof MainActivity) {
            android.util.Log.d("ReferenceFragment", "Redirecting to HouseTypeFragment...");
            HouseTypeFragment houseTypeFragment = new HouseTypeFragment();
            ((MainActivity) getActivity()).replaceFragment(houseTypeFragment, false);
            return;
        }
        
        // Fallback: Keep old implementation if MainActivity is not available
        progressBar = view.findViewById(R.id.progressBar);
        etSearchBuilding = view.findViewById(R.id.etSearchBuilding);
        viewModel = new ViewModelProvider(this).get(ReferenceViewModel.class);
        
        allCards = new ArrayList<>();
        cardToNameMap = new HashMap<>();
        
        setupClickListeners(view);
        setupSearch();
        observeViewModel();
    }
    
    private void setupClickListeners(View view) {
        // Rumah Tinggal
        MaterialCardView cardTipe21 = view.findViewById(R.id.cardTipe21);
        if (cardTipe21 != null) {
            cardTipe21.setOnClickListener(v -> loadTemplate("tipe21"));
            allCards.add(cardTipe21);
            cardToNameMap.put(cardTipe21, getString(R.string.tipe_21) + " rumah tinggal");
        }
        
        MaterialCardView cardTipe36 = view.findViewById(R.id.cardTipe36);
        if (cardTipe36 != null) {
            cardTipe36.setOnClickListener(v -> loadTemplate("tipe36"));
            allCards.add(cardTipe36);
            cardToNameMap.put(cardTipe36, getString(R.string.tipe_36) + " rumah tinggal");
        }
        
        MaterialCardView cardTipe45 = view.findViewById(R.id.cardTipe45);
        if (cardTipe45 != null) {
            cardTipe45.setOnClickListener(v -> loadTemplate("tipe45"));
            allCards.add(cardTipe45);
            cardToNameMap.put(cardTipe45, getString(R.string.tipe_45) + " rumah tinggal");
        }
        
        MaterialCardView cardTipe54 = view.findViewById(R.id.cardTipe54);
        if (cardTipe54 != null) {
            cardTipe54.setOnClickListener(v -> loadTemplate("tipe54"));
            allCards.add(cardTipe54);
            cardToNameMap.put(cardTipe54, getString(R.string.tipe_54) + " rumah tinggal");
        }
        
        MaterialCardView cardTipe60 = view.findViewById(R.id.cardTipe60);
        if (cardTipe60 != null) {
            cardTipe60.setOnClickListener(v -> loadTemplate("tipe60"));
            allCards.add(cardTipe60);
            cardToNameMap.put(cardTipe60, getString(R.string.tipe_60) + " rumah tinggal");
        }
        
        MaterialCardView cardRumah2Lantai = view.findViewById(R.id.cardRumah2Lantai);
        if (cardRumah2Lantai != null) {
            cardRumah2Lantai.setOnClickListener(v -> loadTemplate("rumah2lantai"));
            allCards.add(cardRumah2Lantai);
            cardToNameMap.put(cardRumah2Lantai, getString(R.string.rumah_2_lantai) + " rumah tinggal");
        }
        
        // Bangunan Komersial
        MaterialCardView cardRuko1Lantai = view.findViewById(R.id.cardRuko1Lantai);
        if (cardRuko1Lantai != null) {
            cardRuko1Lantai.setOnClickListener(v -> loadTemplate("ruko1lantai"));
            allCards.add(cardRuko1Lantai);
            cardToNameMap.put(cardRuko1Lantai, getString(R.string.ruko_1_lantai) + " bangunan komersial");
        }
        
        MaterialCardView cardRuko2Lantai = view.findViewById(R.id.cardRuko2Lantai);
        if (cardRuko2Lantai != null) {
            cardRuko2Lantai.setOnClickListener(v -> loadTemplate("ruko2lantai"));
            allCards.add(cardRuko2Lantai);
            cardToNameMap.put(cardRuko2Lantai, getString(R.string.ruko_2_lantai) + " bangunan komersial");
        }
        
        MaterialCardView cardGedungKantor2Lantai = view.findViewById(R.id.cardGedungKantor2Lantai);
        if (cardGedungKantor2Lantai != null) {
            cardGedungKantor2Lantai.setOnClickListener(v -> loadTemplate("gedungkantor2lantai"));
            allCards.add(cardGedungKantor2Lantai);
            cardToNameMap.put(cardGedungKantor2Lantai, getString(R.string.gedung_kantor_2_lantai) + " bangunan komersial");
        }
        
        // Hunian Vertikal
        MaterialCardView cardApartemen1BR = view.findViewById(R.id.cardApartemen1BR);
        if (cardApartemen1BR != null) {
            cardApartemen1BR.setOnClickListener(v -> loadTemplate("apartemen1br"));
            allCards.add(cardApartemen1BR);
            cardToNameMap.put(cardApartemen1BR, getString(R.string.apartemen_1_br) + " hunian vertikal");
        }
        
        MaterialCardView cardApartemen2BR = view.findViewById(R.id.cardApartemen2BR);
        if (cardApartemen2BR != null) {
            cardApartemen2BR.setOnClickListener(v -> loadTemplate("apartemen2br"));
            allCards.add(cardApartemen2BR);
            cardToNameMap.put(cardApartemen2BR, getString(R.string.apartemen_2_br) + " hunian vertikal");
        }
        
        MaterialCardView cardKostKostan = view.findViewById(R.id.cardKostKostan);
        if (cardKostKostan != null) {
            cardKostKostan.setOnClickListener(v -> loadTemplate("kostkostan"));
            allCards.add(cardKostKostan);
            cardToNameMap.put(cardKostKostan, getString(R.string.kost_kostan) + " hunian vertikal");
        }
        
        // Custom
        MaterialCardView cardCustom = view.findViewById(R.id.cardCustom);
        if (cardCustom != null) {
            cardCustom.setOnClickListener(v -> {
                // Navigate to custom input fragment
                if (getActivity() instanceof MainActivity) {
                    ReferenceCustomFragment customFragment = new ReferenceCustomFragment();
                    ((MainActivity) getActivity()).replaceFragment(customFragment);
                }
            });
            allCards.add(cardCustom);
            cardToNameMap.put(cardCustom, getString(R.string.input_luas_bangunan) + " custom");
        }
    }

    private void setupSearch() {
        if (etSearchBuilding != null) {
            etSearchBuilding.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterBuildingTypes(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }
    }

    private void filterBuildingTypes(String query) {
        if (allCards == null || allCards.isEmpty()) {
            return;
        }

        String lowerQuery = query.toLowerCase().trim();

        for (MaterialCardView card : allCards) {
            if (card == null) continue;

            String cardName = cardToNameMap.get(card);
            if (cardName == null) {
                cardName = "";
            }

            if (lowerQuery.isEmpty() || cardName.toLowerCase().contains(lowerQuery)) {
                card.setVisibility(View.VISIBLE);
            } else {
                card.setVisibility(View.GONE);
            }
        }
    }
    
    private void loadTemplate(String typeId) {
        viewModel.loadTemplate(typeId);
    }
    
    private void observeViewModel() {
        // Observe loading state
        viewModel.isLoading.observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null && progressBar != null) {
                if (isLoading) {
                    progressBar.setVisibility(View.VISIBLE);
                } else {
                    progressBar.setVisibility(View.GONE);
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
