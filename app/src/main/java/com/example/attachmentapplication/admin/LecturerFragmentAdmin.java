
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

public class LecturerFragmentAdmin extends Fragment {

    private FirebaseFirestore firestore;
    private List<LecturerData> lecturerList;
    private LecturerAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lecturer_admin, container, false);


        firestore = FirebaseFirestore.getInstance();


        lecturerList = new ArrayList<>();

        // Initialize the RecyclerView and Adapter
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewLecturers);
        adapter = new LecturerAdapter(lecturerList);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
        recyclerView.setAdapter(adapter);


        retrieveLecturers();

        return view;
    }

    private void retrieveLecturers() {
        firestore.collection("users")
                .whereEqualTo("role", "lecturer")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    // Clear the list before adding new lecturers
                    lecturerList.clear();

                    // Iterate through the documents and add them to the list
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        LecturerData lecturerData = document.toObject(LecturerData.class);
                        lecturerList.add(lecturerData);
                        Log.d("LecturerFragmentAdmin", "Lecturer: " + lecturerData.toString());
                    }


                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {

                    Log.e("LecturerFragmentAdmin", "Error retrieving lecturers", e);

                });
    }
}
