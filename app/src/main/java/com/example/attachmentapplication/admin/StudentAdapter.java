package com.example.attachmentapplication.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attachmentapplication.R;

import java.util.List;
public class StudentAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADING = 0;
    private static final int VIEW_TYPE_STUDENT = 1;

    private List<StudentData> studentList;

    public StudentAdapter(List<StudentData> studentList) {
        this.studentList = studentList;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_HEADING) {
            View headingView = inflater.inflate(R.layout.item_heading, parent, false);
            return new HeadingViewHolder(headingView);
        } else {
            View studentView = inflater.inflate(R.layout.item_student, parent, false);
            return new StudentViewHolder(studentView);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof StudentViewHolder) {
            // For student item
            StudentViewHolder studentViewHolder = (StudentViewHolder) holder;
            StudentData studentData = studentList.get(position - 1); // Adjust position for heading
            studentViewHolder.firstNameTextView.setText( studentData.getFirstName());
            studentViewHolder.lastNameTextView.setText( studentData.getLastName());
            studentViewHolder.regNumberTextView.setText( studentData.getRegistrationNumber());
            studentViewHolder.phoneNumberTextView.setText(studentData.getPhoneNumber());
        }
        // No binding needed for heading
    }

    @Override
    public int getItemCount() {
        return studentList.size() + 1; // Add 1 for the heading
    }

    @Override
    public int getItemViewType(int position) {
        return position == 0 ? VIEW_TYPE_HEADING : VIEW_TYPE_STUDENT;
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView firstNameTextView;
        TextView lastNameTextView;
        TextView regNumberTextView;
        TextView phoneNumberTextView;

        StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            firstNameTextView = itemView.findViewById(R.id.textViewFirstName);
            lastNameTextView = itemView.findViewById(R.id.textViewLastName);
            regNumberTextView = itemView.findViewById(R.id.textViewRegNumber);
            phoneNumberTextView = itemView.findViewById(R.id.textViewPhoneNumber);
        }
    }

    static class HeadingViewHolder extends RecyclerView.ViewHolder {
        HeadingViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
