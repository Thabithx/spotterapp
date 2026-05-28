package com.example.spotter.repositories;

import com.example.spotter.models.Place;
import com.example.spotter.models.Review;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class PlaceRepository {
    private final FirebaseFirestore firestore;

    public interface PlaceListCallback {
        void onSuccess(List<Place> places);
        void onFailure(Exception e);
    }

    public interface PlaceDetailCallback {
        void onSuccess(Place place);
        void onFailure(Exception e);
    }

    public interface ReviewListCallback {
        void onSuccess(List<Review> reviews);
        void onFailure(Exception e);
    }

    public interface ActionCallback {
        void onSuccess();
        void onFailure(Exception e);
    }

    public PlaceRepository() {
        this.firestore = FirebaseFirestore.getInstance();
    }

    public void getPlaces(String category, PlaceListCallback callback) {
        Query query = firestore.collection("places");
        if (category != null && !category.equalsIgnoreCase("All")) {
            query = query.whereEqualTo("category", category);
        }
        
        query.get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Place> places = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        Place place = doc.toObject(Place.class);
                        if (place != null) {
                            place.setPlaceId(doc.getId());
                            places.add(place);
                        }
                    }
                    callback.onSuccess(places);
                })
                .addOnFailureListener(callback::onFailure);
    }

    public void getFeaturedPlaces(PlaceListCallback callback) {
        // Simulation of featured: get places rated 4.7 or higher
        firestore.collection("places")
                .whereGreaterThanOrEqualTo("rating", 4.7)
                .limit(5)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Place> places = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        Place place = doc.toObject(Place.class);
                        if (place != null) {
                            place.setPlaceId(doc.getId());
                            places.add(place);
                        }
                    }
                    callback.onSuccess(places);
                })
                .addOnFailureListener(callback::onFailure);
    }

    public void getRecommendedPlaces(PlaceListCallback callback) {
        // Simulation of recommended: get places ordered by reviewCount or random limit 10
        firestore.collection("places")
                .orderBy("reviewCount", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Place> places = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        Place place = doc.toObject(Place.class);
                        if (place != null) {
                            place.setPlaceId(doc.getId());
                            places.add(place);
                        }
                    }
                    callback.onSuccess(places);
                })
                .addOnFailureListener(callback::onFailure);
    }

    public void searchPlaces(String queryText, PlaceListCallback callback) {
        if (queryText == null || queryText.trim().isEmpty()) {
            callback.onSuccess(new ArrayList<>());
            return;
        }

        String searchStr = queryText.trim().toLowerCase();
        
        // Real-time clientside filtering or basic prefix query.
        // For production simplicity in Firestore, we fetch and do client side match for name, city or category,
        // which matches requirements and provides real-time search.
        firestore.collection("places")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Place> places = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        Place place = doc.toObject(Place.class);
                        if (place != null) {
                            place.setPlaceId(doc.getId());
                            
                            boolean matchesName = place.getName() != null && place.getName().toLowerCase().contains(searchStr);
                            boolean matchesCity = place.getCity() != null && place.getCity().toLowerCase().contains(searchStr);
                            boolean matchesCountry = place.getCountry() != null && place.getCountry().toLowerCase().contains(searchStr);
                            boolean matchesCategory = place.getCategory() != null && place.getCategory().toLowerCase().contains(searchStr);
                            
                            if (matchesName || matchesCity || matchesCountry || matchesCategory) {
                                places.add(place);
                            }
                        }
                    }
                    callback.onSuccess(places);
                })
                .addOnFailureListener(callback::onFailure);
    }

    public void getPlaceReviews(String placeId, ReviewListCallback callback) {
        firestore.collection("reviews")
                .whereEqualTo("placeId", placeId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Review> reviews = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        Review review = doc.toObject(Review.class);
                        if (review != null) {
                            review.setReviewId(doc.getId());
                            reviews.add(review);
                        }
                    }
                    reviews.sort((r1, r2) -> Long.compare(r2.getTimestamp(), r1.getTimestamp()));
                    callback.onSuccess(reviews);
                })
                .addOnFailureListener(callback::onFailure);
    }

    public void addReview(Review review, ActionCallback callback) {
        firestore.collection("reviews")
                .add(review)
                .addOnSuccessListener(documentReference -> {
                    String reviewId = documentReference.getId();
                    documentReference.update("reviewId", reviewId);
                    
                    // Increment reviewCount and update rating for the place
                    updatePlaceStats(review.getPlaceId(), review.getRating(), callback);
                })
                .addOnFailureListener(callback::onFailure);
    }

    private void updatePlaceStats(String placeId, double newRating, ActionCallback callback) {
        firestore.collection("places").document(placeId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    Place place = documentSnapshot.toObject(Place.class);
                    if (place != null) {
                        int oldCount = place.getReviewCount();
                        double oldRating = place.getRating();
                        
                        int newCount = oldCount + 1;
                        double updatedAvgRating = ((oldRating * oldCount) + newRating) / newCount;
                        
                        // Round rating to 1 decimal place
                        updatedAvgRating = Math.round(updatedAvgRating * 10.0) / 10.0;

                        firestore.collection("places").document(placeId)
                                .update("reviewCount", newCount, "rating", updatedAvgRating)
                                .addOnSuccessListener(aVoid -> callback.onSuccess())
                                .addOnFailureListener(callback::onFailure);
                    } else {
                        callback.onSuccess(); // Should not happen
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }

    public void toggleFavorite(String userId, String placeId, boolean shouldFavorite, ActionCallback callback) {
        firestore.collection("users").document(userId)
                .update("favorites", shouldFavorite ? FieldValue.arrayUnion(placeId) : FieldValue.arrayRemove(placeId))
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(callback::onFailure);
    }

    public void getFavorites(List<String> favoriteIds, PlaceListCallback callback) {
        if (favoriteIds == null || favoriteIds.isEmpty()) {
            callback.onSuccess(new ArrayList<>());
            return;
        }

        // Firestore limits 'in' queries to 10 items. To handle larger sets:
        // we can fetch individually or in batches.
        List<Task<DocumentSnapshot>> tasks = new ArrayList<>();
        for (String id : favoriteIds) {
            tasks.add(firestore.collection("places").document(id).get());
        }

        Tasks.whenAllComplete(tasks)
                .addOnCompleteListener(t -> {
                    List<Place> places = new ArrayList<>();
                    for (Task<DocumentSnapshot> task : tasks) {
                        if (task.isSuccessful() && task.getResult() != null) {
                            DocumentSnapshot doc = task.getResult();
                            Place place = doc.toObject(Place.class);
                            if (place != null) {
                                place.setPlaceId(doc.getId());
                                places.add(place);
                            }
                        }
                    }
                    callback.onSuccess(places);
                });
    }

    public void getUserReviews(String userId, ReviewListCallback callback) {
        firestore.collection("reviews")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Review> reviews = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        Review review = doc.toObject(Review.class);
                        if (review != null) {
                            review.setReviewId(doc.getId());
                            reviews.add(review);
                        }
                    }
                    reviews.sort((r1, r2) -> Long.compare(r2.getTimestamp(), r1.getTimestamp()));
                    callback.onSuccess(reviews);
                })
                .addOnFailureListener(callback::onFailure);
    }

    public void getPlaceDetail(String placeId, PlaceDetailCallback callback) {
        firestore.collection("places").document(placeId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    Place place = documentSnapshot.toObject(Place.class);
                    if (place != null) {
                        place.setPlaceId(documentSnapshot.getId());
                        callback.onSuccess(place);
                    } else {
                        callback.onFailure(new Exception("Place not found"));
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }
}
