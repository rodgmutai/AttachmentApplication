package com.example.attachmentapplication.student;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.attachmentapplication.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class DashboardFragment extends Fragment {

    private TextView textStatus, firstNameTextView, lastNameTextView, phoneNumberTextView;
    private View cardView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        // Initialize views
        textStatus = view.findViewById(R.id.textStatus);
        cardView = view.findViewById(R.id.cardView);
        firstNameTextView = view.findViewById(R.id.firstNameTextView);
        lastNameTextView = view.findViewById(R.id.lastNameTextView);
        phoneNumberTextView = view.findViewById(R.id.phoneNumberTextView);

        // Check user attachment details and update the UI accordingly
        fetchIsAccessedFromFirestore();
        // Always fetch lecturer details
        fetchLecturerDetails();

        return view;
    }

    private void fetchIsAccessedFromFirestore() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            String userId = currentUser.getUid();
            CollectionReference attachmentsCollection = FirebaseFirestore.getInstance()
                    .collection("assignments")
                    .document("ydrP7saSsReFEzlMEYRtlmDNgQR2")
                    .collection("attachments");

            // Now, you can query the specific attachment for the current user
            attachmentsCollection.document(userId).get()
                    .addOnCompleteListener(attachmentTask -> {
                        if (attachmentTask.isSuccessful()) {
                            DocumentSnapshot attachmentDocument = attachmentTask.getResult();
                            if (attachmentDocument != null && attachmentDocument.exists()) {
                                // Check if the accessed field is true for the current attachment
                                boolean isAccessed = attachmentDocument.getBoolean("accessed");

                                // Update UI based on whether the attachment is accessed for the current user
                                updateUI(isAccessed);
                            } else {
                                // Handle case where the attachment document doesn't exist
                                Toast.makeText(getContext(), "Attachment document not found", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            // Handle attachment query failure
                            Toast.makeText(getContext(), "Attachment query failed", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private void fetchLecturerDetails() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            String studentUid = currentUser.getUid();
            FirebaseFirestore.getInstance().collection("lecstudent")
                    .document(studentUid)
                    .collection("lecturers")
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            if (!task.getResult().isEmpty()) {
                                DocumentSnapshot lecturerDocument = task.getResult().getDocuments().get(0);

                                // Get lecturer details
                                String firstName = lecturerDocument.getString("firstName");
                                String lastName = lecturerDocument.getString("lastName");
                                String phoneNumber = lecturerDocument.getString("phoneNumber");

                                // Display lecturer details
                                displayLecturerDetails(firstName, lastName, phoneNumber);
                            } else {
                                // Handle case where the lecturer document doesn't exist
                                Toast.makeText(getContext(), "Lecturer document not found", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            // Handle failure in retrieving lecturer details
                            Toast.makeText(getContext(), "Failed to retrieve lecturer details", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private void displayLecturerDetails(String firstName, String lastName, String phoneNumber) {
        // Display lecturer details in TextViews or any other UI components
        firstNameTextView.setText("First Name: " + firstName);
        lastNameTextView.setText("Last Name: " + lastName);
        phoneNumberTextView.setText("Phone Number: " + phoneNumber);
    }

    private void updateUI(boolean isAccessed) {
        // Update the UI based on whether the lecturer document is accessed
        if (isAccessed) {
            // Document is accessed, update UI accordingly
            // For example, change background color of cardView
            cardView.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.pink));
            textStatus.setText("Assessed");
            textStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
        } else {
            // Document is not accessed, update UI accordingly
            // For example, change background color of cardView
            cardView.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.colorPrimary));
            textStatus.setText("Not Assessed");
            textStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
        }
    }
}
