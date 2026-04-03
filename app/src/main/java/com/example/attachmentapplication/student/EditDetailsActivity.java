package com.example.attachmentapplication.student;

import android.os.Bundle;
import android.text.InputFilter;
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

public class EditDetailsActivity extends AppCompatActivity {

    private static final int MAX_FIELD_LENGTH = 20;

    private EditText editTextCompanyName;
    private EditText editTextCounty;
    private EditText editTextTown;
    private EditText editTextLocation;
    private Button buttonSave;

    private FirebaseFirestore firestore;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_details);

        firestore = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        editTextCompanyName = findViewById(R.id.editTextCompanyName);
        editTextCounty = findViewById(R.id.editTextCounty);
        editTextTown = findViewById(R.id.editTextTown);
        editTextLocation = findViewById(R.id.editTextLocation);
        buttonSave = findViewById(R.id.buttonSave);

        // Set filters for character limits
        setCharacterLimits();
        setAlphabeticInputFilters();

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveData();
            }
        });

        // Load existing details if available
        loadExistingDetails();
    }
    private void setAlphabeticInputFilters() {
        // Allow only alphabets for county, town, and location
        editTextCounty.setFilters(new InputFilter[]{new InputFilter() {
            @Override
            public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                if (source != null && !source.toString().matches("[a-zA-Z ]*")) {
                    return "";
                }
                return null;
            }
        }});

        editTextTown.setFilters(new InputFilter[]{new InputFilter() {
            @Override
            public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                if (source != null && !source.toString().matches("[a-zA-Z ]*")) {
                    return "";
                }
                return null;
            }
        }});

        editTextLocation.setFilters(new InputFilter[]{new InputFilter() {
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
        editTextCompanyName.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_FIELD_LENGTH)});
        editTextCounty.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_FIELD_LENGTH)});
        editTextTown.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_FIELD_LENGTH)});
        editTextLocation.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_FIELD_LENGTH)});
    }

    private void saveData() {
        String companyName = editTextCompanyName.getText().toString().trim();
        String county = editTextCounty.getText().toString().trim();
        String town = editTextTown.getText().toString().trim();
        String location = editTextLocation.getText().toString().trim();

        AttachmentDetails attachmentDetails = new AttachmentDetails(currentUser.getUid(), town, county, companyName, location);

        // Save to Firebase
        saveToFirestore(attachmentDetails);

        // Show success message
        Toast.makeText(EditDetailsActivity.this, "Details saved successfully", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void saveToFirestore(AttachmentDetails attachmentDetails) {
        if (currentUser != null) {
            DocumentReference attachmentDocRef = firestore.collection("users")
                    .document(currentUser.getUid())
                    .collection("attachments")
                    .document("attachment_details");

            attachmentDocRef.get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    if (task.getResult() != null && task.getResult().exists()) {
                        // Document exists, update specific fields
                        attachmentDocRef
                                .update(
                                        "town", attachmentDetails.getTown(),
                                        "county", attachmentDetails.getCounty(),
                                        "location", attachmentDetails.getLocation(),
                                        "companyName", attachmentDetails.getCompanyName()
                                )
                                .addOnSuccessListener(aVoid -> {
                                    // Handle success if needed
                                })
                                .addOnFailureListener(e -> {
                                    // Handle failure if needed
                                });
                    } else {
                        // Document doesn't exist, create a new one
                        firestore.collection("users")
                                .document(currentUser.getUid())
                                .collection("attachments")
                                .document("attachment_details")
                                .set(attachmentDetails)
                                .addOnSuccessListener(aVoid -> {
                                    // Handle success if needed
                                })
                                .addOnFailureListener(e -> {
                                    // Handle failure if needed
                                });
                    }
                } else {
                    // Handle failure if needed
                }
            });
        }
    }

    private void loadExistingDetails() {
        DocumentReference attachmentRef = firestore.collection("users")
                .document(currentUser.getUid())
                .collection("attachments")
                .document("attachment_details");

        attachmentRef.addSnapshotListener((value, error) -> {
            if (error != null) {
                // Handle error
                return;
            }

            if (value != null && value.exists()) {
                AttachmentDetails attachmentDetails = value.toObject(AttachmentDetails.class);
                if (attachmentDetails != null) {
                    editTextCompanyName.setText(attachmentDetails.getCompanyName());
                    editTextCounty.setText(attachmentDetails.getCounty());
                    editTextTown.setText(attachmentDetails.getTown());
                    editTextLocation.setText(attachmentDetails.getLocation());
                }
            }
        });
    }
}
