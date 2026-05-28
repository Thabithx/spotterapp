package com.example.spotter.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.spotter.R;
import com.example.spotter.databinding.ItemPlaceFeaturedBinding;
import com.example.spotter.models.Place;

import java.util.ArrayList;
import java.util.List;

public class FeaturedPlaceAdapter extends RecyclerView.Adapter<FeaturedPlaceAdapter.FeaturedPlaceViewHolder> {
    private List<Place> places = new ArrayList<>();
    private List<String> favoriteIds = new ArrayList<>();
    private final OnPlaceClickListener listener;

    public interface OnPlaceClickListener {
        void onPlaceClick(Place place);
        void onFavoriteClick(Place place, boolean isFavorite);
    }

    public FeaturedPlaceAdapter(OnPlaceClickListener listener) {
        this.listener = listener;
    }

    public void setPlaces(List<Place> places) {
        this.places = places != null ? places : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setFavorites(List<String> favoriteIds) {
        this.favoriteIds = favoriteIds != null ? favoriteIds : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FeaturedPlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPlaceFeaturedBinding binding = ItemPlaceFeaturedBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new FeaturedPlaceViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FeaturedPlaceViewHolder holder, int position) {
        holder.bind(places.get(position));
    }

    @Override
    public int getItemCount() {
        return places.size();
    }

    class FeaturedPlaceViewHolder extends RecyclerView.ViewHolder {
        private final ItemPlaceFeaturedBinding binding;

        public FeaturedPlaceViewHolder(ItemPlaceFeaturedBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Place place) {
            binding.placeName.setText(place.getName());
            binding.locationText.setText(place.getCity() + ", " + place.getCountry());
            binding.categoryText.setText(place.getCategory().toUpperCase());
            binding.ratingText.setText(String.valueOf(place.getRating()));
            binding.reviewsCountText.setText("(" + place.getReviewCount() + " reviews)");

            // Load Image
            if (place.getImageUrls() != null && !place.getImageUrls().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(place.getImageUrls().get(0))
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_gallery)
                        .into(binding.placeImage);
            } else {
                binding.placeImage.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            // Check favorite state
            boolean isFavorite = favoriteIds.contains(place.getPlaceId());
            binding.favoriteIcon.setImageResource(isFavorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onPlaceClick(place);
            });

            binding.favoriteButtonCard.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFavoriteClick(place, !isFavorite);
                }
            });
        }
    }
}
