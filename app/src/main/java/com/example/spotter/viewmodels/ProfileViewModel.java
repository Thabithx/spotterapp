package com.example.spotter.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.spotter.models.Review;
import com.example.spotter.models.User;
import com.example.spotter.repositories.AuthRepository;
import com.example.spotter.repositories.PlaceRepository;

import java.util.List;

public class ProfileViewModel extends AndroidViewModel {
    private final AuthRepository authRepository;
    private final PlaceRepository placeRepository;
    
    private final MutableLiveData<User> userProfileLiveData;
    private final MutableLiveData<List<Review>> userReviewsLiveData;
    private final MutableLiveData<Boolean> loadingLiveData;
    private final MutableLiveData<String> errorLiveData;

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        this.authRepository = new AuthRepository();
        this.placeRepository = new PlaceRepository();
        
        this.userProfileLiveData = new MutableLiveData<>();
        this.userReviewsLiveData = new MutableLiveData<>();
        this.loadingLiveData = new MutableLiveData<>();
        this.errorLiveData = new MutableLiveData<>();
    }

    public LiveData<User> getUserProfileLiveData() {
        return userProfileLiveData;
    }

    public LiveData<List<Review>> getUserReviewsLiveData() {
        return userReviewsLiveData;
    }

    public LiveData<Boolean> getLoadingLiveData() {
        return loadingLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void loadUserProfile() {
        String uid = authRepository.getCurrentUser() != null ? authRepository.getCurrentUser().getUid() : null;
        if (uid == null) {
            errorLiveData.setValue("User not logged in.");
            return;
        }

        loadingLiveData.setValue(true);
        authRepository.fetchUserProfile(uid, new AuthRepository.ProfileCallback() {
            @Override
            public void onSuccess(User user) {
                userProfileLiveData.setValue(user);
                
                // Fetch reviews written by the user
                placeRepository.getUserReviews(uid, new PlaceRepository.ReviewListCallback() {
                    @Override
                    public void onSuccess(List<Review> reviews) {
                        userReviewsLiveData.setValue(reviews);
                        loadingLiveData.setValue(false);
                    }

                    @Override
                    public void onFailure(Exception e) {
                        loadingLiveData.setValue(false);
                        errorLiveData.setValue(e.getMessage());
                    }
                });
            }

            @Override
            public void onFailure(Exception e) {
                loadingLiveData.setValue(false);
                errorLiveData.setValue(e.getMessage());
            }
        });
    }

    public void logout() {
        authRepository.logout();
    }
}
