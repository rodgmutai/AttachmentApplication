package com.example.attachmentapplication.lecturer;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attachmentapplication.R;
import com.example.attachmentapplication.student.AttachmentDetails;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class AttachmentLecturerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADING = 0;
    private static final int VIEW_TYPE_ATTACHMENT = 1;

    private List<AttachmentDetails> attachmentList;

    private static final String TAG = "AttachmentLecturerAdapter";
    private Context context;

    public AttachmentLecturerAdapter(Context context, List<AttachmentDetails> attachmentList) {
        this.context = context;
        this.attachmentList = attachmentList;
    }

    public void setAttachmentList(List<AttachmentDetails> attachments) {
        this.attachmentList = attachments;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        if (viewType == VIEW_TYPE_HEADING) {
            View headingView = inflater.inflate(R.layout.item_heading_lecturer_attachment, parent, false);
            return new HeadingViewHolder(headingView);
        } else {
            View attachmentView = inflater.inflate(R.layout.item_lecturer_attachment, parent, false);
            return new AttachmentLecturerViewHolder(attachmentView);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof AttachmentLecturerViewHolder) {
            AttachmentLecturerViewHolder attachmentViewHolder = (AttachmentLecturerViewHolder) holder;
            AttachmentDetails attachmentDetails = attachmentList.get(position - 1);
            attachmentViewHolder.bind(attachmentDetails);
        } else if (holder instanceof HeadingViewHolder) {
            // Handle binding for the heading if needed
        }
    }

    @Override
    public int getItemCount() {
        return attachmentList.size() + 1;
    }

    @Override
    public int getItemViewType(int position) {
        return position == 0 ? VIEW_TYPE_HEADING : VIEW_TYPE_ATTACHMENT;
    }

    public class AttachmentLecturerViewHolder extends RecyclerView.ViewHolder {
        TextView textViewTown;
        TextView textViewCounty;
        TextView textViewCompanyName;
        TextView textViewLocation;
        TextView textViewRegistrationNumber;
        Button btnAccess;

        Button btnShowLocation; // New button for showing location

        public AttachmentLecturerViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewTown = itemView.findViewById(R.id.textViewTown);
            textViewCounty = itemView.findViewById(R.id.textViewCounty);
            textViewCompanyName = itemView.findViewById(R.id.textViewCompanyName);
            textViewLocation = itemView.findViewById(R.id.textViewLocation);
            textViewRegistrationNumber = itemView.findViewById(R.id.textViewRegistrationNumber);
            btnAccess = itemView.findViewById(R.id.btnAccess);

            btnShowLocation = itemView.findViewById(R.id.btnShowLocation); // Initialize the new button

            // Set click listener for the new button
            btnShowLocation.setOnClickListener(v -> {
                // Handle click event for showing location
                showLocation(getAdapterPosition() - 1); // Subtract 1 to get the correct position in the list
            });
        }

        public void bind(AttachmentDetails attachmentDetails) {
            textViewTown.setText(attachmentDetails.getTown());
            textViewCounty.setText(attachmentDetails.getCounty());
            textViewCompanyName.setText(attachmentDetails.getCompanyName());
            textViewLocation.setText(attachmentDetails.getLocation());
            textViewRegistrationNumber.setText(attachmentDetails.getRegistrationNumber());

            // Set the button text and color directly based on the isAccessed() and isNotified() methods
            if (attachmentDetails.isAccessed()) {
                btnAccess.setBackgroundColor(Color.parseColor("#FF4081"));
                btnAccess.setText("done");
                btnAccess.setEnabled(false);
            } else {
                btnAccess.setBackgroundColor(Color.parseColor("#3F51B5")); // Light Pink
                btnAccess.setText("Assess");
                btnAccess.setEnabled(true);
            }


            btnAccess.setOnClickListener(v -> {
                // Check if the attachment has not been accessed
                if (!attachmentDetails.isAccessed()) {
                    // Update access status in the attachmentDetails object
                    attachmentDetails.setAccessed(true);

                    // Save the accessed state to Firebase
                    saveAccessedStateToFirebase(attachmentDetails);

                    // Change the button color to green and text to "Accessed"
                    btnAccess.setBackgroundColor(Color.parseColor("#FF4081"));
                    btnAccess.setText("Assesed");

                    // Disable the button to prevent further changes
                    btnAccess.setEnabled(false);
                }
            });


        }}

        static class HeadingViewHolder extends RecyclerView.ViewHolder {
            HeadingViewHolder(@NonNull View itemView) {
                super(itemView);
                // You can initialize views for the heading here if needed
            }
        }

        private void saveAccessedStateToFirebase(AttachmentDetails attachmentDetails) {
            // TODO: Implement saving accessed state to Firebase

            // For simplicity, assuming you have a Firebase Firestore instance
            FirebaseFirestore db = FirebaseFirestore.getInstance();

            // Reference to the specific document in the "assignments" collection
            // Use the assignmentId associated with the attachment
            DocumentReference assignmentRef = db.collection("assignments")
                    .document(attachmentDetails.getAssignmentId())
                    .collection("attachments")
                    .document(attachmentDetails.getAttachmentId());

            // Update the accessed field in the document
            assignmentRef.update("accessed", true)
                    .addOnSuccessListener(aVoid -> {
                        // Successfully updated the accessed state
                        Log.d("AccessLog", "Accessed state updated in Firebase: " + attachmentDetails.toString());
                    })
                    .addOnFailureListener(e -> {
                        // Handle failure to update the accessed state
                        Log.e("AccessLog", "Failed to update accessed state in Firebase", e);
                    });
        }



        // New method for handling the button click to show location
        private void showLocation(int position) {
            // Check if the position is valid
            if (position >= 0 && position < attachmentList.size()) {
                AttachmentDetails attachmentDetails = attachmentList.get(position);

                // TODO: Implement the logic to show the location
                // You can start a new activity or fragment to display the location on a map
                // Use the latitude and longitude from attachmentDetails
                double latitude = attachmentDetails.getLatitude();
                double longitude = attachmentDetails.getLongitude();

                // Example: Start a new activity to show the location on a map
                Intent intent = new Intent(context, ShowLocationActivity.class);
                intent.putExtra("latitude", latitude);
                intent.putExtra("longitude", longitude);
                context.startActivity(intent);


            }
        }

    }
