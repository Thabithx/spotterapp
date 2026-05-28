package com.example.spotter.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.spotter.R;
import com.example.spotter.databinding.ActivityAddPlaceBinding;
import com.example.spotter.models.Place;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class AddPlaceActivity extends AppCompatActivity implements OnMapReadyCallback {

    private ActivityAddPlaceBinding binding;
    private GoogleMap googleMap;
    private Uri selectedImageUri;
    private LatLng selectedLatLng;
    
    private final String[] categories = {"Beaches", "Mountains", "Historic", "Dining", "Adventure", "Hotels"};
    
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddPlaceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Setup Toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }

        // Setup Category Autocomplete Dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        binding.categoryAutocomplete.setAdapter(adapter);

        // Setup Map Fragment
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.addPlaceMap);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        setupImagePicker();
        setupListeners();
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            binding.imagePreview.setImageURI(selectedImageUri);
                        }
                    }
                }
        );
    }

    private void setupListeners() {
        binding.selectImageButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        binding.addPlaceButton.setOnClickListener(v -> attemptAddPlace());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        googleMap.getUiSettings().setZoomControlsEnabled(true);

        // Default camera position: center of the world / average coordinates
        LatLng defaultPos = new LatLng(20.0, 0.0);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultPos, 2));

        // Enable user location dot if granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            googleMap.setMyLocationEnabled(true);
        }

        googleMap.setOnMapClickListener(latLng -> {
            selectedLatLng = latLng;
            googleMap.clear();
            googleMap.addMarker(new MarkerOptions().position(latLng).title("Selected Spot"));
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 12));

            binding.latitudeEditText.setText(String.format(Locale.US, "%.5f", latLng.latitude));
            binding.longitudeEditText.setText(String.format(Locale.US, "%.5f", latLng.longitude));

            // Run geocoding task in background to retrieve City and Country
            performReverseGeocoding(latLng);
        });
    }

    private void performReverseGeocoding(LatLng latLng) {
        Executors.newSingleThreadExecutor().execute(() -> {
            Geocoder geocoder = new Geocoder(AddPlaceActivity.this, Locale.getDefault());
            try {
                List<Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
                if (addresses != null && !addresses.isEmpty()) {
                    Address address = addresses.get(0);
                    
                    // Fallback heuristics for city name
                    String city = address.getLocality();
                    if (city == null) city = address.getSubAdminArea();
                    if (city == null) city = address.getAdminArea();
                    
                    String country = address.getCountryName();

                    final String finalCity = city;
                    final String finalCountry = country;

                    runOnUiThread(() -> {
                        if (finalCity != null && !finalCity.isEmpty()) {
                            binding.cityEditText.setText(finalCity);
                        }
                        if (finalCountry != null && !finalCountry.isEmpty()) {
                            binding.countryEditText.setText(finalCountry);
                        }
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void attemptAddPlace() {
        String name = binding.nameEditText.getText().toString().trim();
        String description = binding.descriptionEditText.getText().toString().trim();
        String category = binding.categoryAutocomplete.getText().toString().trim();
        String city = binding.cityEditText.getText().toString().trim();
        String country = binding.countryEditText.getText().toString().trim();
        String pastedUrl = binding.imageUrlEditText.getText().toString().trim();

        if (name.isEmpty() || description.isEmpty() || category.isEmpty() || city.isEmpty() || country.isEmpty()) {
            Toast.makeText(this, "Please fill in all textual fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedLatLng == null) {
            Toast.makeText(this, "Please tap on the map to pick a location.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedImageUri == null && pastedUrl.isEmpty()) {
            Toast.makeText(this, "Please choose a photo or provide an image URL.", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoadingState(true);

        String placeId = "place_" + System.currentTimeMillis();

        if (selectedImageUri != null) {
            // Upload to Storage
            StorageReference storageRef = FirebaseStorage.getInstance().getReference()
                    .child("place_images/" + placeId + ".jpg");

            storageRef.putFile(selectedImageUri)
                    .addOnSuccessListener(taskSnapshot -> storageRef.getDownloadUrl()
                            .addOnSuccessListener(downloadUri -> savePlaceToFirestore(placeId, name, description, category, city, country, downloadUri.toString()))
                            .addOnFailureListener(this::handleFailure))
                    .addOnFailureListener(this::handleFailure);
        } else {
            // Use direct pasted URL
            savePlaceToFirestore(placeId, name, description, category, city, country, pastedUrl);
        }
    }

    private void savePlaceToFirestore(String placeId, String name, String description, String category,
                                      String city, String country, String imageUrl) {
        
        List<String> imageUrls = new ArrayList<>(Collections.singletonList(imageUrl));
        
        Place place = new Place(
                placeId,
                name,
                description,
                category,
                5.0, // Default rating
                0,   // Initial review count
                imageUrls,
                city,
                country,
                selectedLatLng.latitude,
                selectedLatLng.longitude
        );

        FirebaseFirestore.getInstance().collection("places").document(placeId)
                .set(place)
                .addOnSuccessListener(aVoid -> {
                    setLoadingState(false);
                    Toast.makeText(AddPlaceActivity.this, "Destination added successfully! 🎉", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(this::handleFailure);
    }

    private void handleFailure(Exception e) {
        setLoadingState(false);
        Toast.makeText(this, "Transaction failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
    }

    private void setLoadingState(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.addPlaceButton.setVisibility(isLoading ? View.GONE : View.VISIBLE);
        binding.nameEditText.setEnabled(!isLoading);
        binding.descriptionEditText.setEnabled(!isLoading);
        binding.categoryAutocomplete.setEnabled(!isLoading);
        binding.cityEditText.setEnabled(!isLoading);
        binding.countryEditText.setEnabled(!isLoading);
        binding.selectImageButton.setEnabled(!isLoading);
        binding.imageUrlEditText.setEnabled(!isLoading);
    }
}
