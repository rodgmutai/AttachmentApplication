package com.example.attachmentapplication.admin;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attachmentapplication.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class StudentFragmentAdmin extends Fragment {

    private FirebaseFirestore firestore;
    private List<StudentData> studentList;
    private StudentAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_student_admin, container, false);

        // Initialize Firestore
        firestore = FirebaseFirestore.getInstance();

        // Initialize the list to store student details
        studentList = new ArrayList<>();

        // Initialize the RecyclerView and Adapter
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewStudents);
        adapter = new StudentAdapter(studentList);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
        recyclerView.setAdapter(adapter);

        // Retrieve students from Firestore
        retrieveStudents();

        return view;
    }

    private void retrieveStudents() {
        firestore.collection("users")
                .whereEqualTo("role", "student")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    // Clear the list before adding new students
                    studentList.clear();

                    // Iterate through the documents and add them to the list
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        StudentData studentData = document.toObject(StudentData.class);
                        studentList.add(studentData);
                        Log.d("StudentFragmentAdmin", "Student: " + studentData.toString());
                    }

                    // Notify the adapter of the data change
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {

                    Log.e("StudentFragmentAdmin", "Error retrieving students", e);
                    // You might want to log the error or show a toast message
                });
    }
}