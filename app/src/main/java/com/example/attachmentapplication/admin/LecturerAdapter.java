package com.example.attachmentapplication.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attachmentapplication.R;

import java.util.List;

public class LecturerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADING = 0;
    private static final int VIEW_TYPE_LECTURER = 1;

    private List<LecturerData> lecturerList;

    public LecturerAdapter(List<LecturerData> lecturerList) {
        this.lecturerList = lecturerList;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_HEADING) {
            View headingView = inflater.inflate(R.layout.item_heading_lecturer, parent, false);
            return new HeadingViewHolder(headingView);
        } else {
            View lecturerView = inflater.inflate(R.layout.item_lecturer, parent, false);
            return new LecturerViewHolder(lecturerView);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof LecturerViewHolder) {
            // For lecturer item
            LecturerViewHolder lecturerViewHolder = (LecturerViewHolder) holder;
            LecturerData lecturerData = lecturerList.get(position - 1); // Adjust position for heading
            lecturerViewHolder.firstNameTextView.setText( lecturerData.getFirstName());
            lecturerViewHolder.lastNameTextView.setText( lecturerData.getLastName());
            lecturerViewHolder.lecturerIdTextView.setText( lecturerData.getLecturerId());
            lecturerViewHolder.phoneNumberTextView.setText(  lecturerData.getPhoneNumber());
        }
        // No binding needed for heading
    }

    @Override
    public int getItemCount() {
        return lecturerList.size() + 1; // Add 1 for the heading
    }

    @Override
    public int getItemViewType(int position) {
        return position == 0 ? VIEW_TYPE_HEADING : VIEW_TYPE_LECTURER;
    }

    static class LecturerViewHolder extends RecyclerView.ViewHolder {
        TextView firstNameTextView;
        TextView lastNameTextView;
        TextView lecturerIdTextView;
        TextView phoneNumberTextView;

        LecturerViewHolder(@NonNull View itemView) {
            super(itemView);
            firstNameTextView = itemView.findViewById(R.id.textViewFirstName);
            lastNameTextView = itemView.findViewById(R.id.textViewLastName);
            lecturerIdTextView = itemView.findViewById(R.id.textViewLecturerId);
            phoneNumberTextView = itemView.findViewById(R.id.textViewPhoneNumber);
        }
    }

    static class HeadingViewHolder extends RecyclerView.ViewHolder {
        HeadingViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
