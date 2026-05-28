package com.example.spotter.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.spotter.models.Place;
import com.example.spotter.repositories.PlaceRepository;

import java.util.Arrays;
import java.util.List;

public class HomeViewModel extends AndroidViewModel {
    private final PlaceRepository placeRepository;
    
    private final MutableLiveData<List<String>> categoriesLiveData;
    private final MutableLiveData<List<Place>> featuredPlacesLiveData;
    private final MutableLiveData<List<Place>> recommendedPlacesLiveData;
    private final MutableLiveData<Boolean> loadingLiveData;
    private final MutableLiveData<String> errorLiveData;

    public HomeViewModel(@NonNull Application application) {
        super(application);
        this.placeRepository = new PlaceRepository();
        
        this.categoriesLiveData = new MutableLiveData<>(Arrays.asList("All", "Beaches", "Mountains", "Historic", "Dining", "Adventure", "Hotels"));
        this.featuredPlacesLiveData = new MutableLiveData<>();
        this.recommendedPlacesLiveData = new MutableLiveData<>();
        this.loadingLiveData = new MutableLiveData<>();
        this.errorLiveData = new MutableLiveData<>();
    }

    public LiveData<List<String>> getCategoriesLiveData() {
        return categoriesLiveData;
    }

    public LiveData<List<Place>> getFeaturedPlacesLiveData() {
        return featuredPlacesLiveData;
    }

    public LiveData<List<Place>> getRecommendedPlacesLiveData() {
        return recommendedPlacesLiveData;
    }

    public LiveData<Boolean> getLoadingLiveData() {
        return loadingLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void loadHomeData() {
        loadingLiveData.setValue(true);
        placeRepository.getFeaturedPlaces(new PlaceRepository.PlaceListCallback() {
            @Override
            public void onSuccess(List<Place> featured) {
                featuredPlacesLiveData.setValue(featured);
                
                // Fetch recommended next
                placeRepository.getRecommendedPlaces(new PlaceRepository.PlaceListCallback() {
                    @Override
                    public void onSuccess(List<Place> recommended) {
                        recommendedPlacesLiveData.setValue(recommended);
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

    public void filterByCategory(String category) {
        loadingLiveData.setValue(true);
        placeRepository.getPlaces(category, new PlaceRepository.PlaceListCallback() {
            @Override
            public void onSuccess(List<Place> places) {
                // We'll set recommended/feed to the filtered categories
                recommendedPlacesLiveData.setValue(places);
                loadingLiveData.setValue(false);
            }

            @Override
            public void onFailure(Exception e) {
                loadingLiveData.setValue(false);
                errorLiveData.setValue(e.getMessage());
            }
        });
    }
}
