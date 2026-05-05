package com.sitesense.sitesense;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText emailEdit, passwordEdit;
    private MaterialButton loginButton;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // ✅ AUTO LOGIN CHECK
        if (mAuth.getCurrentUser() != null) {
            startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
            finish();
            return; // stop executing the rest
        }

        // Initialize Views
        emailEdit = findViewById(R.id.emailEditText);
        passwordEdit = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        TextView signUpText = findViewById(R.id.signUpText);

        // Go to Sign Up
        signUpText.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUp.class);
            startActivity(intent);
        });

        // Login Button Click
        loginButton.setOnClickListener(v -> {
            String email = emailEdit.getText() != null ? emailEdit.getText().toString().trim() : "";
            String password = passwordEdit.getText() != null ? passwordEdit.getText().toString().trim() : "";

            if (validateInputs(email, password)) {
                loginUser(email, password);
            }
        });

        // Forgot Password
        findViewById(R.id.forgotPasswordText).setOnClickListener(v -> {
            Toast.makeText(this, "Reset link sent to email", Toast.LENGTH_SHORT).show();
        });
    }

    private boolean validateInputs(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Please enter email", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please enter password", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void loginUser(String email, String password) {
        loginButton.setEnabled(false); // Prevent multiple clicks

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();

                        // Go to Dashboard
                        startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                        finish();

                    } else {
                        loginButton.setEnabled(true);

                        String errorMsg = task.getException() != null
                                ? task.getException().getMessage()
                                : "Login failed";

                        Toast.makeText(LoginActivity.this,
                                "Wrong Email or Password: " + errorMsg,
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}