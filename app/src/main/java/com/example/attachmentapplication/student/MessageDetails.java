package com.example.attachmentapplication.student;

import java.util.Date;

public class MessageDetails {

    private String regNo;
    private String lecId;
    private String message;
    private Date sentDate; // This field will automatically capture the current date and time

    // Constructor that initializes sentDate with the current date and time
    public MessageDetails(String regNo, String lecId, String message) {
        this.regNo = regNo;
        this.lecId=lecId;
        this.message = message;
        this.sentDate = new Date(); // Set the sentDate to the current date and time
    }

    // Empty constructor required for Firestore deserialization
    public MessageDetails() {
    }

    public String getRegNo() {
        return regNo;
    }
    public String getLecId(){
        return lecId;
    }

    public String getMessage() {
        return message;
    }

    public Date getSentDate() {
        return sentDate;
    }

    // Add setters as needed
}
