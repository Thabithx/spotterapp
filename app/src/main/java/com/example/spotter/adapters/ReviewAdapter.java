package com.example.spotter.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.spotter.databinding.ItemReviewBinding;
import com.example.spotter.models.Review;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {
    private List<Review> reviews = new ArrayList<>();

    public void setReviews(List<Review> reviews) {
        this.reviews = reviews != null ? reviews : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemReviewBinding binding = ItemReviewBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ReviewViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        holder.bind(reviews.get(position));
    }

    @Override
    public int getItemCount() {
        return reviews.size();
    }

    class ReviewViewHolder extends RecyclerView.ViewHolder {
        private final ItemReviewBinding binding;
        private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

        public ReviewViewHolder(ItemReviewBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Review review) {
            binding.userNameText.setText(review.getUserName() != null ? review.getUserName() : "Anonymous");
            binding.reviewBodyText.setText(review.getReviewText());
            binding.ratingText.setText(String.valueOf(review.getRating()));

            // Format date
            if (review.getTimestamp() > 0) {
                binding.dateText.setText(dateFormat.format(new Date(review.getTimestamp())));
            } else {
                binding.dateText.setText("Recently");
            }

            // Profile photo loading
            if (review.getUserImage() != null && !review.getUserImage().isEmpty()) {
                binding.userAvatarImage.setPadding(0, 0, 0, 0);
                Glide.with(itemView.getContext())
                        .load(review.getUserImage())
                        .placeholder(android.R.drawable.ic_menu_myplaces)
                        .error(android.R.drawable.ic_menu_myplaces)
                        .into(binding.userAvatarImage);
            } else {
                binding.userAvatarImage.setImageResource(android.R.drawable.ic_menu_myplaces);
                binding.userAvatarImage.setPadding(6, 6, 6, 6); // Default avatar looks better padded
            }
        }
    }
}
