package com.example.attachmentapplication.admin;

import com.example.attachmentapplication.student.AttachmentDetails;

import java.util.List;

public class AssignmentData {

    private LecturerData lecturer;
    private List<AttachmentDetails> attachments;

    // Default constructor required for Firestore
    public AssignmentData() {
        // Default constructor is necessary for Firestore
    }

    public AssignmentData(LecturerData lecturer, List<AttachmentDetails> attachments) {
        this.lecturer = lecturer;
        this.attachments = attachments;
    }

    public LecturerData getLecturer() {
        return lecturer;
    }

    public void setLecturer(LecturerData lecturer) {
        this.lecturer = lecturer;
    }

    public List<AttachmentDetails> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<AttachmentDetails> attachments) {
        this.attachments = attachments;
    }
}
