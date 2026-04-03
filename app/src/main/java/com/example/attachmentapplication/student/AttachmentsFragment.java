package com.example.attachmentapplication.student;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.attachmentapplication.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class AttachmentsFragment extends Fragment {

    private static final String USERS_COLLECTION = "users";
    private static final String ATTACHMENTS_COLLECTION = "attachments";
    private static final String ATTACHMENT_DETAILS_DOCUMENT = "attachment_details";

    private TextView textViewCompanyName;
    private TextView textViewCounty;
    private TextView textViewTown;
    private TextView textViewLocation;

    private Button buttonEditDetails;
    private Button buttonPinLocation;
    private FirebaseFirestore firestore;
    private FirebaseUser currentUser;

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_attachments, container, false);

        textViewCompanyName = view.findViewById(R.id.textViewCompanyName);
        textViewCounty = view.findViewById(R.id.textViewCounty);
        textViewTown = view.findViewById(R.id.textViewTown);
        textViewLocation = view.findViewById(R.id.textViewLocation);
        buttonEditDetails = view.findViewById(R.id.buttonEditDetails);

        firestore = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        buttonEditDetails.setOnClickListener(v -> navigateToEditDetails());
        buttonPinLocation = view.findViewById(R.id.btnLocation);
        // Display saved details if available

        buttonPinLocation.setOnClickListener(v -> navigateToMapActivity());

        displaySavedDetails();

        return view;
    }

    private void saveData() {
        String companyName = textViewCompanyName.getText().toString();
        String county = textViewCounty.getText().toString();
        String town = textViewTown.getText().toString();
        String location = textViewLocation.getText().toString();

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            String currentUserUid = currentUser.getUid();
            AttachmentDetails attachmentDetails = new AttachmentDetails(currentUserUid, town, county, companyName, location);

            // Save to Firebase
            saveToFirestore(attachmentDetails);

            // Display saved details
            displaySavedDetails();
        } else {
            // Handle the case where the user is not authenticated
            // You might want to redirect the user to the login screen or take appropriate action
        }
    }


    private void saveToFirestore(AttachmentDetails attachmentDetails) {
        if (currentUser != null) {
            firestore.collection(USERS_COLLECTION)
                    .document(currentUser.getUid())
                    .collection(ATTACHMENTS_COLLECTION)
                    .document(ATTACHMENT_DETAILS_DOCUMENT)
                    .set(attachmentDetails);
        }
    }


    private void displaySavedDetails() {
        DocumentReference attachmentRef = firestore.collection(USERS_COLLECTION)
                .document(currentUser.getUid())
                .collection(ATTACHMENTS_COLLECTION)
                .document(ATTACHMENT_DETAILS_DOCUMENT);

        attachmentRef.addSnapshotListener((value, error) -> {
            if (error != null) {
                // Handle error
                return;
            }

            if (value != null && value.exists()) {
                AttachmentDetails attachmentDetails = value.toObject(AttachmentDetails.class);
                if (attachmentDetails != null) {
                    updateUI(attachmentDetails);
                }
            }
        });
    }

    private void updateUI(AttachmentDetails attachmentDetails) {
        textViewCompanyName.setText("Company Name: " + attachmentDetails.getCompanyName());
        textViewCounty.setText("County: " + attachmentDetails.getCounty());
        textViewTown.setText("Town: " + attachmentDetails.getTown());
        textViewLocation.setText("Location: " + attachmentDetails.getLocation());
        buttonEditDetails.setVisibility(View.VISIBLE);
    }

    private void navigateToEditDetails() {
        Intent intent = new Intent(getActivity(), EditDetailsActivity.class);
        startActivity(intent);
    }
    private void navigateToMapActivity() {
        Intent intent = new Intent(getActivity(), MapActivity.class);
        startActivity(intent);
    }
}
