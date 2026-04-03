package com.example.attachmentapplication.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.attachmentapplication.R;

import java.util.ArrayList;

public class  AccountFragmentAdmin extends Fragment {

    private RecyclerView recyclerView;
    private AssignmentsViewAdapter allAttachmentsAdapter;
    private AttachmentViewModel attachmentViewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_account_admin, container, false);


        recyclerView = view.findViewById(R.id.recyclerViewAttachments);

        // Initialize adapter
        allAttachmentsAdapter = new AssignmentsViewAdapter(new ArrayList<>());

        // Set up RecyclerView for all attachments
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerView.setAdapter(allAttachmentsAdapter);

        // Initialize ViewModel
        attachmentViewModel = new ViewModelProvider(this).get(AttachmentViewModel.class);

        attachmentViewModel.getAllAttachments().observe(getViewLifecycleOwner(), allAttachments -> {

            if (!allAttachments.isEmpty()) {
                allAttachmentsAdapter.setAssignmentList(allAttachments);
                allAttachmentsAdapter.notifyDataSetChanged();
            }
        });

        return view;
    }
}
