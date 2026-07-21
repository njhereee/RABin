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

        updateUserInfo();

        MaterialCardView cardChangeUsername = view.findViewById(R.id.cardChangeUsername);
        cardChangeUsername.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).replaceFragment(new ChangeUsernameFragment(), true);
            }
        });

        // Language change is now handled in drawer menu, remove from profile
        MaterialCardView cardChangeLanguage = view.findViewById(R.id.cardChangeLanguage);
        if (cardChangeLanguage != null) {
            cardChangeLanguage.setVisibility(View.GONE);
        }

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

    @Override
    public void onResume() {
        super.onResume();
        // Refresh user info when returning to this fragment
        updateUserInfo();
    }

    private void updateUserInfo() {
        if (tvUsername != null && sessionManager != null) {
            String username = sessionManager.getUsername();
            if (username != null && !username.isEmpty()) {
                tvUsername.setText(username);
            }
        }
        if (tvEmail != null && sessionManager != null) {
            String email = sessionManager.getEmail();
            if (email != null && !email.isEmpty()) {
                tvEmail.setText(email);
            }
        }
    }
}

