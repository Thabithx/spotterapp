package com.example.spotter.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.spotter.models.Place;
import com.example.spotter.models.Review;
import com.example.spotter.repositories.AuthRepository;
import com.example.spotter.repositories.PlaceRepository;

import java.util.List;

public class PlaceDetailViewModel extends AndroidViewModel {

    private final PlaceRepository placeRepository;
    private final AuthRepository authRepository;

    private final MutableLiveData<List<Review>> reviewsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> reviewSubmittedLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> favoriteToggledLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Place>> similarPlacesLiveData = new MutableLiveData<>();

    public PlaceDetailViewModel(@NonNull Application application) {
        super(application);
        placeRepository = new PlaceRepository();
        authRepository = new AuthRepository();
    }

    public LiveData<List<Review>> getReviewsLiveData() { return reviewsLiveData; }
    public LiveData<Boolean> getLoadingLiveData() { return loadingLiveData; }
    public LiveData<String> getErrorLiveData() { return errorLiveData; }
    public LiveData<Boolean> getReviewSubmittedLiveData() { return reviewSubmittedLiveData; }
    public LiveData<Boolean> getFavoriteToggledLiveData() { return favoriteToggledLiveData; }
    public LiveData<List<Place>> getSimilarPlacesLiveData() { return similarPlacesLiveData; }

    public void loadReviews(String placeId) {
        loadingLiveData.setValue(true);
        placeRepository.getPlaceReviews(placeId, new PlaceRepository.ReviewListCallback() {
            @Override
            public void onSuccess(List<Review> reviews) {
                reviewsLiveData.setValue(reviews);
                loadingLiveData.setValue(false);
            }

            @Override
            public void onFailure(Exception e) {
                errorLiveData.setValue(e.getMessage());
                loadingLiveData.setValue(false);
            }
        });
    }

    public void submitReview(String placeId, double rating, String reviewText) {
        String uid = authRepository.getCurrentUser() != null
                ? authRepository.getCurrentUser().getUid() : null;
        if (uid == null) {
            errorLiveData.setValue("You must be logged in to submit a review.");
            return;
        }

        loadingLiveData.setValue(true);
        authRepository.fetchUserProfile(uid, new AuthRepository.ProfileCallback() {
            @Override
            public void onSuccess(com.example.spotter.models.User user) {
                Review review = new Review();
                review.setUserId(uid);
                review.setUserName(user.getName());
                review.setUserImage(user.getProfileImage());
                review.setPlaceId(placeId);
                review.setRating(rating);
                review.setReviewText(reviewText);
                review.setTimestamp(System.currentTimeMillis());

                placeRepository.addReview(review, new PlaceRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        reviewSubmittedLiveData.setValue(true);
                        loadingLiveData.setValue(false);
                        loadReviews(placeId); // Reload reviews
                    }

                    @Override
                    public void onFailure(Exception e) {
                        errorLiveData.setValue(e.getMessage());
                        loadingLiveData.setValue(false);
                    }
                });
            }

            @Override
            public void onFailure(Exception e) {
                errorLiveData.setValue(e.getMessage());
                loadingLiveData.setValue(false);
            }
        });
    }

    public void toggleFavorite(String placeId, boolean shouldFavorite) {
        String uid = authRepository.getCurrentUser() != null
                ? authRepository.getCurrentUser().getUid() : null;
        if (uid == null) {
            errorLiveData.setValue("You must be logged in to save places.");
            return;
        }

        placeRepository.toggleFavorite(uid, placeId, shouldFavorite, new PlaceRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                favoriteToggledLiveData.setValue(shouldFavorite);
            }

            @Override
            public void onFailure(Exception e) {
                errorLiveData.setValue(e.getMessage());
            }
        });
    }

    public void loadSimilarPlaces(String category, String currentPlaceId) {
        placeRepository.getPlaces(category, new PlaceRepository.PlaceListCallback() {
            @Override
            public void onSuccess(List<Place> places) {
                List<Place> similar = new java.util.ArrayList<>();
                for (Place p : places) {
                    if (p.getPlaceId() != null && !p.getPlaceId().equals(currentPlaceId)) {
                        similar.add(p);
                    }
                }
                similarPlacesLiveData.setValue(similar);
            }

            @Override
            public void onFailure(Exception e) {
                similarPlacesLiveData.setValue(new java.util.ArrayList<>());
            }
        });
    }
}
