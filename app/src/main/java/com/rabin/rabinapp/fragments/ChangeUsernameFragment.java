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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.rabin.rabinapp.R;
import com.rabin.rabinapp.utils.SessionManager;
import com.rabin.rabinapp.viewmodel.ProfileViewModel;

public class ChangeUsernameFragment extends Fragment {
    private TextInputLayout tilNewUsername;
    private TextInputEditText etNewUsername;
    private MaterialButton btnSave;
    private ProfileViewModel viewModel;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_change_username, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        tilNewUsername = view.findViewById(R.id.tilNewUsername);
        etNewUsername = view.findViewById(R.id.etNewUsername);
        btnSave = view.findViewById(R.id.btnSave);

        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        // Set current username as hint
        String currentUsername = sessionManager.getUsername();
        if (currentUsername != null && !currentUsername.isEmpty()) {
            etNewUsername.setHint("Current: " + currentUsername);
        }

        viewModel.isUsernameChanged.observe(getViewLifecycleOwner(), success -> {
            if (success != null && success) {
                Toast.makeText(requireContext(), getString(R.string.success_username_changed), Toast.LENGTH_SHORT).show();
                // Update MainActivity header if needed
                if (getActivity() instanceof com.rabin.rabinapp.MainActivity) {
                    ((com.rabin.rabinapp.MainActivity) getActivity()).updateHeader();
                }
                getActivity().onBackPressed();
            }
        });

        viewModel.errorMessage.observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });

        btnSave.setOnClickListener(v -> {
            String newUsername = etNewUsername.getText().toString().trim();

            if (newUsername.isEmpty()) {
                tilNewUsername.setError(getString(R.string.username_required));
                return;
            }

            if (newUsername.length() < 3) {
                tilNewUsername.setError(getString(R.string.username_min_length));
                return;
            }

            if (newUsername.equals(currentUsername)) {
                tilNewUsername.setError(getString(R.string.username_same));
                return;
            }

            tilNewUsername.setError(null);
            viewModel.changeUsername(newUsername);
        });
    }
}

