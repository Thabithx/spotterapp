package com.example.spotter.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bumptech.glide.Glide;
import com.example.spotter.R;
import com.example.spotter.adapters.ImagePagerAdapter;
import com.example.spotter.adapters.ReviewAdapter;
import com.example.spotter.databinding.ActivityPlaceDetailBinding;
import com.example.spotter.models.Place;
import com.example.spotter.models.User;
import com.example.spotter.viewmodels.AuthViewModel;
import com.example.spotter.viewmodels.PlaceDetailViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.tabs.TabLayoutMediator;

// Review bottom sheet imports
import android.widget.RatingBar;
import android.widget.TextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class PlaceDetailActivity extends AppCompatActivity {

    private ActivityPlaceDetailBinding binding;
    private PlaceDetailViewModel viewModel;
    private AuthViewModel authViewModel;
    private ImagePagerAdapter imagePagerAdapter;
    private ReviewAdapter reviewAdapter;
    private com.example.spotter.adapters.FeaturedPlaceAdapter similarPlacesAdapter;

    private Place place;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPlaceDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Get Place passed from previous screen
        place = (Place) getIntent().getSerializableExtra("place");
        if (place == null) {
            Toast.makeText(this, "Error loading place details.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(PlaceDetailViewModel.class);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        setupToolbar();
        setupImageCarousel();
        setupReviewsList();
        setupSimilarPlacesList();
        populatePlaceInfo();
        setupClickListeners();
        observeViewModels();

        // Load reviews from Firestore
        viewModel.loadReviews(place.getPlaceId());

        // Load current user profile to determine initial favorite state
        if (authViewModel.getCurrentUser() != null) {
            authViewModel.fetchUserProfile(authViewModel.getCurrentUser().getUid());
        }
        // Load similar places from Firestore
        viewModel.loadSimilarPlaces(place.getCategory(), place.getPlaceId());
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupImageCarousel() {
        imagePagerAdapter = new ImagePagerAdapter();
        binding.imagePager.setAdapter(imagePagerAdapter);

        if (place.getImageUrls() != null && !place.getImageUrls().isEmpty()) {
            imagePagerAdapter.setImageUrls(place.getImageUrls());

            // Connect TabLayout dots to ViewPager2
            new TabLayoutMediator(binding.dotIndicator, binding.imagePager,
                    (tab, position) -> { /* no text on dots */ }
            ).attach();

            // Only show dot indicators for multiple images
            binding.dotIndicator.setVisibility(
                    place.getImageUrls().size() > 1 ? View.VISIBLE : View.GONE);
        } else {
            // Show placeholder
            imagePagerAdapter.setImageUrls(null);
            binding.dotIndicator.setVisibility(View.GONE);
        }
    }

    private void setupReviewsList() {
        reviewAdapter = new ReviewAdapter();
        binding.reviewsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.reviewsRecyclerView.setAdapter(reviewAdapter);
        binding.reviewsRecyclerView.setNestedScrollingEnabled(false);
    }
 
    private void setupSimilarPlacesList() {
        similarPlacesAdapter = new com.example.spotter.adapters.FeaturedPlaceAdapter(new com.example.spotter.adapters.FeaturedPlaceAdapter.OnPlaceClickListener() {
            @Override
            public void onPlaceClick(Place clickedPlace) {
                Intent intent = new Intent(PlaceDetailActivity.this, PlaceDetailActivity.class);
                intent.putExtra("place", clickedPlace);
                startActivity(intent);
            }
 
            @Override
            public void onFavoriteClick(Place clickedPlace, boolean isFav) {
                if (authViewModel.getCurrentUser() == null) {
                    Toast.makeText(PlaceDetailActivity.this, "Please log in to save places.", Toast.LENGTH_SHORT).show();
                    return;
                }
                viewModel.toggleFavorite(clickedPlace.getPlaceId(), isFav);
            }
        });
        binding.similarPlacesRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        binding.similarPlacesRecyclerView.setAdapter(similarPlacesAdapter);
    }

    private void populatePlaceInfo() {
        binding.placeName.setText(place.getName());
        binding.placeLocation.setText(place.getCity() + ", " + place.getCountry());
        binding.placeRating.setText(String.format("%.1f", place.getRating()));
        binding.placeReviewsCount.setText("(" + place.getReviewCount() + " reviews)");
        binding.placeDescription.setText(
                place.getDescription() != null && !place.getDescription().isEmpty()
                        ? place.getDescription()
                        : "No description available for this location.");
        binding.placeCategoryBadge.setText(
                place.getCategory() != null ? place.getCategory().toUpperCase() : "");

        // Collapsing toolbar title (shows when collapsed)
        binding.collapsingToolbar.setTitle(place.getName());

        // Fetch Weather details
        String apiKey = getString(R.string.openweather_api_key);
        com.example.spotter.utils.WeatherService.getWeather(
                place.getLatitude(),
                place.getLongitude(),
                place.getCategory(),
                apiKey,
                new com.example.spotter.utils.WeatherService.WeatherCallback() {
                    @Override
                    public void onSuccess(com.example.spotter.utils.WeatherService.WeatherInfo weatherInfo) {
                        if (isDestroyed() || isFinishing()) return;
                        binding.weatherTempText.setText(String.format(java.util.Locale.US, "%.0f°C", weatherInfo.getTemperature()));
                        binding.weatherConditionText.setText(weatherInfo.getCondition());
                        binding.weatherHumidityText.setText(String.format(java.util.Locale.US, "Humidity: %d%%", weatherInfo.getHumidity()));
                        binding.weatherWindText.setText(String.format(java.util.Locale.US, "Wind: %.1f km/h", weatherInfo.getWindSpeed()));
                        binding.weatherIcon.setImageResource(weatherInfo.getIconResId());
                    }

                    @Override
                    public void onFailure(Exception e) {
                        // Handled by mock fallback inside WeatherService
                    }
                }
        );
    }

    private void setupClickListeners() {
        // Write review
        binding.writeReviewButton.setOnClickListener(v -> showWriteReviewSheet());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.place_detail_menu, menu);
        MenuItem favoriteItem = menu.findItem(R.id.action_favorite);
        if (favoriteItem != null) {
            favoriteItem.setIcon(isFavorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_share) {
            sharePlace();
            return true;
        } else if (id == R.id.action_favorite) {
            toggleFavorite();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void sharePlace() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Check out " + place.getName() + " on Spotter!");
        shareIntent.putExtra(Intent.EXTRA_TEXT,
                "I found an amazing place on Spotter!\n\n" +
                place.getName() + " — " + place.getCity() + ", " + place.getCountry() +
                "\n⭐ Rated " + place.getRating() + "/5.0");
        startActivity(Intent.createChooser(shareIntent, "Share via"));
    }

    private void toggleFavorite() {
        if (authViewModel.getCurrentUser() == null) {
            Toast.makeText(this, "Please log in to save places.", Toast.LENGTH_SHORT).show();
            return;
        }
        isFavorite = !isFavorite;
        invalidateOptionsMenu();
        viewModel.toggleFavorite(place.getPlaceId(), isFavorite);
    }

    private void observeViewModels() {
        // Reviews list
        viewModel.getReviewsLiveData().observe(this, reviews -> {
            if (reviews != null) {
                reviewAdapter.setReviews(reviews);
                binding.emptyReviewsText.setVisibility(reviews.isEmpty() ? View.VISIBLE : View.GONE);
                binding.reviewsHeaderTitle.setText("User Reviews (" + reviews.size() + ")");
                
                // Update review count and rating in the header view dynamically!
                if (place != null) {
                    binding.placeReviewsCount.setText("(" + reviews.size() + " reviews)");
                    if (reviews.size() > 0) {
                        double totalRating = 0;
                        for (com.example.spotter.models.Review r : reviews) {
                            totalRating += r.getRating();
                        }
                        double avg = totalRating / reviews.size();
                        binding.placeRating.setText(String.format("%.1f", avg));
                    }
                }
            }
        });

        // Loading state
        viewModel.getLoadingLiveData().observe(this, isLoading -> {
            // No dedicated progress bar in detail layout, use toolbar alpha as subtle cue
        });

        // Error messages
        viewModel.getErrorLiveData().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        // Review submitted confirmation
        viewModel.getReviewSubmittedLiveData().observe(this, submitted -> {
            if (submitted != null && submitted) {
                Toast.makeText(this, "Review submitted successfully!", Toast.LENGTH_SHORT).show();
            }
        });

        // Favorite toggled confirmation
        viewModel.getFavoriteToggledLiveData().observe(this, favState -> {
            if (favState != null) {
                isFavorite = favState;
                invalidateOptionsMenu();
                String msg = favState ? "Added to favorites ❤️" : "Removed from favorites";
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                if (authViewModel.getCurrentUser() != null) {
                    authViewModel.fetchUserProfile(authViewModel.getCurrentUser().getUid());
                }
            }
        });

        // Similar places observer
        viewModel.getSimilarPlacesLiveData().observe(this, places -> {
            if (places != null) {
                similarPlacesAdapter.setPlaces(places);
                boolean show = !places.isEmpty();
                binding.similarPlacesDivider.setVisibility(show ? View.VISIBLE : View.GONE);
                binding.similarPlacesHeaderTitle.setVisibility(show ? View.VISIBLE : View.GONE);
                binding.similarPlacesRecyclerView.setVisibility(show ? View.VISIBLE : View.GONE);
            }
        });

        // Sync user profile to set initial favorite state
        authViewModel.getUserProfileLiveData().observe(this, user -> {
            if (user != null && place != null) {
                isFavorite = user.getFavorites() != null
                        && user.getFavorites().contains(place.getPlaceId());
                invalidateOptionsMenu();
                if (similarPlacesAdapter != null) {
                    similarPlacesAdapter.setFavorites(user.getFavorites());
                }
            }
        });
    }

    private void showWriteReviewSheet() {
        if (authViewModel.getCurrentUser() == null) {
            Toast.makeText(this, "Please log in to write a review.", Toast.LENGTH_SHORT).show();
            return;
        }

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_write_review, null);
        dialog.setContentView(sheetView);

        RatingBar ratingBar = sheetView.findViewById(R.id.ratingBar);
        TextView ratingValueText = sheetView.findViewById(R.id.ratingValueText);
        TextInputEditText reviewEditText = sheetView.findViewById(R.id.reviewEditText);
        TextInputLayout reviewTextInputLayout = sheetView.findViewById(R.id.reviewTextInputLayout);

        // Update rating display as user drags
        ratingBar.setOnRatingBarChangeListener((bar, rating, fromUser) ->
                ratingValueText.setText(String.format("%.1f", rating)));

        sheetView.findViewById(R.id.cancelReviewButton).setOnClickListener(v -> dialog.dismiss());

        sheetView.findViewById(R.id.submitReviewButton).setOnClickListener(v -> {
            String text = reviewEditText.getText() != null
                    ? reviewEditText.getText().toString().trim() : "";
            if (text.isEmpty()) {
                reviewTextInputLayout.setError("Please write something about your experience.");
                return;
            }
            if (ratingBar.getRating() == 0) {
                Toast.makeText(this, "Please give a star rating.", Toast.LENGTH_SHORT).show();
                return;
            }
            reviewTextInputLayout.setError(null);
            dialog.dismiss();
            viewModel.submitReview(place.getPlaceId(), ratingBar.getRating(), text);
        });

        dialog.show();
    }
}
