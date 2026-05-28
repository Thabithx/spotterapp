package com.example.spotter.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.spotter.MainActivity;
import com.example.spotter.databinding.ActivityRegisterBinding;
import com.example.spotter.viewmodels.AuthViewModel;

public class RegisterActivity extends AppCompatActivity {
    private ActivityRegisterBinding binding;
    private AuthViewModel authViewModel;
    private Uri selectedImageUri;

    private final ActivityResultLauncher<String> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    binding.profileImageView.setImageURI(uri);
                    binding.profileImageView.setPadding(0, 0, 0, 0); // Remove padding once image is set
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        setupListeners();
        observeViewModel();
    }

    private void setupListeners() {
        binding.profileImageFrame.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));

        binding.registerButton.setOnClickListener(v -> {
            String name = binding.nameEditText.getText().toString();
            String email = binding.emailEditText.getText().toString();
            String password = binding.passwordEditText.getText().toString();

            if (validateInputs(name, email, password)) {
                authViewModel.register(name, email, password, selectedImageUri);
            }
        });

        binding.loginTextLink.setOnClickListener(v -> finish());
    }

    private boolean validateInputs(String name, String email, String password) {
        if (name.trim().isEmpty()) {
            binding.nameInputLayout.setError("Name is required");
            return false;
        } else {
            binding.nameInputLayout.setError(null);
        }

        if (email.trim().isEmpty()) {
            binding.emailInputLayout.setError("Email is required");
            return false;
        } else {
            binding.emailInputLayout.setError(null);
        }

        if (password.trim().isEmpty()) {
            binding.passwordInputLayout.setError("Password is required");
            return false;
        } else if (password.length() < 6) {
            binding.passwordInputLayout.setError("Password must be at least 6 characters");
            return false;
        } else {
            binding.passwordInputLayout.setError(null);
        }

        return true;
    }

    private void observeViewModel() {
        authViewModel.getUserLiveData().observe(this, firebaseUser -> {
            if (firebaseUser != null) {
                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        authViewModel.getLoadingLiveData().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.registerButton.setEnabled(!isLoading);
        });

        authViewModel.getErrorLiveData().observe(this, error -> {
            if (error != null) {
                Toast.makeText(RegisterActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }
}
