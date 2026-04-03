package com.example.attachmentapplication.admin;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attachmentapplication.R;
import com.example.attachmentapplication.student.AttachmentDetails;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AttachmentsAdminFragment extends Fragment {

    private static final String TAG = "AttachmentsAdminFragment";

    private FirebaseFirestore firestore;
    private List<AttachmentDetails> attachmentDetailsList;
    private AttachmentAdminAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_attachments_admin, container, false);

        // Initialize Firestore
        firestore = FirebaseFirestore.getInstance();

        // Initialize the list to store attachment details
        attachmentDetailsList = new ArrayList<>();


        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewAttachmentsAdmin);
        adapter = new AttachmentAdminAdapter(attachmentDetailsList);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
        recyclerView.setAdapter(adapter);

        // Retrieve attachments from Firestore
        retrieveAttachments();

        // Set up the assignment button
        setupAssignmentButton(view);

        return view;
    }

    private void retrieveAttachments() {
        firestore.collection("users")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    attachmentDetailsList.clear();


                    for (QueryDocumentSnapshot userDocument : queryDocumentSnapshots) {
                        // For each user, fetch attachments
                        String userId = userDocument.getId();
                        firestore.collection("users")
                                .document(userId)
                                .collection("attachments")
                                .get()
                                .addOnSuccessListener(attachmentSnapshots -> {
                                    // Iterate through the attachment documents and add them to the list
                                    for (QueryDocumentSnapshot attachmentDocument : attachmentSnapshots) {
                                        AttachmentDetails attachmentDetails = attachmentDocument.toObject(AttachmentDetails.class);
                                        attachmentDetailsList.add(attachmentDetails);
                                    }

                                    // Notify the adapter of the data change after fetching attachments for one user
                                    adapter.notifyDataSetChanged();
                                })
                                .addOnFailureListener(e -> {
                                    // Handle the failure for fetching attachments for one user
                                    Log.e(TAG, "Error retrieving attachments for user " + userId, e);
                                });
                    }

                    // Log the number of attachments retrieved for all users
                    Log.d(TAG, "Number of attachments retrieved: " + attachmentDetailsList.size());
                })
                .addOnFailureListener(e -> {
                    // Handle the failure for fetching all users
                    Log.e(TAG, "Error retrieving all users", e);
                });
    }

    private void setupAssignmentButton(View view) {
        Button assignButton = view.findViewById(R.id.buttonAssign);
        assignButton.setOnClickListener(v -> {
            List<AttachmentDetails> selectedAttachments = getSelectedAttachments();
            if (!selectedAttachments.isEmpty()) {
                // Navigate to AssignmentActivity and pass the selected attachments
                Intent intent = new Intent(requireActivity(), AssignmentActivity.class);
                intent.putParcelableArrayListExtra("selected_attachments", new ArrayList<>(selectedAttachments));
                startActivity(intent);
            } else {
                // Show a message that no attachments are selected
                Toast.makeText(requireContext(), "Select at least one attachment", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public List<AttachmentDetails> getSelectedAttachments() {
        List<AttachmentDetails> selectedAttachments = new ArrayList<>();
        for (AttachmentDetails attachment : attachmentDetailsList) {
            if (attachment.isSelected()) {
                selectedAttachments.add(attachment);
            }
        }

        // Add debugging log
        Log.d(TAG, "Number of selected attachments: " + selectedAttachments.size());

        return selectedAttachments;
    }


}
