package com.rabin.rabinapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.card.MaterialCardView;
import com.rabin.rabinapp.MainActivity;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.utils.SessionManager;

public class ProfileFragment extends Fragment {
    private TextView tvUsername, tvEmail;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = new SessionManager(requireContext());

        tvUsername = view.findViewById(R.id.tvUsername);
        tvEmail = view.findViewById(R.id.tvEmail);

        tvUsername.setText(sessionManager.getUsername());
        tvEmail.setText(sessionManager.getEmail());

        MaterialCardView cardChangeUsername = view.findViewById(R.id.cardChangeUsername);
        cardChangeUsername.setOnClickListener(v -> {
            // TODO: Implement change username
        });

        MaterialCardView cardChangeLanguage = view.findViewById(R.id.cardChangeLanguage);
        cardChangeLanguage.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).replaceFragment(new LanguageFragment());
            }
        });

        MaterialCardView cardChangePassword = view.findViewById(R.id.cardChangePassword);
        cardChangePassword.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).replaceFragment(new ChangePasswordFragment());
            }
        });

        MaterialCardView cardLogout = view.findViewById(R.id.cardLogout);
        cardLogout.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).replaceFragment(new LogoutFragment());
            }
        });
    }
}

