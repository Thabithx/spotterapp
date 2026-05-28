package com.example.spotter.viewmodels;

import android.app.Application;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.spotter.models.User;
import com.example.spotter.repositories.AuthRepository;
import com.google.firebase.auth.FirebaseUser;

public class AuthViewModel extends AndroidViewModel {
    private final AuthRepository authRepository;
    private final MutableLiveData<String> errorLiveData;
    private final MutableLiveData<Boolean> loadingLiveData;

    public AuthViewModel(@NonNull Application application) {
        super(application);
        this.authRepository = new AuthRepository();
        this.errorLiveData = new MutableLiveData<>();
        this.loadingLiveData = new MutableLiveData<>();
    }

    public LiveData<FirebaseUser> getUserLiveData() {
        return authRepository.getUserLiveData();
    }

    public LiveData<User> getUserProfileLiveData() {
        return authRepository.getUserProfileLiveData();
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public LiveData<Boolean> getLoadingLiveData() {
        return loadingLiveData;
    }

    public FirebaseUser getCurrentUser() {
        return authRepository.getCurrentUser();
    }

    public void login(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            errorLiveData.setValue("Email and password are required.");
            return;
        }

        loadingLiveData.setValue(true);
        authRepository.login(email.trim(), password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser firebaseUser) {
                loadingLiveData.setValue(false);
            }

            @Override
            public void onFailure(Exception e) {
                loadingLiveData.setValue(false);
                errorLiveData.setValue(e.getMessage() != null ? e.getMessage() : "Login failed.");
            }
        });
    }

    public void register(String name, String email, String password, Uri imageUri) {
        if (name == null || name.trim().isEmpty()) {
            errorLiveData.setValue("Name is required.");
            return;
        }
        if (email == null || email.trim().isEmpty()) {
            errorLiveData.setValue("Email is required.");
            return;
        }
        if (password == null || password.length() < 6) {
            errorLiveData.setValue("Password must be at least 6 characters.");
            return;
        }

        loadingLiveData.setValue(true);
        authRepository.register(name.trim(), email.trim(), password, imageUri, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser firebaseUser) {
                loadingLiveData.setValue(false);
            }

            @Override
            public void onFailure(Exception e) {
                loadingLiveData.setValue(false);
                errorLiveData.setValue(e.getMessage() != null ? e.getMessage() : "Registration failed.");
            }
        });
    }

    public void logout() {
        authRepository.logout();
    }

    public void fetchUserProfile(String uid) {
        authRepository.fetchUserProfile(uid, new AuthRepository.ProfileCallback() {
            @Override
            public void onSuccess(com.example.spotter.models.User user) {
                // Profile is pushed into authRepository.getUserProfileLiveData() automatically
            }

            @Override
            public void onFailure(Exception e) {
                errorLiveData.setValue(e.getMessage());
            }
        });
    }
}
