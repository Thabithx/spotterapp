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
import com.example.spotter.activities.PlaceDetailActivity;
import com.example.spotter.adapters.RecommendedPlaceAdapter;
import com.example.spotter.databinding.FragmentFavoritesBinding;
import com.example.spotter.models.Place;
import com.example.spotter.viewmodels.AuthViewModel;
import com.example.spotter.viewmodels.FavoritesViewModel;

public class FavoritesFragment extends Fragment implements RecommendedPlaceAdapter.OnPlaceClickListener {
    private FragmentFavoritesBinding binding;
    private FavoritesViewModel favoritesViewModel;
    private AuthViewModel authViewModel;
    private RecommendedPlaceAdapter favoritesAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFavoritesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        favoritesViewModel = new ViewModelProvider(this).get(FavoritesViewModel.class);
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        setupRecyclerView();
        observeViewModels();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Load favorites list every time screen is visible to get updates
        favoritesViewModel.loadFavorites();
    }

    private void setupRecyclerView() {
        binding.favoritesRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        favoritesAdapter = new RecommendedPlaceAdapter(this);
        binding.favoritesRecyclerView.setAdapter(favoritesAdapter);
    }

    private void observeViewModels() {
        // Sync favorite ids
        authViewModel.getUserProfileLiveData().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                favoritesAdapter.setFavorites(user.getFavorites());
            }
        });

        // Sync favorited full place models
        favoritesViewModel.getFavoritesLiveData().observe(getViewLifecycleOwner(), places -> {
            if (places != null) {
                favoritesAdapter.setPlaces(places);
                if (places.isEmpty()) {
                    binding.emptyFavoritesLayout.setVisibility(View.VISIBLE);
                } else {
                    binding.emptyFavoritesLayout.setVisibility(View.GONE);
                }
            }
        });

        // Loading states
        favoritesViewModel.getLoadingLiveData().observe(getViewLifecycleOwner(), isLoading -> {
            binding.favoritesProgressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        // Error handling
        favoritesViewModel.getErrorLiveData().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Callbacks from Adapter
    @Override
    public void onPlaceClick(Place place) {
        Intent intent = new Intent(getActivity(), PlaceDetailActivity.class);
        intent.putExtra("place", place);
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Place place, boolean isFavorite) {
        // Since we are in FavoritesFragment, clicking favorite means toggling/removing
        favoritesViewModel.removeFavorite(place.getPlaceId());
        Toast.makeText(getContext(), "Removed from favorites", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
