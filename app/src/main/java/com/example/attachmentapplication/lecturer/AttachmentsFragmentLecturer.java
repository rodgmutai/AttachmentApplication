package com.example.attachmentapplication.lecturer;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attachmentapplication.R;
import com.example.attachmentapplication.student.AttachmentDetails;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class AttachmentsFragmentLecturer extends Fragment {

    private List<AttachmentDetails> attachmentList;
    private AttachmentLecturerAdapter adapter;
    private String uid; // Assuming LecturerData has a field named uid

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Initialize the list to store attachment details
        attachmentList = new ArrayList<>();
        // Get the UID of the logged-in user
        uid = getLoggedInUserUid();
        // Initialize the RecyclerView Adapter
        adapter = new AttachmentLecturerAdapter(requireContext(), attachmentList);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_attachments_lecturer, container, false);

        // Initialize the RecyclerView
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewLecturerAttachments);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        // Retrieve attachments from Firestore
        retrieveAttachments();

        return view;
    }

    // Retrieve Attachments from Firebase
    private void retrieveAttachments() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Reference to the "assignments" collection for the logged-in user
        CollectionReference assignmentsCollection = db.collection("assignments")
                .document(uid)
                .collection("attachments");


        assignmentsCollection.get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        attachmentList.clear();
                        for (DocumentSnapshot document : task.getResult()) {
                            AttachmentDetails attachment = document.toObject(AttachmentDetails.class);
                            attachmentList.add(attachment);
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Log.e("AttachmentsFragment", "Error getting attachments: ", task.getException());
                    }
                });
    }

    // Get the UID of the logged-in user
    private String getLoggedInUserUid() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            return user.getUid();
        } else {
            // Handle the case when the user is not logged in
            Log.e("AttachmentsFragment", "User is not logged in");
            return "";
        }
    }
}
