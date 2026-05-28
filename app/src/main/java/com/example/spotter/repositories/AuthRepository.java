package com.example.spotter.repositories;

import android.graphics.Bitmap;
import android.net.Uri;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.spotter.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;

public class AuthRepository {
    private final FirebaseAuth firebaseAuth;
    private final FirebaseFirestore firestore;
    private final FirebaseStorage storage;
    private final MutableLiveData<FirebaseUser> userLiveData;
    private final MutableLiveData<User> userProfileLiveData;

    public interface AuthCallback {
        void onSuccess(FirebaseUser firebaseUser);
        void onFailure(Exception e);
    }

    public interface ProfileCallback {
        void onSuccess(User user);
        void onFailure(Exception e);
    }

    public AuthRepository() {
        this.firebaseAuth = FirebaseAuth.getInstance();
        this.firestore = FirebaseFirestore.getInstance();
        this.storage = FirebaseStorage.getInstance();
        this.userLiveData = new MutableLiveData<>();
        this.userProfileLiveData = new MutableLiveData<>();

        if (firebaseAuth.getCurrentUser() != null) {
            userLiveData.setValue(firebaseAuth.getCurrentUser());
            fetchUserProfile(firebaseAuth.getCurrentUser().getUid(), null);
        }
    }

    public LiveData<FirebaseUser> getUserLiveData() {
        return userLiveData;
    }

    public LiveData<User> getUserProfileLiveData() {
        return userProfileLiveData;
    }

    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    public void login(String email, String password, AuthCallback callback) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                        userLiveData.setValue(firebaseUser);
                        if (firebaseUser != null) {
                            fetchUserProfile(firebaseUser.getUid(), new ProfileCallback() {
                                @Override
                                public void onSuccess(User user) {
                                    callback.onSuccess(firebaseUser);
                                }

                                @Override
                                public void onFailure(Exception e) {
                                    // Even if user profile fetch fails, we succeeded in authentication
                                    callback.onSuccess(firebaseUser);
                                }
                            });
                        }
                    } else {
                        callback.onFailure(task.getException());
                    }
                });
    }

    public void register(String name, String email, String password, Uri imageUri, AuthCallback callback) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            if (imageUri != null) {
                                uploadProfileImage(firebaseUser.getUid(), imageUri, new AuthCallback() {
                                    @Override
                                    public void onSuccess(FirebaseUser user) {
                                        // Image uploaded, now save profile
                                        saveUserProfile(firebaseUser.getUid(), name, email, firebaseUser.getPhotoUrl() != null ? firebaseUser.getPhotoUrl().toString() : "", callback);
                                    }

                                    @Override
                                    public void onFailure(Exception e) {
                                        // Save profile even if image upload fails
                                        saveUserProfile(firebaseUser.getUid(), name, email, "", callback);
                                    }
                                });
                            } else {
                                saveUserProfile(firebaseUser.getUid(), name, email, "", callback);
                            }
                        }
                    } else {
                        callback.onFailure(task.getException());
                    }
                });
    }

    private void uploadProfileImage(String uid, Uri imageUri, AuthCallback callback) {
        StorageReference profileRef = storage.getReference().child("profile_images/" + uid + ".jpg");
        profileRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> profileRef.getDownloadUrl()
                        .addOnSuccessListener(uri -> {
                            // Update photoUrl in FirebaseUser
                            FirebaseUser user = firebaseAuth.getCurrentUser();
                            if (user != null) {
                                com.google.firebase.auth.UserProfileChangeRequest profileUpdates = 
                                        new com.google.firebase.auth.UserProfileChangeRequest.Builder()
                                        .setPhotoUri(uri)
                                        .build();
                                user.updateProfile(profileUpdates)
                                        .addOnCompleteListener(t -> callback.onSuccess(user));
                            } else {
                                callback.onSuccess(null);
                            }
                        })
                        .addOnFailureListener(callback::onFailure))
                .addOnFailureListener(callback::onFailure);
    }

    private void saveUserProfile(String uid, String name, String email, String profileImageUrl, AuthCallback callback) {
        User user = new User(uid, name, email, profileImageUrl);
        firestore.collection("users").document(uid)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    userLiveData.setValue(firebaseAuth.getCurrentUser());
                    userProfileLiveData.setValue(user);
                    callback.onSuccess(firebaseAuth.getCurrentUser());
                })
                .addOnFailureListener(callback::onFailure);
    }

    public void fetchUserProfile(String uid, ProfileCallback callback) {
        firestore.collection("users").document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    User user = documentSnapshot.toObject(User.class);
                    if (user != null) {
                        userProfileLiveData.setValue(user);
                        if (callback != null) callback.onSuccess(user);
                    } else {
                        if (callback != null) callback.onFailure(new Exception("User profile not found"));
                    }
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onFailure(e);
                });
    }

    public void logout() {
        firebaseAuth.signOut();
        userLiveData.setValue(null);
        userProfileLiveData.setValue(null);
    }
}
