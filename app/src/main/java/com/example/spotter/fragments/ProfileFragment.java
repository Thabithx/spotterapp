package com.example.spotter.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bumptech.glide.Glide;
import com.example.spotter.activities.LoginActivity;
import com.example.spotter.adapters.ReviewAdapter;
import com.example.spotter.databinding.FragmentProfileBinding;
import com.example.spotter.viewmodels.ProfileViewModel;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private ProfileViewModel profileViewModel;
    private ReviewAdapter reviewAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        setupRecyclerView();
        setupListeners();
        observeViewModel();

        profileViewModel.loadUserProfile();
    }

    private void setupRecyclerView() {
        binding.userReviewsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        reviewAdapter = new ReviewAdapter();
        binding.userReviewsRecyclerView.setAdapter(reviewAdapter);
    }

    private void setupListeners() {
        binding.logoutButton.setOnClickListener(v -> {
            profileViewModel.logout();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            getActivity().finish();
        });

        binding.addPlaceButton.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), com.example.spotter.activities.AddPlaceActivity.class);
            startActivity(intent);
        });
    }

    private void observeViewModel() {
        // Sync Profile User Details
        profileViewModel.getUserProfileLiveData().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                binding.profileUserNameText.setText(user.getName());
                binding.profileUserEmailText.setText(user.getEmail());

                if (user.getProfileImage() != null && !user.getProfileImage().isEmpty()) {
                    binding.profileUserImage.setPadding(0, 0, 0, 0);
                    Glide.with(this)
                            .load(user.getProfileImage())
                            .placeholder(android.R.drawable.ic_menu_myplaces)
                            .error(android.R.drawable.ic_menu_myplaces)
                            .into(binding.profileUserImage);
                } else {
                    binding.profileUserImage.setImageResource(android.R.drawable.ic_menu_myplaces);
                    binding.profileUserImage.setPadding(20, 20, 20, 20);
                }
            }
        });

        // Sync Profile reviews list
        profileViewModel.getUserReviewsLiveData().observe(getViewLifecycleOwner(), reviews -> {
            if (reviews != null) {
                reviewAdapter.setReviews(reviews);
                if (reviews.isEmpty()) {
                    binding.emptyReviewsText.setVisibility(View.VISIBLE);
                } else {
                    binding.emptyReviewsText.setVisibility(View.GONE);
                }
            }
        });

        // Loading states
        profileViewModel.getLoadingLiveData().observe(getViewLifecycleOwner(), isLoading -> {
            binding.profileProgressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        // Error handling
        profileViewModel.getErrorLiveData().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
