package com.example.attachmentapplication.admin;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.attachmentapplication.student.AttachmentDetails;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class AttachmentRepository {

    private MutableLiveData<List<AttachmentDetails>> allAttachments;
    private FirebaseFirestore firestore;

    public AttachmentRepository() {
        allAttachments = new MutableLiveData<>();
        firestore = FirebaseFirestore.getInstance();
        retrieveAllAttachments("ydrP7saSsReFEzlMEYRtlmDNgQR2");
    }

    public LiveData<List<AttachmentDetails>> getAllAttachments() {
        return allAttachments;
    }

    private void retrieveAllAttachments(String assignmentId) {
        List<AttachmentDetails> attachmentList = new ArrayList<>();

        firestore.collection("assignments")
                .document(assignmentId)
                .collection("attachments")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (DocumentSnapshot document : task.getResult()) {
                            AttachmentDetails attachment = document.toObject(AttachmentDetails.class);
                            attachmentList.add(attachment);
                        }
                        // Update LiveData with all attachments
                        allAttachments.postValue(new ArrayList<>(attachmentList));
                    } else {
                        Log.e("AttachmentRepository", "Error getting attachment documents: ", task.getException());
                    }
                });
    }
}
