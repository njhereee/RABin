package com.rabin.rabinapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.content.Context;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.rabin.rabinapp.utils.LocaleHelper;
import com.rabin.rabinapp.utils.SessionManager;

public class IntroActivity extends AppCompatActivity {
    private static final int SPLASH_DURATION = 2000;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.updateContextResources(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro);

        ImageView logoView = findViewById(R.id.ivLogo);
        
        // Ensure logo is visible
        if (logoView != null) {
            logoView.setVisibility(android.view.View.VISIBLE);
            
            // Fade-in animation
            logoView.setAlpha(0f);
            logoView.animate()
                    .alpha(1f)
                    .setDuration(1200)
                    .start();
        }

        // Navigate after delay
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
