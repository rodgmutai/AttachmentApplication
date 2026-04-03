package com.example.attachmentapplication.admin;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.attachmentapplication.R;
import com.example.attachmentapplication.student.AttachmentDetails;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class AssignmentActivity extends AppCompatActivity {

    private Spinner lecturerSpinner;
    private TextView selectedStudentsTextView;
    private List<AttachmentDetails> selectedAttachments;
    private LecturerViewModel lecturerViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assignment);

        // Initialize views
        lecturerSpinner = findViewById(R.id.spinnerLecturer);
        selectedStudentsTextView = findViewById(R.id.textViewSelectedStudents);

        // Retrieve selected attachments from the intent
        selectedAttachments = getIntent().getParcelableArrayListExtra("selected_attachments");

        // Initialize ViewModel
        lecturerViewModel = new ViewModelProvider(this).get(LecturerViewModel.class);

        // Observe the lecturer list from ViewModel
        lecturerViewModel.getLecturerList().observe(this, lecturerList -> {
            if (lecturerList != null && !lecturerList.isEmpty()) {
                // Populate the lecturer spinner using data from the shared ViewModel
                populateLecturerSpinner(lecturerList);
            } else {
                // Handle case where no lecturers are available
            }
        });

        if (selectedAttachments != null && !selectedAttachments.isEmpty()) {
            // Display selected students in the TextView
            displaySelectedStudents();
        } else {

        }

        // Set click listener for the save button
        Button saveButton = findViewById(R.id.buttonSave);
        saveButton.setOnClickListener(v -> onSaveButtonClicked());
    }

    private void populateLecturerSpinner(List<LecturerData> lecturerList) {
        // Create an ArrayAdapter using the string array and a default spinner layout
        ArrayAdapter<LecturerData> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, lecturerList);

        // Specify the layout to use when the list of choices appears
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Apply the adapter to the spinner
        lecturerSpinner.setAdapter(adapter);
    }

    private void displaySelectedStudents() {
        // Create a StringBuilder to build the student information string
        StringBuilder studentInfoBuilder = new StringBuilder("Selected Students:\n");

        for (AttachmentDetails attachmentDetails : selectedAttachments) {
            // Build the student information string (modify this according to your AttachmentDetails class)
            String studentInfo = "Company Name: " + attachmentDetails.getCompanyName() +
                    "\nCounty: " + attachmentDetails.getCounty() +
                    "\nTown: " + attachmentDetails.getTown() +
                    "\nLocation: " + attachmentDetails.getLocation() +
                    "\nRegistration Number: " + attachmentDetails.getRegistrationNumber();

            // Append the student information to the StringBuilder
            studentInfoBuilder.append(studentInfo).append("\n\n");
        }

        // Display the selected students in the TextView
        selectedStudentsTextView.setText(studentInfoBuilder.toString());
    }

    private void onSaveButtonClicked() {
        // Get the selected lecturer
        LecturerData selectedLecturer = (LecturerData) lecturerSpinner.getSelectedItem();

        if (selectedLecturer != null) {
            // Save the data to Firebase Firestore (modify this according to your data structure)
            saveAssignmentToFirebase(selectedLecturer, selectedAttachments);
        } else {
            Toast.makeText(this, "Please select a lecturer", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveAssignmentToFirebase(LecturerData lecturer, List<AttachmentDetails> attachments) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Create a new assignment document in the "assignments" collection under lecturer's UID
        CollectionReference assignmentsCollection = db.collection("assignments")
                .document(lecturer.getUid())  // Set the assignment ID to lecturer's UID
                .collection("attachments");

        // Create a new collection in Firestore to store the lecturer and student associations
        CollectionReference lecStudentCollection = db.collection("lecstudent");

        for (AttachmentDetails attachmentDetails : attachments) {
            // Use the student's UID as attachmentId
            String attachmentId = attachmentDetails.getUid();

            // Set the assignmentId and attachmentId to the AttachmentDetails
            attachmentDetails.setAssignmentId(lecturer.getUid()); // Set the assignment ID to lecturer's UID
            attachmentDetails.setAttachmentId(attachmentId);

            // Add the AttachmentDetails to Firestore with attachmentId as document ID
            assignmentsCollection
                    .document(attachmentId)
                    .set(attachmentDetails)  // Set data to Firestore with attachmentId as document ID
                    .addOnSuccessListener(aVoid -> {
                        // Successfully added the attachment
                        // You can log or perform additional actions here if needed
                    })
                    .addOnFailureListener(e -> {

                    });

            // Save the association between lecturer and student in the "lecstudent" collection
            lecStudentCollection
                    .document(attachmentDetails.getUid())  // Use student's UID as document ID
                    .collection("lecturers")
                    .document(lecturer.getUid())
                    .set(lecturer)  // Save the entire lecturer data
                    .addOnSuccessListener(aVoid -> {
                        // Successfully added the lecturer's data
                        // You can log or perform additional actions here if needed
                    })
                    .addOnFailureListener(e -> {
                        // Handle errors for adding lecturer's data
                        // You might want to handle this differently in a production app
                    });
        }

        // Show a success message
        Toast.makeText(AssignmentActivity.this, "Assignment saved successfully", Toast.LENGTH_SHORT).show();

        // Finish the activity or navigate to another screen as needed
        finish();
    }
}
