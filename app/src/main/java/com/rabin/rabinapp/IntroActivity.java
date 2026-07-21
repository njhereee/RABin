package com.rabin.rabinapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.content.Context;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.rabin.rabinapp.utils.SessionManager;

public class IntroActivity extends AppCompatActivity {
    private static final int SPLASH_DURATION = 2000;

    @Override
    protected void attachBaseContext(Context base) {
        // Tidak perlu LocaleHelper lagi
        super.attachBaseContext(base);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro);

        ImageView logoView = findViewById(R.id.ivLogo);

        if (logoView != null) {
            logoView.setVisibility(android.view.View.VISIBLE);
            logoView.setAlpha(0f);
            logoView.animate()
                    .alpha(1f)
                    .setDuration(1200)
                    .start();
        }

        new Handler().postDelayed(() -> {
            SessionManager sessionManager = new SessionManager(this);
            Intent intent;
            if (sessionManager.isLoggedIn()) {
                intent = new Intent(IntroActivity.this, MainActivity.class);
            } else {
                intent = new Intent(IntroActivity.this, LoginActivity.class);
            }
            startActivity(intent);
            finish();
        }, SPLASH_DURATION);
    }
}
