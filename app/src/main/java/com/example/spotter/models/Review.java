package com.example.spotter.models;

import java.util.ArrayList;
import java.util.List;

public class Review {
    private String reviewId;
    private String userId;
    private String userName;
    private String userImage;
    private String placeId;
    private double rating;
    private String reviewText;
    private List<String> imageUrls;
    private long timestamp;

    public Review() {
        // Required empty constructor for Firestore deserialization
        this.imageUrls = new ArrayList<>();
    }

    public Review(String reviewId, String userId, String userName, String userImage, 
                  String placeId, double rating, String reviewText, List<String> imageUrls, long timestamp) {
        this.reviewId = reviewId;
        this.userId = userId;
        this.userName = userName;
        this.userImage = userImage;
        this.placeId = placeId;
        this.rating = rating;
        this.reviewText = reviewText;
        this.imageUrls = imageUrls;
        this.timestamp = timestamp;
    }

    public String getReviewId() {
        return reviewId;
    }

    public void setReviewId(String reviewId) {
        this.reviewId = reviewId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserImage() {
        return userImage;
    }

    public void setUserImage(String userImage) {
        this.userImage = userImage;
    }

    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getReviewText() {
        return reviewText;
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }

    public List<String> getImageUrls() {
        if (imageUrls == null) {
            imageUrls = new ArrayList<>();
        }
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
