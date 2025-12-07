package com.rabin.rabinapp;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.rabin.rabinapp.utils.LocaleHelper;
import com.rabin.rabinapp.utils.SessionManager;
import com.rabin.rabinapp.viewmodel.AuthViewModel;

public class LoginActivity extends AppCompatActivity {
    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private AuthViewModel viewModel;
    private SessionManager sessionManager;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.updateContextResources(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        initViews();
        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        observeViewModel();

        btnLogin.setOnClickListener(v -> attemptLogin());
        findViewById(R.id.tvRegisterLink).setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void initViews() {
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
    }

    private void observeViewModel() {
        viewModel.isLoginSuccess.observe(this, success -> {
            if (success) {
                viewModel.loggedInUser.observe(this, user -> {
                    if (user != null) {
                        sessionManager.saveUserSession(user.getId(), user.getEmail(), user.getUsername());
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    }
                });
            }
        });

        viewModel.errorMessage.observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.error_email_required));
            return;
        }
        tilEmail.setError(null);

        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.error_password_required));
            return;
        }
        tilPassword.setError(null);

        viewModel.login(email, password);
    }
}

