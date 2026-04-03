package com.example.attachmentapplication;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class LecturerDetailsActivity extends AppCompatActivity {

    private static final String TAG = "LecturerDetailsActivity";
    private TextView firstNameTextView, lastNameTextView, phoneNumberTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecturer_details);

        // Initialize views
        firstNameTextView = findViewById(R.id.firstNameTextView);
        lastNameTextView = findViewById(R.id.lastNameTextView);
        phoneNumberTextView = findViewById(R.id.phoneNumberTextView);

        // Get the current user ID
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String studentUid = currentUser.getUid();

            // Call the method to fetch and display lecturer details
            fetchLecturerDetails(studentUid);
        } else {
            // Handle the case where the user is not logged in
            Log.e(TAG, "User not logged in");
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
        }
    }
    private void fetchLecturerDetails(String studentUid) {
        FirebaseFirestore.getInstance().collection("lecstudent")
                .document(studentUid)
                .collection("lecturers")
                .limit(1)  // Limit to one document since there should be only one document per student
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            QuerySnapshot querySnapshot = task.getResult();
                            if (querySnapshot != null && !querySnapshot.isEmpty()) {
                                // Assuming there is only one document, get the first one
                                DocumentSnapshot lecturerDocument = querySnapshot.getDocuments().get(0);

                                // Get lecturer details
                                String firstName = lecturerDocument.getString("firstName");
                                String lastName = lecturerDocument.getString("lastName");
                                String phoneNumber = lecturerDocument.getString("phoneNumber");

                                // Display lecturer details
                                displayLecturerDetails(firstName, lastName, phoneNumber);
                            } else {
                                // Handle case where the lecturer document doesn't exist
                                Log.d(TAG, "Lecturer document not found");
                                Toast.makeText(LecturerDetailsActivity.this, "Lecturer document not found", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            // Handle failure in retrieving lecturer details
                            Log.e(TAG, "Failed to retrieve lecturer details", task.getException());
                            Toast.makeText(LecturerDetailsActivity.this, "Failed to retrieve lecturer details", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }


    private void displayLecturerDetails(String firstName, String lastName, String phoneNumber) {
        // Display lecturer details in TextViews or any other UI components
        firstNameTextView.setText("First Name: " + firstName);
        lastNameTextView.setText("Last Name: " + lastName);
        phoneNumberTextView.setText("Phone Number: " + phoneNumber);
    }
}
