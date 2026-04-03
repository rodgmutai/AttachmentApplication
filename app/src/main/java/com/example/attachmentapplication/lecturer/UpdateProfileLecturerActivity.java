package com.example.attachmentapplication.lecturer;

import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.text.Spanned;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.attachmentapplication.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class UpdateProfileLecturerActivity extends AppCompatActivity {

    private static final int MAX_ALPHANUMERIC_LENGTH = 20;
    private static final int MAX_PHONE_NUMBER_LENGTH = 12;

    private EditText firstNameEditText;
    private EditText lastNameEditText;
    private EditText lecturerIdEditText;
    private EditText phoneNumberEditText;
    private Button saveButton;

    private FirebaseFirestore firestore;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_profile_lecturer);

        firestore = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        firstNameEditText = findViewById(R.id.editTextFirstName);
        lastNameEditText = findViewById(R.id.editTextLastName);
        lecturerIdEditText = findViewById(R.id.editTextLecturerId);
        phoneNumberEditText = findViewById(R.id.editTextPhoneNumber);
        saveButton = findViewById(R.id.buttonSave);


        phoneNumberEditText.setInputType(InputType.TYPE_CLASS_NUMBER);
        // Set filters for character limits
        setCharacterLimits();
        setAlphabeticInputFilters();
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveUserProfile();
            }
        });
    }
    private void setAlphabeticInputFilters() {
        // Allow only alphabets for first and last names
        firstNameEditText.setFilters(new InputFilter[]{new InputFilter() {
            @Override
            public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                if (source != null && !source.toString().matches("[a-zA-Z ]*")) {
                    return "";
                }
                return null;
            }
        }});

        lastNameEditText.setFilters(new InputFilter[]{new InputFilter() {
            @Override
            public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                if (source != null && !source.toString().matches("[a-zA-Z ]*")) {
                    return "";
                }
                return null;
            }
        }});
    }
    private void setCharacterLimits() {
        // Set character limits for EditText fields
        firstNameEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_ALPHANUMERIC_LENGTH)});
        lastNameEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_ALPHANUMERIC_LENGTH)});
        lecturerIdEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_ALPHANUMERIC_LENGTH)});
        phoneNumberEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_PHONE_NUMBER_LENGTH)});
    }

    private void saveUserProfile() {
        String firstName = firstNameEditText.getText().toString().trim();
        String lastName = lastNameEditText.getText().toString().trim();
        String lecturerId = lecturerIdEditText.getText().toString().trim();
        String phoneNumber = phoneNumberEditText.getText().toString().trim();
        String role = "lecturer";  // Set the role for lecturer profiles

        // Check if any field is empty
        if (firstName.isEmpty() || lastName.isEmpty() || lecturerId.isEmpty() || phoneNumber.isEmpty()) {
            Toast.makeText(UpdateProfileLecturerActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        UserProfile userProfile = new UserProfile(
                currentUser.getUid(),
                currentUser.getEmail(),
                firstName,
                lastName,
                lecturerId,
                phoneNumber,
                role
        );

        saveToFirestore(userProfile);
    }

    private void saveToFirestore(UserProfile userProfile) {
        DocumentReference userRef = firestore.collection("users").document(currentUser.getUid());

        userRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                if (task.getResult().exists()) {
                    // Update the existing document
                    userRef.set(userProfile)
                            .addOnCompleteListener(this, updateTask -> {
                                if (updateTask.isSuccessful()) {
                                    Toast.makeText(UpdateProfileLecturerActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                                    finish(); // Close the activity
                                } else {
                                    Toast.makeText(UpdateProfileLecturerActivity.this, "Error updating profile", Toast.LENGTH_SHORT).show();
                                }
                            });
                } else {
                    // Document doesn't exist, create a new one
                    userRef.set(userProfile)
                            .addOnCompleteListener(this, updateTask -> {
                                if (updateTask.isSuccessful()) {
                                    Toast.makeText(UpdateProfileLecturerActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                                    finish(); // Close the activity
                                } else {
                                    Toast.makeText(UpdateProfileLecturerActivity.this, "Error updating profile", Toast.LENGTH_SHORT).show();
                                }
                            });
                }
            } else {
                // Handle the error
                Toast.makeText(UpdateProfileLecturerActivity.this, "Error checking document existence", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
