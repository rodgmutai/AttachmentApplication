package com.example.attachmentapplication.student;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.attachmentapplication.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class StudentLoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private Button buttonLogin;
    private TextView textForgotPasswordLink;
    private TextView signuplink;

    public static final String PREF_NAME = "MyPrefs";
    public static final String KEY_LOGGED_IN = "loggedIn";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_login);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        EditText editTextEmailLogin = findViewById(R.id.editTextEmailLogin);
        EditText editTextPasswordLogin = findViewById(R.id.editTextPasswordLogin);
        buttonLogin = findViewById(R.id.buttonLogin);
        textForgotPasswordLink = findViewById(R.id.textForgotPasswordLink);
        signuplink=findViewById(R.id.signuplink);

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

                if (TextUtils.isEmpty(email) || !isValidEmail(email)) {
                    editTextEmailLogin.setError("Invalid email");
                    editTextEmailLogin.requestFocus();
                    return;
                }

                if (TextUtils.isEmpty(password)) {
                    editTextPasswordLogin.setError("Invalid password");
                    editTextPasswordLogin.requestFocus();
                    return;
                }

                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(StudentLoginActivity.this, new OnCompleteListener<AuthResult>() {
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
                                    // If sign in fails, display a message to the user based on the exception
                                    Exception exception = task.getException();
                                    if (exception instanceof FirebaseAuthInvalidUserException) {
                                        // Email doesn't exist
                                        if (((FirebaseAuthInvalidUserException) exception).getErrorCode().equals("ERROR_USER_NOT_FOUND")) {
                                            Toast.makeText(StudentLoginActivity.this, "Email does not exist", Toast.LENGTH_SHORT).show();
                                        }
                                    } else if (exception instanceof FirebaseAuthInvalidCredentialsException) {
                                        // Wrong password
                                        Toast.makeText(StudentLoginActivity.this, "Wrong password", Toast.LENGTH_SHORT).show();
                                    } else {
                                        // Other authentication failures
                                        Toast.makeText(StudentLoginActivity.this, "Authentication failed", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }
                        });


            }
        });

        textForgotPasswordLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle the "Forgot Password" link click
                showForgotPasswordDialog();
            }
        });

        signuplink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(StudentLoginActivity.this,StudentSignupActivity.class);
                startActivity(intent);
                finish();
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
                                if ("student".equalsIgnoreCase(role)) {
                                    // Save user type in SharedPreferences
                                    saveUserType("student");

                                    // Show success message
                                    Toast.makeText(StudentLoginActivity.this, "Login successful", Toast.LENGTH_LONG).show();

                                    // Redirect to home activity
                                    Intent intent = new Intent(StudentLoginActivity.this, HomeActivityStudent.class);
                                    startActivity(intent);
                                    finish();
                                } else {
                                    // Handle other roles or show an error message
                                    Toast.makeText(StudentLoginActivity.this, "Invalid role", Toast.LENGTH_SHORT).show();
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

    private void showForgotPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_forgot_password, null);
        builder.setView(view);

        EditText editTextEmail = view.findViewById(R.id.editTextForgotPasswordEmail);
        Button buttonResetPassword = view.findViewById(R.id.buttonResetPassword);

        AlertDialog dialog = builder.create();

        buttonResetPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle the "Reset Password" button click
                String email = editTextEmail.getText().toString().trim();
                if (!email.isEmpty()) {
                    sendPasswordResetEmail(email, dialog);
                } else {
                    Toast.makeText(StudentLoginActivity.this, "Please enter your email", Toast.LENGTH_SHORT).show();
                }
            }
        });

        dialog.show();
    }

    private void sendPasswordResetEmail(String email, AlertDialog dialog) {
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(StudentLoginActivity.this, "Password reset email sent", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        } else {
                            Toast.makeText(StudentLoginActivity.this, "Failed to send reset email", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void redirectToHome() {
        // Get the user type and redirect accordingly
        SharedPreferences sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        String userType = sharedPreferences.getString("userType", "");

        if ("student".equalsIgnoreCase(userType)) {
            Intent intent = new Intent(StudentLoginActivity.this, HomeActivityStudent.class);
            startActivity(intent);
            finish();
        } else {
            // Handle other user types if needed
            // You can add more conditions for "lecturer" and "admin" here
        }
    }

    private boolean isValidEmail(String email) {
        // Add your email validation logic here
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
}
