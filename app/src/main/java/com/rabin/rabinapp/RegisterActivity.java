package com.rabin.rabinapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.rabin.rabinapp.utils.LocaleHelper;
import com.rabin.rabinapp.viewmodel.AuthViewModel;
import android.content.Context;

public class RegisterActivity extends AppCompatActivity {
    private TextInputLayout tilEmail, tilUsername, tilPassword, tilConfirmPassword;
    private TextInputEditText etEmail, etUsername, etPassword, etConfirmPassword;
    private MaterialButton btnRegister;
    private AuthViewModel viewModel;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.updateContextResources(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initViews();
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        observeViewModel();

        btnRegister.setOnClickListener(v -> attemptRegister());
        findViewById(R.id.tvLoginLink).setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void initViews() {
        tilEmail = findViewById(R.id.tilEmail);
        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        etEmail = findViewById(R.id.etEmail);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
    }

    private void observeViewModel() {
        viewModel.isRegisterSuccess.observe(this, success -> {
            if (success) {
                Toast.makeText(this, getString(R.string.success_registered), Toast.LENGTH_SHORT).show();
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                finish();
            }
        });

        viewModel.errorMessage.observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void attemptRegister() {
        String email = etEmail.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.error_email_required));
            return;
        }
        tilEmail.setError(null);

        if (username.isEmpty()) {
            tilUsername.setError("Username is required");
            return;
        }
        tilUsername.setError(null);

        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.error_password_required));
            return;
        }
        tilPassword.setError(null);

        if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
            return;
        }
        tilConfirmPassword.setError(null);

        viewModel.register(email, username, password, confirmPassword);
    }
}

