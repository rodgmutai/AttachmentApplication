package com.example.attachmentapplication.student;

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
import com.google.firebase.auth.FirebaseAuthWebException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class StudentSignupActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_signup);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        EditText editTextEmail = findViewById(R.id.editTextEmail);
        EditText editTextPassword = findViewById(R.id.editTextPassword);
        EditText editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);

        Button buttonSignup = findViewById(R.id.buttonSignup);
        TextView textLoginLink = findViewById(R.id.textLoginLink);

        // Set click listeners
        buttonSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle signup logic
                String email = editTextEmail.getText().toString().trim();
                String password = editTextPassword.getText().toString().trim();
                String confirmPassword = editTextConfirmPassword.getText().toString().trim();

                // Check if any field is empty
                if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                    Toast.makeText(StudentSignupActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!password.equals(confirmPassword)) {
                    Toast.makeText(StudentSignupActivity.this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                    return;
                }

                mAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(StudentSignupActivity.this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                // Inside the onComplete method of createUserWithEmailAndPassword
                                if (task.isSuccessful()) {
                                    Log.d("SignUp", "User signed up successfully");
                                    // Sign up success, send verification email
                                    sendVerificationEmail();
                                    // Save user role to Firestore
                                    saveUserRole("student");
                                } else {
                                    // If sign up fails, display a message to the user.
                                    try {
                                        throw task.getException();
                                    } catch (FirebaseAuthWeakPasswordException e) {
                                        Log.e("SignUp", "Weak Password", e);
                                        Toast.makeText(StudentSignupActivity.this, "Weak Password", Toast.LENGTH_SHORT).show();
                                    } catch (FirebaseAuthUserCollisionException e) {
                                        Log.e("SignUp", "User with this email already exists", e);
                                        Toast.makeText(StudentSignupActivity.this, "User with this email already exists", Toast.LENGTH_SHORT).show();
                                    } catch (FirebaseAuthWebException e) {
                                        Log.e("SignUp", "FirebaseAuthWebException: " + e.getMessage(), e);
                                        String errorMessage = e.getMessage(); // Retrieve the error message
                                        Toast.makeText(StudentSignupActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                                    } catch (Exception e) {
                                        Log.e("SignUp", "Signup failed", e);
                                        Toast.makeText(StudentSignupActivity.this, "Signup failed", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }
                        });
            }
        });

        textLoginLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Open login activity
                Intent intent = new Intent(StudentSignupActivity.this, StudentLoginActivity.class);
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
                            Toast.makeText(StudentSignupActivity.this,
                                    "Verification email sent. Check your email to verify your account.",
                                    Toast.LENGTH_LONG).show();
                            Intent intent = new Intent(StudentSignupActivity.this, StudentLoginActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(StudentSignupActivity.this,
                                    "Failed to send verification email. Check your internet connection.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
    private void checkEmailVerification() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            if (user.isEmailVerified()) {
                // User is verified, proceed to login page
                Intent intent = new Intent(StudentSignupActivity.this, StudentLoginActivity.class);
                startActivity(intent);
                finish(); // Finish current activity to prevent going back to signup page
            } else {
                // User is not verified, display a message and stay on the signup page
                Toast.makeText(StudentSignupActivity.this, "Please verify your email before logging in", Toast.LENGTH_SHORT).show();
            }
        }
    }


    private void saveUserRole(String role) {
        String uid = mAuth.getCurrentUser().getUid();
        UserProfilee userProfilee = new UserProfilee(uid, mAuth.getCurrentUser().getEmail(), role);
        FirebaseFirestore.getInstance().collection("users").document(uid).set(userProfilee.toMap());
    }
}
