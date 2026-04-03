package com.example.attachmentapplication.student;

import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.text.Spanned;
import android.util.Log;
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

import java.util.HashMap;
import java.util.Map;

public class UpdateProfileActivity extends AppCompatActivity {

    private static final int MAX_NAME_LENGTH = 20;
    private static final int MAX_PHONE_NUMBER_LENGTH = 12;

    private EditText firstNameEditText;
    private EditText lastNameEditText;
    private EditText registrationNumberEditText;
    private EditText phoneNumberEditText;
    private Button saveButton;

    private FirebaseFirestore firestore;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_profile);

        firestore = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        firstNameEditText = findViewById(R.id.editTextFirstName);
        lastNameEditText = findViewById(R.id.editTextLastName);
        registrationNumberEditText = findViewById(R.id.editTextRegistrationNumber);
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
        firstNameEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_NAME_LENGTH)});
        lastNameEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_NAME_LENGTH)});
        registrationNumberEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_NAME_LENGTH)});
        phoneNumberEditText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_PHONE_NUMBER_LENGTH)});

    }

    private void saveUserProfile() {
        String firstName = firstNameEditText.getText().toString().trim();
        String lastName = lastNameEditText.getText().toString().trim();
        String newRegistrationNumber = registrationNumberEditText.getText().toString().trim();
        String newPhoneNumber = phoneNumberEditText.getText().toString().trim();

        // Check if any field is empty
        if (firstName.isEmpty() || lastName.isEmpty() || newRegistrationNumber.isEmpty() || newPhoneNumber.isEmpty()) {
            Toast.makeText(UpdateProfileActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        UserProfile userProfile = new UserProfile(
                currentUser.getUid(),
                currentUser.getEmail(),
                firstName,
                lastName,
                newRegistrationNumber,
                newPhoneNumber  // Use the new phone number
        );

        // Log the values to check if they are correct
        Log.d("UpdateProfileActivity", "UserProfile: " + userProfile.toString());

        // Save user profile to Firestore
        saveUserProfileToFirestore(userProfile);

        // Update registration number and phone number in attachment details
        updateAttachmentDetails(newRegistrationNumber, newPhoneNumber);
    }




    private void saveUserProfileToFirestore(UserProfile userProfile) {
        DocumentReference userRef = firestore.collection("users").document(currentUser.getUid());

        userRef.set(userProfile)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Profile saved successfully
                        Toast.makeText(UpdateProfileActivity.this, "Profile saved successfully", Toast.LENGTH_SHORT).show();
                        finish(); // Close the activity
                    } else {
                        // Error saving profile
                        // Handle error or show a message to the user
                        Toast.makeText(UpdateProfileActivity.this, "Error saving profile", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateAttachmentDetails(String newRegistrationNumber, String newPhoneNumber) {
        // Log the UID to check if it's correct
        Log.d("UpdateProfileActivity", "UID: " + currentUser.getUid());

        // Update registration number and phone number in user profile
        DocumentReference userRef = firestore.collection("users").document(currentUser.getUid());
        userRef.update("registrationNumber", newRegistrationNumber)
                .addOnSuccessListener(aVoid -> {
                    // Successfully updated registration number in user profile

                    // Log success for user profile update
                    Log.d("UpdateProfileActivity", "User profile update success");

                    // Update registration number and phone number in attachments
                    DocumentReference attachmentRef = firestore.collection("users")
                            .document(currentUser.getUid())
                            .collection("attachments")
                            .document("attachment_details");

                    Map<String, Object> updates = new HashMap<>();
                    updates.put("registrationNumber", newRegistrationNumber);
                    updates.put("phoneNumber", newPhoneNumber);

                    attachmentRef.update(updates)
                            .addOnSuccessListener(aVoid1 -> {
                                // Successfully updated registration number and phone number in attachment details
                                Toast.makeText(UpdateProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();

                                // Log success for attachment details update
                                Log.d("UpdateProfileActivity", "Attachment details update success");
                            })
                            .addOnFailureListener(e -> {
                                // Handle error updating registration number and phone number in attachment details
                                Toast.makeText(UpdateProfileActivity.this, "Error updating profile details in attachment", Toast.LENGTH_SHORT).show();

                                // Log failure for attachment details update
                                Log.e("UpdateProfileActivity", "Error updating profile details in attachment", e);
                            });
                })
                .addOnFailureListener(e -> {
                    // Handle error updating registration number in user profile
                    Toast.makeText(UpdateProfileActivity.this, "Error updating registration number in user profile", Toast.LENGTH_SHORT).show();

                    // Log failure for user profile update
                    Log.e("UpdateProfileActivity", "Error updating registration number in user profile", e);
                });
    }
}
