package com.example.spotter.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.example.spotter.databinding.FragmentSearchBinding;
import com.example.spotter.models.Place;
import com.example.spotter.repositories.PlaceRepository;
import com.example.spotter.viewmodels.AuthViewModel;
import com.example.spotter.viewmodels.SearchViewModel;

public class SearchFragment extends Fragment implements RecommendedPlaceAdapter.OnPlaceClickListener {
    private FragmentSearchBinding binding;
    private SearchViewModel searchViewModel;
    private AuthViewModel authViewModel;
    private RecommendedPlaceAdapter searchAdapter;
    private PlaceRepository placeRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        placeRepository = new PlaceRepository();
        searchViewModel = new ViewModelProvider(this).get(SearchViewModel.class);
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        setupRecyclerView();
        setupSearchInput();
        setupSuggestions();
        observeViewModels();
    }

    private void setupSuggestions() {
        java.util.List<String> suggestedCategories = java.util.Arrays.asList("Beaches", "Mountains", "Historic", "Dining");
        com.example.spotter.adapters.CategoryAdapter suggestionsAdapter = new com.example.spotter.adapters.CategoryAdapter(suggestedCategories, category -> {
            binding.searchEditText.setText(category);
            binding.searchEditText.setSelection(category.length());
        });
        binding.suggestionsRecyclerView.setAdapter(suggestionsAdapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        String uid = authViewModel.getCurrentUser() != null ? authViewModel.getCurrentUser().getUid() : null;
        if (uid != null) {
            authViewModel.fetchUserProfile(uid);
        }
    }

    private void setupRecyclerView() {
        binding.searchResultsRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        searchAdapter = new RecommendedPlaceAdapter(this);
        binding.searchResultsRecyclerView.setAdapter(searchAdapter);
    }

    private void setupSearchInput() {
        binding.searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString();
                if (query.trim().isEmpty()) {
                    binding.clearSearchImage.setVisibility(View.GONE);
                    searchAdapter.setPlaces(new java.util.ArrayList<>());
                    binding.emptyStateLayout.setVisibility(View.VISIBLE);
                } else {
                    binding.clearSearchImage.setVisibility(View.VISIBLE);
                    binding.emptyStateLayout.setVisibility(View.GONE);
                    searchViewModel.search(query);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.clearSearchImage.setOnClickListener(v -> {
            binding.searchEditText.setText("");
        });
    }

    private void observeViewModels() {
        // Sync favorite state
        authViewModel.getUserProfileLiveData().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                searchAdapter.setFavorites(user.getFavorites());
            }
        });

        // Sync search results
        searchViewModel.getSearchResultsLiveData().observe(getViewLifecycleOwner(), places -> {
            if (places != null) {
                searchAdapter.setPlaces(places);
                if (places.isEmpty() && !binding.searchEditText.getText().toString().trim().isEmpty()) {
                    binding.emptyStateLayout.setVisibility(View.VISIBLE);
                } else if (!places.isEmpty()) {
                    binding.emptyStateLayout.setVisibility(View.GONE);
                }
            }
        });

        // Loading indicator
        searchViewModel.getLoadingLiveData().observe(getViewLifecycleOwner(), isLoading -> {
            binding.searchProgressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        // Error message
        searchViewModel.getErrorLiveData().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Callbacks from Search Adapter
    @Override
    public void onPlaceClick(Place place) {
        Intent intent = new Intent(getActivity(), PlaceDetailActivity.class);
        intent.putExtra("place", place);
        startActivity(intent);
    }

    @Override
    public void onFavoriteClick(Place place, boolean isFavorite) {
        String uid = authViewModel.getCurrentUser() != null ? authViewModel.getCurrentUser().getUid() : null;
        if (uid == null) return;

        placeRepository.toggleFavorite(uid, place.getPlaceId(), isFavorite, new PlaceRepository.ActionCallback() {
            @Override
            public void onSuccess() {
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
