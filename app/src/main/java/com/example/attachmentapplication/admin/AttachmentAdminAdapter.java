package com.example.attachmentapplication.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attachmentapplication.R;
import com.example.attachmentapplication.student.AttachmentDetails;

import java.util.ArrayList;
import java.util.List;

public class AttachmentAdminAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADING = 0;
    private static final int VIEW_TYPE_ATTACHMENT = 1;

    private List<AttachmentDetails> attachmentDetailsList;

    public AttachmentAdminAdapter(List<AttachmentDetails> attachmentDetailsList) {
        this.attachmentDetailsList = attachmentDetailsList;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_HEADING) {
            View headingView = inflater.inflate(R.layout.item_heading_admin, parent, false);
            return new HeadingViewHolder(headingView);
        } else {
            View attachmentView = inflater.inflate(R.layout.item_attachment_admin, parent, false);
            return new AttachmentViewHolder(attachmentView);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof AttachmentViewHolder) {
            AttachmentViewHolder attachmentViewHolder = (AttachmentViewHolder) holder;

            // Adjust position for heading
            AttachmentDetails attachmentDetails = attachmentDetailsList.get(position - 1);

            attachmentViewHolder.bind(attachmentDetails);
        } else if (holder instanceof HeadingViewHolder) {
            // Handle binding for the heading if needed
        }
    }

    @Override
    public int getItemCount() {
        return attachmentDetailsList.size() + 1; // Add 1 for the heading
    }

    @Override
    public int getItemViewType(int position) {
        return position == 0 ? VIEW_TYPE_HEADING : VIEW_TYPE_ATTACHMENT;
    }

    public List<AttachmentDetails> getSelectedAttachments() {
        List<AttachmentDetails> selectedAttachments = new ArrayList<>();
        for (AttachmentDetails attachment : attachmentDetailsList) {
            if (attachment.isSelected()) {
                selectedAttachments.add(attachment);
            }
        }
        return selectedAttachments;
    }

    static class AttachmentViewHolder extends RecyclerView.ViewHolder {
        private CheckBox checkBoxAttachment;
        private TextView companyNameTextView;
        private TextView countyTextView;
        private TextView townTextView;
        private TextView locationTextView;
        private TextView registrationNumberTextView;

        public AttachmentViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBoxAttachment = itemView.findViewById(R.id.checkBoxAttachment);
            companyNameTextView = itemView.findViewById(R.id.textViewCompanyNameAdmin);
            countyTextView = itemView.findViewById(R.id.textViewCountyAdmin);
            townTextView = itemView.findViewById(R.id.textViewTownAdmin);
            locationTextView = itemView.findViewById(R.id.textViewLocationAdmin);
            registrationNumberTextView = itemView.findViewById(R.id.textViewRegistrationNumberAdmin);
        }

        public void bind(AttachmentDetails attachmentDetails) {
            checkBoxAttachment.setChecked(attachmentDetails.isSelected());

            // Handle checkbox state changes
            checkBoxAttachment.setOnCheckedChangeListener((buttonView, isChecked) -> {
                attachmentDetails.setSelected(isChecked);

            });

            companyNameTextView.setText(attachmentDetails.getCompanyName());
            countyTextView.setText(attachmentDetails.getCounty());
            townTextView.setText(attachmentDetails.getTown());
            locationTextView.setText(attachmentDetails.getLocation());
            registrationNumberTextView.setText(attachmentDetails.getRegistrationNumber());
        }
    }

    static class HeadingViewHolder extends RecyclerView.ViewHolder {
        HeadingViewHolder(@NonNull View itemView) {
            super(itemView);

        }
    }
}
