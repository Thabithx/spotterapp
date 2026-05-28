package com.example.spotter.fragments;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spotter.R;
import com.example.spotter.activities.AddPlaceActivity;
import com.example.spotter.activities.PlaceDetailActivity;
import com.example.spotter.adapters.FeaturedPlaceAdapter;
import com.example.spotter.databinding.FragmentMapBinding;
import com.example.spotter.models.Place;
import com.example.spotter.repositories.PlaceRepository;
import com.example.spotter.viewmodels.AuthViewModel;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MapFragment extends Fragment implements OnMapReadyCallback {

    private FragmentMapBinding binding;
    private GoogleMap googleMap;
    private FeaturedPlaceAdapter adapter;
    private PlaceRepository placeRepository;
    private AuthViewModel authViewModel;
    
    private final List<Place> placeList = new ArrayList<>();
    private final Map<String, Marker> markerMap = new HashMap<>();
    private final Map<Marker, Integer> markerIndexMap = new HashMap<>();
    private boolean isMapReady = false;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMapBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        placeRepository = new PlaceRepository();
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        // Initialize Map
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        setupRecyclerView();
        setupListeners();
        observeAuth();
    }

    private void setupRecyclerView() {
        adapter = new FeaturedPlaceAdapter(new FeaturedPlaceAdapter.OnPlaceClickListener() {
            @Override
            public void onPlaceClick(Place place) {
                Intent intent = new Intent(getActivity(), PlaceDetailActivity.class);
                intent.putExtra("place", place);
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Place place, boolean isFavorite) {
                if (authViewModel.getCurrentUser() == null) {
                    Toast.makeText(getContext(), "Please log in to save places.", Toast.LENGTH_SHORT).show();
                    return;
                }
                placeRepository.toggleFavorite(authViewModel.getCurrentUser().getUid(), place.getPlaceId(), isFavorite, new PlaceRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        // Refresh profile to sync favorite status
                        authViewModel.fetchUserProfile(authViewModel.getCurrentUser().getUid());
                    }

                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(getContext(), "Error saving place: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        binding.placesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.placesRecyclerView.setAdapter(adapter);

        // Add SnapHelper to snap place cards like a carousel
        PagerSnapHelper snapHelper = new PagerSnapHelper();
        snapHelper.attachToRecyclerView(binding.placesRecyclerView);

        binding.placesRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    View centerView = snapHelper.findSnapView(recyclerView.getLayoutManager());
                    if (centerView != null && googleMap != null) {
                        int pos = recyclerView.getLayoutManager().getPosition(centerView);
                        if (pos >= 0 && pos < placeList.size()) {
                            Place place = placeList.get(pos);
                            LatLng latLng = new LatLng(place.getLatitude(), place.getLongitude());
                            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 13));
                            
                            // Highlight corresponding marker
                            Marker marker = markerMap.get(place.getPlaceId());
                            if (marker != null) {
                                marker.showInfoWindow();
                            }
                        }
                    }
                }
            }
        });
    }

    private void setupListeners() {
        binding.addPlaceFab.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddPlaceActivity.class);
            startActivity(intent);
        });
    }

    private void observeAuth() {
        authViewModel.getUserProfileLiveData().observe(getViewLifecycleOwner(), user -> {
            if (user != null && adapter != null) {
                adapter.setFavorites(user.getFavorites());
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        isMapReady = true;
        
        // Customise map UI settings
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setMapToolbarEnabled(false);

        // Marker click listener
        googleMap.setOnMarkerClickListener(marker -> {
            Integer index = markerIndexMap.get(marker);
            if (index != null && index >= 0 && index < placeList.size()) {
                binding.placesRecyclerView.smoothScrollToPosition(index);
                marker.showInfoWindow();
            }
            return false;
        });

        checkLocationPermission();
        loadPlacesOnMap();
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            if (googleMap != null) {
                googleMap.setMyLocationEnabled(true);
            }
        } else {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    if (googleMap != null) {
                        googleMap.setMyLocationEnabled(true);
                    }
                }
            }
        }
    }

    private void loadPlacesOnMap() {
        if (!isMapReady) return;

        // Fetch places real-time from repository
        placeRepository.getPlaces("All", new PlaceRepository.PlaceListCallback() {
            @Override
            public void onSuccess(List<Place> places) {
                if (places == null || places.isEmpty()) {
                    binding.placesRecyclerView.setVisibility(View.GONE);
                    return;
                }

                binding.placesRecyclerView.setVisibility(View.VISIBLE);
                placeList.clear();
                placeList.addAll(places);
                adapter.setPlaces(placeList);

                googleMap.clear();
                markerMap.clear();
                markerIndexMap.clear();

                LatLngBounds.Builder builder = new LatLngBounds.Builder();
                boolean hasPoints = false;

                for (int i = 0; i < placeList.size(); i++) {
                    Place p = placeList.get(i);
                    LatLng pos = new LatLng(p.getLatitude(), p.getLongitude());
                    
                    Marker marker = googleMap.addMarker(new MarkerOptions()
                            .position(pos)
                            .title(p.getName())
                            .snippet(p.getCity() + ", " + p.getCountry())
                            .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));

                    if (marker != null) {
                        markerMap.put(p.getPlaceId(), marker);
                        markerIndexMap.put(marker, i);
                        builder.include(pos);
                        hasPoints = true;
                    }
                }

                // Center camera to encompass all markers on first load
                if (hasPoints && isAdded() && getContext() != null) {
                    LatLngBounds bounds = builder.build();
                    googleMap.setOnMapLoadedCallback(() -> {
                        try {
                            googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 120));
                        } catch (Exception e) {
                            // Fallback in case bounds cannot be computed or layout dimensions are 0
                            if (!placeList.isEmpty()) {
                                Place fp = placeList.get(0);
                                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(fp.getLatitude(), fp.getLongitude()), 10));
                            }
                        }
                    });
                }
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(getContext(), "Failed to load places on map: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh markers and favorite state when fragment becomes visible
        loadPlacesOnMap();
        if (authViewModel.getCurrentUser() != null) {
            authViewModel.fetchUserProfile(authViewModel.getCurrentUser().getUid());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
