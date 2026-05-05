package com.sitesense.sitesense;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class SignUp extends AppCompatActivity {

    private TextInputEditText nameEdit, emailEdit, passwordEdit, confirmPasswordEdit;
    private MaterialCheckBox termsCheckbox;
    private MaterialButton signUpButton;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up2);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Initialize Views
        nameEdit = findViewById(R.id.nameEditText);
        emailEdit = findViewById(R.id.emailEditText);
        passwordEdit = findViewById(R.id.passwordEditText);
        confirmPasswordEdit = findViewById(R.id.confirmPasswordEditText);

        termsCheckbox = findViewById(R.id.termsCheckbox);
        signUpButton = findViewById(R.id.signUpButton);

        signUpButton.setOnClickListener(v -> {
            String name = nameEdit.getText().toString().trim();
            String email = emailEdit.getText().toString().trim();
            String password = passwordEdit.getText().toString().trim();
            String confirmPassword = confirmPasswordEdit.getText().toString().trim();

            if (validateInputs(name, email, password, confirmPassword)) {
                registerUser(name, email, password);
            }
        });

        findViewById(R.id.loginLinkText).setOnClickListener(v -> finish());
    }

    private boolean validateInputs(String name, String email, String password, String confirmPassword) {
        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Please enter email", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (!termsCheckbox.isChecked()) {
            Toast.makeText(this, "Please agree to terms", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void registerUser(String name, String email, String password) {
        signUpButton.setEnabled(false); // Prevent double clicks

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            // 1. Set the display name in Firebase Authentication profile
                            UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                    .setDisplayName(name)
                                    .build();

                            user.updateProfile(profileUpdates)
                                    .addOnCompleteListener(profileTask -> {
                                        if (profileTask.isSuccessful()) {
                                            // 2. Save user data to Realtime Database (if needed)
                                            saveUserToDatabase(user.getUid(), name, email);

                                            // Success message
                                            Toast.makeText(SignUp.this,
                                                    "Registration successful!",
                                                    Toast.LENGTH_LONG).show();

                                            // Go to Dashboard (or Login if that's your flow)
                                            startActivity(new Intent(SignUp.this, DashboardActivity.class));
                                            finishAffinity(); // Clear activity stack
                                        } else {
                                            // Handle error if profile update fails
                                            signUpButton.setEnabled(true);
                                            Toast.makeText(SignUp.this, "Failed to set display name: " + profileTask.getException().getMessage(),
                                                    Toast.LENGTH_LONG).show();
                                        }
                                    });
                        } else {
                            signUpButton.setEnabled(true);
                            Toast.makeText(SignUp.this, "Registration failed: User is null.",
                                    Toast.LENGTH_LONG).show();
                        }
                    } else {
                        signUpButton.setEnabled(true);
                        Toast.makeText(SignUp.this, "Registration failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveUserToDatabase(String userId, String name, String email) {
        HashMap<String, Object> userMap = new HashMap<>();
        userMap.put("name", name);
        userMap.put("email", email);
        userMap.put("role", "user"); // Default role

        // Corrected path: using "users" (lowercase) to match DashboardActivity's expectation
        mDatabase.child("users").child(userId).setValue(userMap)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // This toast might be redundant if the main registration toast is sufficient
                        // Toast.makeText(SignUp.this, "Account Created!", Toast.LENGTH_SHORT).show();
                    } else {
                        // Handle database save error, but don't block main flow if auth profile is set
                        // signUpButton.setEnabled(true); // Already handled in registerUser
                        Toast.makeText(SignUp.this, "Database save error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}