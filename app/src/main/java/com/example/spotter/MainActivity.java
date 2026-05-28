package com.example.spotter;

import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import com.example.spotter.databinding.ActivityMainBinding;
import com.example.spotter.fragments.FavoritesFragment;
import com.example.spotter.fragments.HomeFragment;
import com.example.spotter.fragments.ProfileFragment;
import com.example.spotter.fragments.SearchFragment;
import com.example.spotter.utils.FirestoreSeeder;
import com.example.spotter.viewmodels.AuthViewModel;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private AuthViewModel authViewModel;

    private final Fragment homeFragment = new HomeFragment();
    private final Fragment searchFragment = new SearchFragment();
    private final Fragment mapFragment = new com.example.spotter.fragments.MapFragment();
    private final Fragment favoritesFragment = new FavoritesFragment();
    private final Fragment profileFragment = new ProfileFragment();
    private final FragmentManager fragmentManager = getSupportFragmentManager();
    private Fragment activeFragment = homeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Fetch profile detail on startup to have it cached in ViewModel (names, profile images, favorites list)
        if (authViewModel.getCurrentUser() != null) {
            authViewModel.fetchUserProfile(authViewModel.getCurrentUser().getUid());
        }

        // One-time Firestore seed — populates sample travel data on first launch
        SharedPreferences prefs = getSharedPreferences("spotter_prefs", MODE_PRIVATE);
        if (!prefs.getBoolean("data_seeded", false)) {
            FirestoreSeeder.seed();
            prefs.edit().putBoolean("data_seeded", true).apply();
        }

        setupFragments();
        setupNavigation();
    }

    private void setupFragments() {
        // Add all fragments to fragment manager, hide all except Home
        fragmentManager.beginTransaction().add(R.id.fragmentContainer, profileFragment, "4").hide(profileFragment).commit();
        fragmentManager.beginTransaction().add(R.id.fragmentContainer, favoritesFragment, "3").hide(favoritesFragment).commit();
        fragmentManager.beginTransaction().add(R.id.fragmentContainer, mapFragment, "5").hide(mapFragment).commit();
        fragmentManager.beginTransaction().add(R.id.fragmentContainer, searchFragment, "2").hide(searchFragment).commit();
        fragmentManager.beginTransaction().add(R.id.fragmentContainer, homeFragment, "1").commit();
    }

    private void setupNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                fragmentManager.beginTransaction().hide(activeFragment).show(homeFragment).commit();
                activeFragment = homeFragment;
                return true;
            } else if (itemId == R.id.nav_search) {
                fragmentManager.beginTransaction().hide(activeFragment).show(searchFragment).commit();
                activeFragment = searchFragment;
                return true;
            } else if (itemId == R.id.nav_map) {
                fragmentManager.beginTransaction().hide(activeFragment).show(mapFragment).commit();
                activeFragment = mapFragment;
                return true;
            } else if (itemId == R.id.nav_favorites) {
                fragmentManager.beginTransaction().hide(activeFragment).show(favoritesFragment).commit();
                activeFragment = favoritesFragment;
                return true;
            } else if (itemId == R.id.nav_profile) {
                fragmentManager.beginTransaction().hide(activeFragment).show(profileFragment).commit();
                activeFragment = profileFragment;
                return true;
            }
            return false;
        });
    }

    public void switchToTab(int itemId) {
        binding.bottomNavigation.setSelectedItemId(itemId);
    }
}