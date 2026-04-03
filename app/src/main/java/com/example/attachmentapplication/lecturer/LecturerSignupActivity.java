package com.example.attachmentapplication.lecturer;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.attachmentapplication.R;
import com.example.attachmentapplication.model.UserProfilee;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.firestore.FirebaseFirestore;

public class LecturerSignupActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private EditText editTextEmail;  // Declare EditText globally for error handling

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecturer_signup);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        editTextEmail = findViewById(R.id.editTextEmail);  // Initialize editTextEmail globally
        EditText editTextPassword = findViewById(R.id.editTextPassword);
        EditText editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);

        Button buttonSignup = findViewById(R.id.buttonSignup);
        TextView textLoginLink = findViewById(R.id.textLoginLink);
        buttonSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle signup logic
                String email = editTextEmail.getText().toString().trim();
                String password = editTextPassword.getText().toString().trim();
                String confirmPassword = editTextConfirmPassword.getText().toString().trim();

                // Check if any field is empty
                if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    Toast.makeText(LecturerSignupActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!password.equals(confirmPassword)) {
                    Toast.makeText(LecturerSignupActivity.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                    return;
                }

                mAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(LecturerSignupActivity.this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    Log.d("SignUp", "User signed up successfully");
                                    // Sign up success, send verification email
                                    sendVerificationEmail();
                                    // Save user role to Firestore
                                    saveUserRole("lecturer");
                                } else {
                                    // Handle signup failure
                                    handleSignUpFailure(task.getException());
                                }
                            }
                        });
            }
        });

        textLoginLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Open login activity
                Intent intent = new Intent(LecturerSignupActivity.this, LecturerLoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void sendVerificationEmail() {
        mAuth.getCurrentUser().sendEmailVerification()
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            showToast("Verification email sent. Check your email to verify your account.");

                            // Proceed to login page after sending verification email
                            Intent intent = new Intent(LecturerSignupActivity.this, LecturerLoginActivity.class);
                            startActivity(intent);
                            finish(); // Finish current activity to prevent going back to signup page
                        } else {
                            showToast("Failed to send verification email. Check your internet connection.");
                        }
                    }
                });
    }



    private void saveUserRole(String role) {
        String uid = mAuth.getCurrentUser().getUid();
        UserProfilee userProfilee = new UserProfilee(uid, mAuth.getCurrentUser().getEmail(), role);
        FirebaseFirestore.getInstance().collection("users").document(uid).set(userProfilee.toMap());
    }

    private void handleSignUpFailure(Exception exception) {
        try {
            throw exception;
        } catch (FirebaseAuthWeakPasswordException e) {
            showToast("Weak Password");
        } catch (FirebaseAuthUserCollisionException e) {
            showToast("User with this email already exists");
        } catch (Exception e) {
            showToast("Signup failed");

            // Check for invalid email format
            if (isInvalidEmailFormat(e.getMessage())) {
                showToast("Invalid Email Format");
                editTextEmail.setError("Invalid Email Format");  // Set error message
            }
        }
    }

    private void showToast(String message) {
        Toast.makeText(LecturerSignupActivity.this, message, Toast.LENGTH_SHORT).show();
    }

    private boolean isInvalidEmailFormat(String errorMessage) {
        // Use a regular expression to check for a valid email format
        String emailFormatRegex = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";
        return errorMessage != null && errorMessage.matches(emailFormatRegex);
    }
}
