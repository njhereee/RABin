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
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.navigation.NavigationView;
import com.rabin.rabinapp.fragments.HistoryFragment;
import com.rabin.rabinapp.fragments.HomeFragment;
import com.rabin.rabinapp.fragments.InputManualFragment;
import com.rabin.rabinapp.fragments.ProfileFragment;
import com.rabin.rabinapp.fragments.HouseTypeFragment;
import com.rabin.rabinapp.utils.SessionManager;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    private SessionManager sessionManager;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle drawerToggle;
    private TextView tvUsername;

    // === TIDAK PERLU LocaleHelper LAGI ===
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }

        // Setup Drawer
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        if (navigationView != null) {
            navigationView.setNavigationItemSelectedListener(this);

            // Setup header
            View headerView = navigationView.getHeaderView(0);
            if (headerView != null) {
                tvUsername = headerView.findViewById(R.id.tvUsername);
                updateHeader();
            }

            // Set menu styling
            navigationView.post(() -> {
                try {
                    android.view.Menu menu = navigationView.getMenu();
                    String fontFamily = "sans-serif-medium";
                    int textColorBlack = getResources().getColor(android.R.color.black, null);

                    for (int i = 0; i < menu.size(); i++) {
                        android.view.MenuItem item = menu.getItem(i);
                        if (item.hasSubMenu()) {
                            android.view.SubMenu subMenu = item.getSubMenu();
                            for (int j = 0; j < subMenu.size(); j++) {
                                applyFontAndColorToMenuItem(subMenu.getItem(j), fontFamily, textColorBlack);
                            }
                        } else {
                            applyFontAndColorToMenuItem(item, fontFamily, textColorBlack);
                        }
                    }

                    android.view.MenuItem logoutItem = menu.findItem(R.id.nav_logout);
                    if (logoutItem != null) {
                        String logoutTitle = logoutItem.getTitle().toString();
                        android.text.SpannableString spannableString = new android.text.SpannableString(logoutTitle);

                        spannableString.setSpan(
                                new android.text.style.TypefaceSpan(fontFamily),
                                0,
                                spannableString.length(),
                                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                        );

                        spannableString.setSpan(
                                new android.text.style.ForegroundColorSpan(getResources().getColor(R.color.logout_red, null)),
                                0,
                                spannableString.length(),
                                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                        );

                        logoutItem.setTitle(spannableString);
                    }
                } catch (Exception e) {
                    android.util.Log.e("MainActivity", "Error setting menu font/color: " + e.getMessage());
                }
            });
        }

        // Setup ActionBarDrawerToggle
        if (drawerLayout != null && toolbar != null) {
            drawerToggle = new ActionBarDrawerToggle(
                    this,
                    drawerLayout,
                    toolbar,
                    R.string.navigation_drawer_open,
                    R.string.navigation_drawer_close
            );

            drawerLayout.addDrawerListener(drawerToggle);

            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setHomeButtonEnabled(true);
            }

            drawerToggle.syncState();
        }

        // Load HomeFragment as default
        if (savedInstanceState == null) {
            replaceFragment(new HomeFragment(), false);
            if (navigationView != null) {
                navigationView.setCheckedItem(R.id.nav_home);
            }
        }
    }

    public void updateHeader() {
        if (tvUsername != null && sessionManager != null) {
            if (sessionManager.isLoggedIn()) {
                String username = sessionManager.getUsername();
                if (username != null && !username.isEmpty()) {
                    tvUsername.setText(getString(R.string.hello, username));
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

        if (itemId == R.id.nav_home) {
            selectedFragment = new HomeFragment();
        } else if (itemId == R.id.nav_input_manual) {
            selectedFragment = new InputManualFragment();
        } else if (itemId == R.id.nav_reference || itemId == R.id.nav_house_type) {
            selectedFragment = new HouseTypeFragment();
        } else if (itemId == R.id.nav_history) {
            selectedFragment = new HistoryFragment();
        } else if (itemId == R.id.nav_location) {
            showLocationDialog();
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        }
        // === nav_language DIHAPUS ===
        else if (itemId == R.id.nav_profile) {
            selectedFragment = new ProfileFragment();
        } else if (itemId == R.id.nav_logout) {
            sessionManager.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }

        if (selectedFragment != null) {
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (currentFragment != null && currentFragment.getClass().equals(selectedFragment.getClass())) {
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }

            int backStackCount = getSupportFragmentManager().getBackStackEntryCount();
            if (backStackCount > 0) {
                getSupportFragmentManager().popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
            }

            replaceFragment(selectedFragment, false);
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return false;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (drawerLayout != null) {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    drawerLayout.openDrawer(GravityCompat.START);
                }
                return true;
            }
        }

        if (drawerToggle != null && drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getSupportFragmentManager().popBackStack();
            } else {
                finish();
            }
        }
    }

    public void replaceFragment(Fragment fragment) {
        replaceFragment(fragment, true);
    }

    public void replaceFragment(Fragment fragment, boolean addToBackStack) {
        if (getSupportFragmentManager().isStateSaved()) {
            return;
        }

        androidx.fragment.app.FragmentTransaction transaction = getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment);

        if (addToBackStack) {
            transaction.addToBackStack(null);
        }

        transaction.commit();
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

        final String finalCurrentLocation = currentLocation;
        String[] locations = {"Jakarta", "Riau"};
        int currentIndex = currentLocation.equals("Jakarta") ? 0 : 1;

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(R.string.select_location)
                .setSingleChoiceItems(locations, currentIndex, (dialog, which) -> {
                    String selectedLocation = locations[which];
                    if (!selectedLocation.equals(finalCurrentLocation)) {
                        sessionManager.setLocation(selectedLocation);

                        androidx.lifecycle.ViewModelProvider viewModelProvider =
                                new androidx.lifecycle.ViewModelProvider(this);
                        com.rabin.rabinapp.viewmodel.ManualInputViewModel viewModel =
                                viewModelProvider.get(com.rabin.rabinapp.viewmodel.ManualInputViewModel.class);
                        viewModel.reloadData();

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

    private void applyFontAndColorToMenuItem(android.view.MenuItem item, String fontFamily, Integer textColor) {
        try {
            String title = item.getTitle().toString();
            if (title == null || title.isEmpty()) {
                return;
            }

            android.text.SpannableString spannableString = new android.text.SpannableString(title);

            spannableString.setSpan(
                    new android.text.style.TypefaceSpan(fontFamily),
                    0,
                    spannableString.length(),
                    android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            if (textColor != null) {
                spannableString.setSpan(
                        new android.text.style.ForegroundColorSpan(textColor),
                        0,
                        spannableString.length(),
                        android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                );
            }

            item.setTitle(spannableString);
        } catch (Exception e) {
            android.util.Log.e("MainActivity", "Error applying font/color to menu item: " + e.getMessage());
        }
    }
}
