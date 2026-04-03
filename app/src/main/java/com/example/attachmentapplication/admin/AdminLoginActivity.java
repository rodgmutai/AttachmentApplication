package com.example.attachmentapplication.admin;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.attachmentapplication.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

            public class AdminLoginActivity extends AppCompatActivity {
                private FirebaseAuth mAuth;
                private Button buttonLogin;


                public static final String PREF_NAME = "MyPrefs";
                public static final String KEY_LOGGED_IN = "loggedIn";

                @Override
                protected void onCreate(Bundle savedInstanceState) {
                    super.onCreate(savedInstanceState);
                    setContentView(R.layout.activity_admin_login);


                    // Initialize Firebase Auth
                mAuth = FirebaseAuth.getInstance();

                EditText editTextEmailLogin = findViewById(R.id.editTextEmailLogin);
                EditText editTextPasswordLogin = findViewById(R.id.editTextPasswordLogin);
                buttonLogin = findViewById(R.id.buttonLogin);


                // Check if the user is already logged in
                if (isLoggedIn()) {
                    // If logged in, redirect to the home activity
                    redirectToHome();
                    return;
                }

                buttonLogin.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // Handle login button click
                        String email = editTextEmailLogin.getText().toString().trim();
                        String password = editTextPasswordLogin.getText().toString().trim();

                        mAuth.signInWithEmailAndPassword(email, password)
                                .addOnCompleteListener(com.example.attachmentapplication.admin.AdminLoginActivity.this, new OnCompleteListener<AuthResult>() {
                                    @Override
                                    public void onComplete(@NonNull Task<AuthResult> task) {
                                        if (task.isSuccessful()) {
                                            // Save login status
                                            saveLoginStatus(true);

                                            // Fetch user role from Firestore
                                            FirebaseUser user = mAuth.getCurrentUser();
                                            if (user != null) {
                                                checkUserRoleAndRedirect(user.getUid());
                                            }
                                        } else {

                                            Toast.makeText(AdminLoginActivity.this, "Authentication failed.", Toast.LENGTH_SHORT).show();

                                            if (task.getException() != null) {
                                                String errorMessage = task.getException().getMessage();

                                                if (errorMessage != null) {
                                                    if (errorMessage.contains("invalid email")) {
                                                        // Invalid email
                                                        editTextEmailLogin.setError("Invalid email");
                                                        editTextEmailLogin.requestFocus(); // Set focus to the email field
                                                        int colorError = ContextCompat.getColor(AdminLoginActivity.this, R.color.colorError);
                                                        editTextEmailLogin.setTextColor(colorError); // Set text color to red
                                                    } else if (errorMessage.contains("invalid password")) {
                                                        // Invalid password
                                                        editTextPasswordLogin.setError("Invalid password");
                                                        editTextPasswordLogin.requestFocus(); // Set focus to the password field
                                                        int colorError = ContextCompat.getColor(AdminLoginActivity.this, R.color.colorError);
                                                        editTextPasswordLogin.setTextColor(colorError); // Set text color to red
                                                    }
                                                }
                                            }
                                        }
                                    }
                                });
                    }
                });


            }

            public boolean isLoggedIn() {
                SharedPreferences sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
                return sharedPreferences.getBoolean(KEY_LOGGED_IN, false);
            }

            private void saveLoginStatus(boolean isLoggedIn) {
                SharedPreferences sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putBoolean(KEY_LOGGED_IN, isLoggedIn);
                editor.apply();
            }

                private void checkUserRoleAndRedirect(String uid) {
                    FirebaseFirestore.getInstance().collection("users").document(uid)
                            .get()
                            .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                                    if (task.isSuccessful()) {
                                        DocumentSnapshot document = task.getResult();
                                        if (document != null && document.exists()) {
                                            String role = document.getString("role");
                                            if ("admin".equalsIgnoreCase(role)) {
                                                // Save user type in SharedPreferences
                                                saveUserType("admin");

                                                // Show success message
                                                Toast.makeText(AdminLoginActivity.this, "Login successful", Toast.LENGTH_LONG).show();

                                                // Redirect to home activity
                                                Intent intent = new Intent(AdminLoginActivity.this, HomeActivityAdmin.class);
                                                startActivity(intent);
                                                finish();
                                            } else {
                                                // Handle other roles or show an error message
                                                Toast.makeText(AdminLoginActivity.this, "Invalid role", Toast.LENGTH_SHORT).show();
                                            }
                                        }
                                    }
                                }
                            });
                }

                private void saveUserType(String userType) {
                // Save user type in SharedPreferences
                SharedPreferences sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("userType", userType);
                editor.apply();
            }

            private void redirectToHome() {
                // Get the user type and redirect accordingly
                SharedPreferences sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
                String userType = sharedPreferences.getString("userType", "");

                if ("admin".equalsIgnoreCase(userType)) {
                    Intent intent = new Intent(com.example.attachmentapplication.admin.AdminLoginActivity.this, HomeActivityAdmin.class);
                    startActivity(intent);
                    finish();
                } else {
                    // Handle other user types if needed
                    // You can add more conditions for "lecturer" and "admin" here
                }
            }


    }
