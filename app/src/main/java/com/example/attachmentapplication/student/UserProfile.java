package com.example.attachmentapplication.student;

public class UserProfile {
    private String uid;
    private String email;
    private String firstName;
    private String lastName;
    private String registrationNumber;
    private String phoneNumber;
    private String role; // Add this line for role

    // Default constructor required for Firestore
    public UserProfile() {
        // Default constructor is necessary for Firestore
    }

    // Update the second constructor to properly initialize the fields
    public UserProfile(String uid,String email, String firstName, String lastName, String registrationNumber, String phoneNumber) {
       this.uid=uid;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.registrationNumber = registrationNumber;
        this.phoneNumber = phoneNumber;
        // If you have a default role, you can set it here, or remove this constructor if not needed
        this.role = "student"; // Replace "defaultRole" with your actual default role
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

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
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
