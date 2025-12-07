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
import com.rabin.rabinapp.viewmodel.ProfileViewModel;

public class ChangePasswordFragment extends Fragment {
    private TextInputLayout tilCurrentPassword, tilNewPassword, tilConfirmNewPassword;
    private TextInputEditText etCurrentPassword, etNewPassword, etConfirmNewPassword;
    private MaterialButton btnSave;
    private ProfileViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_change_password, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tilCurrentPassword = view.findViewById(R.id.tilCurrentPassword);
        tilNewPassword = view.findViewById(R.id.tilNewPassword);
        tilConfirmNewPassword = view.findViewById(R.id.tilConfirmNewPassword);
        etCurrentPassword = view.findViewById(R.id.etCurrentPassword);
        etNewPassword = view.findViewById(R.id.etNewPassword);
        etConfirmNewPassword = view.findViewById(R.id.etConfirmNewPassword);
        btnSave = view.findViewById(R.id.btnSave);

        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        viewModel.isPasswordChanged.observe(getViewLifecycleOwner(), success -> {
            if (success) {
                Toast.makeText(requireContext(), getString(R.string.success_password_changed), Toast.LENGTH_SHORT).show();
                getActivity().onBackPressed();
            }
        });

        viewModel.errorMessage.observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });

        btnSave.setOnClickListener(v -> {
            String currentPassword = etCurrentPassword.getText().toString().trim();
            String newPassword = etNewPassword.getText().toString().trim();
            String confirmPassword = etConfirmNewPassword.getText().toString().trim();

            if (currentPassword.isEmpty()) {
                tilCurrentPassword.setError("Current password is required");
                return;
            }
            tilCurrentPassword.setError(null);

            if (newPassword.isEmpty()) {
                tilNewPassword.setError("New password is required");
                return;
            }
            tilNewPassword.setError(null);

            if (!newPassword.equals(confirmPassword)) {
                tilConfirmNewPassword.setError("Passwords do not match");
                return;
            }
            tilConfirmNewPassword.setError(null);

            viewModel.changePassword(currentPassword, newPassword, confirmPassword);
        });
    }
}

