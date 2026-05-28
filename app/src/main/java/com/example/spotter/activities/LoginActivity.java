package com.example.spotter.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.spotter.MainActivity;
import com.example.spotter.databinding.ActivityLoginBinding;
import com.example.spotter.viewmodels.AuthViewModel;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Check if user is already logged in
        if (authViewModel.getCurrentUser() != null) {
            navigateToMain();
        }

        setupListeners();
        observeViewModel();
    }

    private void setupListeners() {
        binding.loginButton.setOnClickListener(v -> {
            String email = binding.emailEditText.getText().toString();
            String password = binding.passwordEditText.getText().toString();
            
            if (validateInputs(email, password)) {
                authViewModel.login(email, password);
            }
        });

        binding.signupTextLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        binding.forgotPasswordText.setOnClickListener(v -> {
            Toast.makeText(LoginActivity.this, "Password reset link sent to your email (simulation).", Toast.LENGTH_SHORT).show();
        });
    }

    private boolean validateInputs(String email, String password) {
        if (email.trim().isEmpty()) {
            binding.emailInputLayout.setError("Email is required");
            return false;
        } else {
            binding.emailInputLayout.setError(null);
        }

        if (password.trim().isEmpty()) {
            binding.passwordInputLayout.setError("Password is required");
            return false;
        } else {
            binding.passwordInputLayout.setError(null);
        }

        return true;
    }

    private void observeViewModel() {
        authViewModel.getUserLiveData().observe(this, firebaseUser -> {
            if (firebaseUser != null) {
                navigateToMain();
            }
        });

        authViewModel.getLoadingLiveData().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.loginButton.setEnabled(!isLoading);
        });

        authViewModel.getErrorLiveData().observe(this, error -> {
            if (error != null) {
                Toast.makeText(LoginActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
