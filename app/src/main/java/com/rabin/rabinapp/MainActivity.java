package com.rabin.rabinapp;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import com.google.android.material.navigation.NavigationView;
import com.rabin.rabinapp.fragments.HistoryFragment;
import com.rabin.rabinapp.fragments.InputManualFragment;
import com.rabin.rabinapp.fragments.LanguageFragment;
import com.rabin.rabinapp.fragments.ProfileFragment;
import com.rabin.rabinapp.fragments.ReferenceFragment;
import com.rabin.rabinapp.utils.LocaleHelper;
import com.rabin.rabinapp.utils.SessionManager;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    private SessionManager sessionManager;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle drawerToggle;
    private TextView tvUsername;

    @Override
    protected void attachBaseContext(Context base) {
        android.util.Log.d("MainActivity", "attachBaseContext - Current language: " + LocaleHelper.getLanguage(base));
        super.attachBaseContext(LocaleHelper.updateContextResources(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        android.util.Log.e("MainActivity", "========================================");
        android.util.Log.e("MainActivity", "MainActivity onCreate STARTED");
        android.util.Log.e("MainActivity", "========================================");
        android.util.Log.d("MainActivity", "onCreate - Current language: " + LocaleHelper.getLanguage(this));
        setContentView(R.layout.activity_main);
        android.util.Log.d("MainActivity", "setContentView completed");

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Setup Toolbar - we'll use the default ActionBar
        // No need to create toolbar, ActionBar is already available

        // Setup Drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        
        if (navigationView != null) {
            navigationView.setNavigationItemSelectedListener(this);
            
            // Setup header
            View headerView = navigationView.getHeaderView(0);
            if (headerView != null) {
                tvUsername = headerView.findViewById(R.id.tvUsername);
                updateHeader();
            }
        }

        // Setup ActionBarDrawerToggle
        drawerToggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        // Enable home button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }

        // Load default fragment
        if (savedInstanceState == null) {
            android.util.Log.d("MainActivity", "Loading InputManualFragment...");
            replaceFragment(new InputManualFragment());
            android.util.Log.d("MainActivity", "InputManualFragment loaded");
            // Set default selected item
            if (navigationView != null) {
                navigationView.setCheckedItem(R.id.nav_input_manual);
            }
        }
    }

    private void updateHeader() {
        if (tvUsername != null && sessionManager != null) {
            if (sessionManager.isLoggedIn()) {
                String username = sessionManager.getUsername();
                if (username != null && !username.isEmpty()) {
                    tvUsername.setText("Halo, " + username);
                } else {
                    tvUsername.setText(getString(R.string.not_logged));
                }
            } else {
                tvUsername.setText(getString(R.string.not_logged));
            }
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        Fragment selectedFragment = null;

        if (itemId == R.id.nav_input_manual) {
            selectedFragment = new InputManualFragment();
        } else if (itemId == R.id.nav_reference) {
            selectedFragment = new ReferenceFragment();
        } else if (itemId == R.id.nav_history) {
            selectedFragment = new HistoryFragment();
        } else if (itemId == R.id.nav_location) {
            showLocationDialog();
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        } else if (itemId == R.id.nav_profile) {
            selectedFragment = new ProfileFragment();
        } else if (itemId == R.id.nav_language) {
            selectedFragment = new LanguageFragment();
        } else if (itemId == R.id.nav_logout) {
            // Handle logout
            sessionManager.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }

        if (selectedFragment != null) {
            replaceFragment(selectedFragment);
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return false;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    public void replaceFragment(Fragment fragment) {
        if (getSupportFragmentManager().isStateSaved()) {
            return;
        }
        
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateHeader();
    }

    private void showLocationDialog() {
        String currentLocation = sessionManager.getLocation();
        if (currentLocation == null || currentLocation.isEmpty()) {
            currentLocation = "Jakarta";
        }

        // Create final copy for lambda expression
        final String finalCurrentLocation = currentLocation;

        String[] locations = {"Jakarta", "Riau"};
        int currentIndex = currentLocation.equals("Jakarta") ? 0 : 1;

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(R.string.select_location)
                .setSingleChoiceItems(locations, currentIndex, (dialog, which) -> {
                    String selectedLocation = locations[which];
                    if (!selectedLocation.equals(finalCurrentLocation)) {
                        // Update location in SessionManager
                        sessionManager.setLocation(selectedLocation);
                        android.util.Log.d("MainActivity", "Location changed to: " + selectedLocation);

                        // Reload data in ViewModel
                        androidx.lifecycle.ViewModelProvider viewModelProvider = 
                            new androidx.lifecycle.ViewModelProvider(this);
                        com.rabin.rabinapp.viewmodel.ManualInputViewModel viewModel = 
                            viewModelProvider.get(com.rabin.rabinapp.viewmodel.ManualInputViewModel.class);
                        viewModel.reloadData();

                        // Show toast
                        android.widget.Toast.makeText(
                            this,
                            getString(R.string.current_location, selectedLocation),
                            android.widget.Toast.LENGTH_SHORT
                        ).show();
                    }
                    dialog.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
