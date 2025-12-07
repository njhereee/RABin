package com.rabin.rabinapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.rabin.rabinapp.MainActivity;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.utils.LocaleHelper;

public class LanguageFragment extends Fragment {
    private String currentLanguage;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_language, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        currentLanguage = LocaleHelper.getLanguage(requireContext());
        Log.d("LanguageFragment", "Current language: " + currentLanguage);

        // Show language selection dialog
        showLanguageDialog();
    }

    private void showLanguageDialog() {
        String[] languages = {
            getString(R.string.indonesian),
            getString(R.string.english)
        };

        int selectedIndex = "in".equals(currentLanguage) ? 0 : 1;

        new MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.select_language)
            .setSingleChoiceItems(languages, selectedIndex, (dialog, which) -> {
                String selectedLanguage = (which == 0) ? "in" : "en";
                selectLanguage(selectedLanguage);
                dialog.dismiss();
            })
            .setNegativeButton(android.R.string.cancel, (dialog, which) -> {
                // Go back to previous fragment
                if (getActivity() != null) {
                    getActivity().onBackPressed();
                }
            })
            .setOnCancelListener(dialog -> {
                // Go back to previous fragment
                if (getActivity() != null) {
                    getActivity().onBackPressed();
                }
            })
            .show();
    }

    private void selectLanguage(String language) {
        Log.d("LanguageFragment", "selectLanguage called with: " + language);
        Log.d("LanguageFragment", "Current language: " + currentLanguage);
        
        if (language.equals(currentLanguage)) {
            Log.d("LanguageFragment", "Language already selected, doing nothing");
            return;
        }

        // Save language preference
        Log.d("LanguageFragment", "Saving language preference: " + language);
        LocaleHelper.setLocale(requireContext(), language);
        
        // Verify it was saved
        String savedLanguage = LocaleHelper.getLanguage(requireContext());
        Log.d("LanguageFragment", "Language saved, verification: " + savedLanguage);

        // Force restart MainActivity to apply language change
        if (getActivity() != null) {
            Log.d("LanguageFragment", "Restarting MainActivity...");
            Intent intent = new Intent(requireContext(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            getActivity().finish();
            
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.JELLY_BEAN) {
                getActivity().finishAffinity();
            }
        } else {
            Log.e("LanguageFragment", "Activity is null, cannot restart!");
        }
    }
}
