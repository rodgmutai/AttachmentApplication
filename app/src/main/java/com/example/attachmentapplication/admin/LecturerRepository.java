package com.example.attachmentapplication.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class LecturerRepository {

    private MutableLiveData<List<LecturerData>> allLecturers;
    private FirebaseFirestore firestore;

    public LecturerRepository() {
        allLecturers = new MutableLiveData<>();
        firestore = FirebaseFirestore.getInstance();
        retrieveLecturers();
    }

    public LiveData<List<LecturerData>> getAllLecturers() {
        return allLecturers;
    }

    private void retrieveLecturers() {
        firestore.collection("users")
                .whereEqualTo("role", "lecturer")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<LecturerData> lecturerList = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        LecturerData lecturerData = document.toObject(LecturerData.class);
                        lecturerList.add(lecturerData);
                    }
                    allLecturers.setValue(lecturerList);
                })
                .addOnFailureListener(e -> {

                });
    }
}
