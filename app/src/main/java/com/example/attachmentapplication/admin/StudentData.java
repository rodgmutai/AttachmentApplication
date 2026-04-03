package com.example.attachmentapplication.admin;

public class StudentData {
    private String firstName;
    private String lastName;
    private String registrationNumber;
    private String phoneNumber;
    private String attachmentUrl;


    public StudentData() {
        // Default constructor is necessary for Firestore
    }


    public StudentData(String firstName, String lastName, String registrationNumber, String phoneNumber, String attachmentUrl) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.registrationNumber = registrationNumber;
        this.phoneNumber = phoneNumber;
        this.attachmentUrl = attachmentUrl;
    }

    // Getter and Setter methods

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

    public String getAttachmentUrl() {
        return attachmentUrl;
    }

    public void setAttachmentUrl(String attachmentUrl) {
        this.attachmentUrl = attachmentUrl;
    }
}
