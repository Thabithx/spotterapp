package com.example.spotter.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.spotter.models.Place;
import com.example.spotter.repositories.PlaceRepository;

import java.util.List;

public class SearchViewModel extends AndroidViewModel {
    private final PlaceRepository placeRepository;
    private final MutableLiveData<List<Place>> searchResultsLiveData;
    private final MutableLiveData<Boolean> loadingLiveData;
    private final MutableLiveData<String> errorLiveData;

    public SearchViewModel(@NonNull Application application) {
        super(application);
        this.placeRepository = new PlaceRepository();
        this.searchResultsLiveData = new MutableLiveData<>();
        this.loadingLiveData = new MutableLiveData<>();
        this.errorLiveData = new MutableLiveData<>();
    }

    public LiveData<List<Place>> getSearchResultsLiveData() {
        return searchResultsLiveData;
    }

    public LiveData<Boolean> getLoadingLiveData() {
        return loadingLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void search(String query) {
        loadingLiveData.setValue(true);
        placeRepository.searchPlaces(query, new PlaceRepository.PlaceListCallback() {
            @Override
            public void onSuccess(List<Place> places) {
                searchResultsLiveData.setValue(places);
                loadingLiveData.setValue(false);
            }

            @Override
            public void onFailure(Exception e) {
                errorLiveData.setValue(e.getMessage());
                loadingLiveData.setValue(false);
            }
        });
    }
}
