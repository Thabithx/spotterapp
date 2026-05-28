package com.example.spotter.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.spotter.R;
import com.example.spotter.databinding.ItemCategoryBinding;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {
    private final List<String> categories;
    private final OnCategoryClickListener listener;
    private int selectedPosition = 0;

    public interface OnCategoryClickListener {
        void onCategoryClick(String category);
    }

    public CategoryAdapter(List<String> categories, OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new CategoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        String category = categories.get(position);
        holder.bind(category, position == selectedPosition);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final ItemCategoryBinding binding;

        public CategoryViewHolder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(String category, boolean isSelected) {
            binding.categoryText.setText(category);

            if (isSelected) {
                binding.categoryCard.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.primary));
                binding.categoryText.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
                binding.categoryCard.setStrokeWidth(0);
            } else {
                binding.categoryCard.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.background_soft));
                binding.categoryText.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.text_secondary));
                binding.categoryCard.setStrokeWidth(1);
            }

            itemView.setOnClickListener(v -> {
                int oldSelected = selectedPosition;
                selectedPosition = getAdapterPosition();
                notifyItemChanged(oldSelected);
                notifyItemChanged(selectedPosition);
                if (listener != null) {
                    listener.onCategoryClick(category);
                }
            });
        }
    }
}
