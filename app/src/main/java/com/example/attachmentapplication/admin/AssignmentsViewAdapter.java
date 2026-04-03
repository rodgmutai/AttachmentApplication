package com.example.attachmentapplication.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attachmentapplication.R;
import com.example.attachmentapplication.student.AttachmentDetails;

import java.util.List;

public class AssignmentsViewAdapter extends RecyclerView.Adapter<AssignmentsViewAdapter.AssignmentViewHolder> {

    private List<AttachmentDetails> assignmentList;

    public AssignmentsViewAdapter(List<AttachmentDetails> assignmentList) {
        this.assignmentList = assignmentList;
    }

    public void setAssignmentList(List<AttachmentDetails> assignments) {
        this.assignmentList = assignments;
    }

    @NonNull
    @Override
    public AssignmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View assignmentView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lecturer_attachment, parent, false);
        return new AssignmentViewHolder(assignmentView);
    }

    @Override
    public void onBindViewHolder(@NonNull AssignmentViewHolder holder, int position) {
        AttachmentDetails assignmentDetails = assignmentList.get(position);
        holder.bind(assignmentDetails);
    }

    @Override
    public int getItemCount() {
        return assignmentList.size();
    }

    public class AssignmentViewHolder extends RecyclerView.ViewHolder {
        TextView textViewTown;
        TextView textViewCounty;
        TextView textViewCompanyName;
        TextView textViewLocation;
        TextView textViewRegistrationNumber;
        Button btnAccess;
        Button btnShowLocation;

        public AssignmentViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewTown = itemView.findViewById(R.id.textViewTown);
            textViewCounty = itemView.findViewById(R.id.textViewCounty);
            textViewCompanyName = itemView.findViewById(R.id.textViewCompanyName);
            textViewLocation = itemView.findViewById(R.id.textViewLocation);
            textViewRegistrationNumber = itemView.findViewById(R.id.textViewRegistrationNumber);
            btnAccess = itemView.findViewById(R.id.btnAccess);
            btnShowLocation = itemView.findViewById(R.id.btnShowLocation);
        }

        public void bind(AttachmentDetails assignmentDetails) {
            textViewTown.setText(assignmentDetails.getTown());
            textViewCounty.setText(assignmentDetails.getCounty());
            textViewCompanyName.setText(assignmentDetails.getCompanyName());
            textViewLocation.setText(assignmentDetails.getLocation());
            textViewRegistrationNumber.setText(assignmentDetails.getRegistrationNumber());

            // Disable the button for view-only functionality
            btnAccess.setEnabled(false);
            btnShowLocation.setEnabled(false);
            // Set the button text and color based on the isAccessed() method
            if (assignmentDetails.isAccessed()) {
                btnAccess.setBackgroundColor(itemView.getResources().getColor(android.R.color.holo_green_dark));
                btnAccess.setText("done");
            } else {
                btnAccess.setBackgroundColor(itemView.getResources().getColor(android.R.color.holo_red_light));
                btnAccess.setText("Access");
            }
            // Set the button text and color based on conditions (customize as needed)
            btnShowLocation.setText("map");
            btnShowLocation.setBackgroundColor(itemView.getResources().getColor(R.color.colorPrimary));
        }
    }
}
