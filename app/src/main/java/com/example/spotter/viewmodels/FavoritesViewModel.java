package com.example.spotter.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.spotter.models.Place;
import com.example.spotter.repositories.AuthRepository;
import com.example.spotter.repositories.PlaceRepository;

import java.util.List;

public class FavoritesViewModel extends AndroidViewModel {
    private final PlaceRepository placeRepository;
    private final AuthRepository authRepository;
    private final MutableLiveData<List<Place>> favoritesLiveData;
    private final MutableLiveData<Boolean> loadingLiveData;
    private final MutableLiveData<String> errorLiveData;

    public FavoritesViewModel(@NonNull Application application) {
        super(application);
        this.placeRepository = new PlaceRepository();
        this.authRepository = new AuthRepository();
        this.favoritesLiveData = new MutableLiveData<>();
        this.loadingLiveData = new MutableLiveData<>();
        this.errorLiveData = new MutableLiveData<>();
    }

    public LiveData<List<Place>> getFavoritesLiveData() {
        return favoritesLiveData;
    }

    public LiveData<Boolean> getLoadingLiveData() {
        return loadingLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void loadFavorites() {
        String uid = authRepository.getCurrentUser() != null ? authRepository.getCurrentUser().getUid() : null;
        if (uid == null) {
            errorLiveData.setValue("User not logged in.");
            return;
        }

        loadingLiveData.setValue(true);
        authRepository.fetchUserProfile(uid, new AuthRepository.ProfileCallback() {
            @Override
            public void onSuccess(com.example.spotter.models.User user) {
                List<String> favIds = user.getFavorites();
                if (favIds.isEmpty()) {
                    favoritesLiveData.setValue(new java.util.ArrayList<>());
                    loadingLiveData.setValue(false);
                    return;
                }
                
                placeRepository.getFavorites(favIds, new PlaceRepository.PlaceListCallback() {
                    @Override
                    public void onSuccess(List<Place> places) {
                        favoritesLiveData.setValue(places);
                        loadingLiveData.setValue(false);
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

    public void removeFavorite(String placeId) {
        String uid = authRepository.getCurrentUser() != null ? authRepository.getCurrentUser().getUid() : null;
        if (uid == null) return;

        placeRepository.toggleFavorite(uid, placeId, false, new PlaceRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                // Reload favorites after success
                loadFavorites();
            }

            @Override
            public void onFailure(Exception e) {
                errorLiveData.setValue(e.getMessage());
            }
        });
    }
}
