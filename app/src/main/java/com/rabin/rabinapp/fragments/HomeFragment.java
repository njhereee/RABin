package com.rabin.rabinapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.rabin.rabinapp.MainActivity;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.utils.SessionManager;

public class HomeFragment extends Fragment {

    private Spinner spinnerLocation;
    private SessionManager sessionManager;

    // Kode lokasi yang dipakai di SessionManager, JSON, DB (JANGAN diterjemahkan)
    private final String[] LOCATION_CODES = new String[]{"Jakarta", "Riau"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());

        spinnerLocation = view.findViewById(R.id.spinnerLocation);

        // ==== LABEL LOKASI PAKAI STRING RESOURCES (BIAR BISA 2 BAHASA) ====
        String[] locationLabels = new String[]{
                getString(R.string.jakarta),   // values/strings.xml & values-id/strings.xml
                getString(R.string.riau)
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(requireContext(),
                        android.R.layout.simple_spinner_item,
                        locationLabels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLocation.setAdapter(adapter);

        // ==== SET SELECTION SESUAI LOKASI YANG TERSIMPAN ====
        String currentLocation = sessionManager.getLocation();
        if (currentLocation == null || currentLocation.isEmpty()) {
            currentLocation = "Jakarta";
            sessionManager.setLocation(currentLocation);
        }

        int selectedIndex = 0; // default Jakarta
        for (int i = 0; i < LOCATION_CODES.length; i++) {
            if (LOCATION_CODES[i].equalsIgnoreCase(currentLocation)) {
                selectedIndex = i;
                break;
            }
        }
        // false biar nggak langsung trigger onItemSelected lagi
        spinnerLocation.setSelection(selectedIndex, false);

        // ==== LISTENER SPINNER ====
        spinnerLocation.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            boolean firstCall = true; // kadang onItemSelected ke-trigger pas awal

            @Override
            public void onItemSelected(AdapterView<?> parent, View itemView, int position, long id) {
                // Hindari nulis ke SessionManager kalau baru pertama kali setSelection
                if (firstCall) {
                    firstCall = false;
                    return;
                }

                String selectedCode = LOCATION_CODES[position]; // Jakarta / Riau (tidak diterjemahkan)
                String oldLocation = sessionManager.getLocation();

                if (oldLocation == null || !oldLocation.equalsIgnoreCase(selectedCode)) {
                    sessionManager.setLocation(selectedCode);

                    // Kalau mau, di sini kamu bisa reload data lagi
                    // misal lewat ViewModel atau panggil activity:
                    // ManualInputViewModel.reloadData() sudah kamu lakukan di MainActivity
                    // saat ganti lokasi lewat menu.
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // nothing
            }
        });

        // ==== CARD "MANUAL INPUT" ====
        MaterialCardView cardInputManual = view.findViewById(R.id.cardInputManual);
        if (cardInputManual != null) {
            cardInputManual.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).replaceFragment(new InputManualFragment());
                }
            });
        }

        // ==== CARD "CHOOSE BUILDING TYPE (REFERENCE)" ====
        MaterialCardView cardReference = view.findViewById(R.id.cardReference);
        if (cardReference != null) {
            cardReference.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity())
                            .replaceFragment(new HouseTypeFragment());
                }
            });
        }
    }
}
