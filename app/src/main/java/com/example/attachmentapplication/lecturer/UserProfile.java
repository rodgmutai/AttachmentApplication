package com.example.attachmentapplication.lecturer;

public class UserProfile {
    private String uid;  // Add the uid field
    private String email;
    private String firstName;
    private String lastName;
    private String lecturerId;
    private String phoneNumber;
    private String role;  // Add the role field

    // Required empty constructor for Firestore
    public UserProfile() {
    }

    public UserProfile(String uid, String email, String firstName, String lastName, String lecturerId, String phoneNumber, String role) {
        this.uid = uid;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.lecturerId = lecturerId;
        this.phoneNumber = phoneNumber;
        this.role = "lecturer";
    }

    // Getter and Setter methods

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
