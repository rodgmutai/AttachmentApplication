package com.example.attachmentapplication.admin;

public class LecturerData {
    private String uid;  // Add the uid field
    private String firstName;
    private String lastName;
    private String lecturerId;
    private String phoneNumber;

    public LecturerData(String uid, String firstName, String lastName, String lecturerId, String phoneNumber) {
        this.uid = uid;
        this.firstName = firstName;
        this.lastName = lastName;
        this.lecturerId = lecturerId;
        this.phoneNumber = phoneNumber;
    }


    public LecturerData() {
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getLecturerId() {
        return lecturerId;
    }

    public void setLecturerId(String lecturerId) {
        this.lecturerId = lecturerId;
    }

    // Add this getter method for the lecturer ID
    public String getId() {
        return lecturerId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        // Customize the string representation for better display in spinners or other UI elements
        return lecturerId + " " + lastName;
    }
}
