package com.example.attachmentapplication.admin;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.attachmentapplication.student.AttachmentDetails;

import java.util.List;

public class AttachmentViewModel extends AndroidViewModel {

    private AttachmentRepository repository;
    private LiveData<List<AttachmentDetails>> allAttachments;

    public AttachmentViewModel(@NonNull Application application) {
        super(application);
        repository = new AttachmentRepository();
        allAttachments = repository.getAllAttachments();
    }

    public LiveData<List<AttachmentDetails>> getAllAttachments() {
        return allAttachments;
    }

}