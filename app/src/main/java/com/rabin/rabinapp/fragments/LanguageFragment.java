package com.rabin.rabinapp.fragments;

import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.card.MaterialCardView;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.utils.LocaleHelper;

public class LanguageFragment extends Fragment {
    private String currentLanguage;
    private MaterialCardView cardIndonesian, cardEnglish;
    private TextView ivIndonesianCheck, ivEnglishCheck;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_language, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Get current language
        currentLanguage = LocaleHelper.getLanguage(requireContext());
        Log.d("LanguageFragment", "Current language: " + currentLanguage);

        // Initialize views
        cardIndonesian = view.findViewById(R.id.cardIndonesian);
        cardEnglish = view.findViewById(R.id.cardEnglish);
        ivIndonesianCheck = view.findViewById(R.id.ivIndonesianCheck);
        ivEnglishCheck = view.findViewById(R.id.ivEnglishCheck);

        // Hide English card - aplikasi hanya menggunakan bahasa Indonesia
        cardEnglish.setVisibility(View.GONE);

        // Set current selection
        updateSelection();

        // Set click listeners - hanya bahasa Indonesia
        cardIndonesian.setOnClickListener(v -> selectLanguage("id"));
    }

    private void updateSelection() {
        // Aplikasi hanya menggunakan bahasa Indonesia
        ivIndonesianCheck.setVisibility(View.VISIBLE);
        ivEnglishCheck.setVisibility(View.GONE);
        cardIndonesian.setCardBackgroundColor(getResources().getColor(R.color.pastel_blue_light, null));
        // Force set language to Indonesian
        if (!currentLanguage.equals("id")) {
            LocaleHelper.setLocale(requireContext(), "id");
        }
    }

    private void selectLanguage(String language) {
        Log.d("LanguageFragment", "selectLanguage called with: " + language);
        Log.d("LanguageFragment", "Current language: " + currentLanguage);

        if (language.equals(currentLanguage)) {
            Log.d("LanguageFragment", "Language already selected");
            return;
        }

        // Save language preference
        Log.d("LanguageFragment", "Saving language preference: " + language);
        LocaleHelper.setLocale(requireContext(), language);

        // Verify it was saved
        String savedLanguage = LocaleHelper.getLanguage(requireContext());
        Log.d("LanguageFragment", "Language saved, verification: " + savedLanguage);

        // Recreate activity to apply language change
        if (getActivity() != null) {
            Log.d("LanguageFragment", "Recreating activity...");

            new Handler().postDelayed(() -> {
                if (getActivity() != null) {
                    getActivity().recreate();
                }
            }, 200);
        } else {
            Log.e("LanguageFragment", "Activity is null, cannot restart!");
        }
    }
}