package com.example.spotter.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bumptech.glide.Glide;
import com.example.spotter.MainActivity;
import com.example.spotter.R;
import com.example.spotter.activities.PlaceDetailActivity;
import com.example.spotter.adapters.CategoryAdapter;
import com.example.spotter.adapters.FeaturedPlaceAdapter;
import com.example.spotter.adapters.RecommendedPlaceAdapter;
import com.example.spotter.databinding.FragmentHomeBinding;
import com.example.spotter.models.Place;
import com.example.spotter.repositories.PlaceRepository;
import com.example.spotter.viewmodels.AuthViewModel;
import com.example.spotter.viewmodels.HomeViewModel;

public class HomeFragment extends Fragment implements FeaturedPlaceAdapter.OnPlaceClickListener, RecommendedPlaceAdapter.OnPlaceClickListener {
    private FragmentHomeBinding binding;
    private HomeViewModel homeViewModel;
    private AuthViewModel authViewModel;

    private CategoryAdapter categoryAdapter;
    private FeaturedPlaceAdapter featuredAdapter;
    private RecommendedPlaceAdapter recommendedAdapter;
    private PlaceRepository placeRepository; // Directly handle quick favorite toggling

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        placeRepository = new PlaceRepository();
        homeViewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        setupRecyclerViews();
        observeViewModels();
        setupHeaderActions();

        homeViewModel.loadHomeData();
    }

    private void setupHeaderActions() {
        binding.searchBarCard.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchToTab(R.id.nav_search);
            }
        });
        binding.avatarCard.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchToTab(R.id.nav_profile);
            }
        });
        binding.addPlaceFab.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), com.example.spotter.activities.AddPlaceActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Sync favorite changes that might have occurred in Details activity
        String uid = authViewModel.getCurrentUser() != null ? authViewModel.getCurrentUser().getUid() : null;
        if (uid != null) {
            authViewModel.fetchUserProfile(uid);
        }
    }

    private void setupRecyclerViews() {
        // Categories
        binding.categoriesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        
        // Featured
        binding.featuredRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        featuredAdapter = new FeaturedPlaceAdapter(this);
        binding.featuredRecyclerView.setAdapter(featuredAdapter);

        // Recommended
        binding.recommendedRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        recommendedAdapter = new RecommendedPlaceAdapter(this);
        binding.recommendedRecyclerView.setAdapter(recommendedAdapter);
    }

    private void observeViewModels() {
        // User profile and greetings
        authViewModel.getUserProfileLiveData().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                binding.greetingText.setText("Hello, " + user.getName().split(" ")[0] + "!");
                featuredAdapter.setFavorites(user.getFavorites());
                recommendedAdapter.setFavorites(user.getFavorites());
                
                if (user.getProfileImage() != null && !user.getProfileImage().isEmpty()) {
                    binding.avatarImageView.setPadding(0, 0, 0, 0);
                    Glide.with(this)
                            .load(user.getProfileImage())
                            .placeholder(android.R.drawable.ic_menu_myplaces)
                            .error(android.R.drawable.ic_menu_myplaces)
                            .into(binding.avatarImageView);
                } else {
                    binding.avatarImageView.setImageResource(android.R.drawable.ic_menu_myplaces);
                    binding.avatarImageView.setPadding(8, 8, 8, 8);
                }
            }
        });

        // Categories List
        homeViewModel.getCategoriesLiveData().observe(getViewLifecycleOwner(), categories -> {
            categoryAdapter = new CategoryAdapter(categories, category -> {
                if (category.equals("All")) {
                    homeViewModel.loadHomeData();
                } else {
                    homeViewModel.filterByCategory(category);
                }
            });
            binding.categoriesRecyclerView.setAdapter(categoryAdapter);
        });

        // Featured Places list
        homeViewModel.getFeaturedPlacesLiveData().observe(getViewLifecycleOwner(), featured -> {
            if (featured != null) {
                featuredAdapter.setPlaces(featured);
            }
        });

        // Recommended / Feed Places list
        homeViewModel.getRecommendedPlacesLiveData().observe(getViewLifecycleOwner(), recommended -> {
            if (recommended != null) {
                recommendedAdapter.setPlaces(recommended);
            }
        });

        // Loading states
        homeViewModel.getLoadingLiveData().observe(getViewLifecycleOwner(), isLoading -> {
            binding.homeProgressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        // Errors
        homeViewModel.getErrorLiveData().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Callbacks from Adapters
    @Override
    public void onPlaceClick(Place place) {
        Intent intent = new Intent(getActivity(), PlaceDetailActivity.class);
        intent.putExtra("place", place);
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Place place, boolean isFavorite) {
        String uid = authViewModel.getCurrentUser() != null ? authViewModel.getCurrentUser().getUid() : null;
        if (uid == null) {
            Toast.makeText(getContext(), "Please login to favorite places", Toast.LENGTH_SHORT).show();
            return;
        }

        placeRepository.toggleFavorite(uid, place.getPlaceId(), isFavorite, new PlaceRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                // Refresh local user profile favoriting list
                authViewModel.fetchUserProfile(uid);
                Toast.makeText(getContext(), isFavorite ? "Added to favorites" : "Removed from favorites", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(getContext(), "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
