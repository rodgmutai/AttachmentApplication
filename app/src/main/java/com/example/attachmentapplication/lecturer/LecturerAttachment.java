package com.example.attachmentapplication.lecturer;

import com.google.firebase.firestore.DocumentSnapshot;

public class LecturerAttachment {
    private String companyName;
    private String county;
    private String town;
    private String location;
    private String registrationNumber;

    public LecturerAttachment(DocumentSnapshot document) {
        if (document.contains("companyName")) {
            this.companyName = document.getString("companyName");
        }

        if (document.contains("county")) {
            this.county = document.getString("county");
        }

        if (document.contains("town")) {
            this.town = document.getString("town");
        }

        if (document.contains("location")) {
            this.location = document.getString("location");
        }

        if (document.contains("registrationNumber")) {
            this.registrationNumber = document.getString("registrationNumber");
        }

        // Add more fields as needed
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getCounty() {
        return county;
    }

    public String getTown() {
        return town;
    }

    public String getLocation() {
        return location;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    // You may also want to add toString() method for debugging or logging purposes
    @Override
    public String toString() {
        return "LecturerAttachment{" +
                "companyName='" + companyName + '\'' +
                ", county='" + county + '\'' +
                ", town='" + town + '\'' +
                ", location='" + location + '\'' +
                ", registrationNumber='" + registrationNumber + '\'' +
                '}';
    }
}
