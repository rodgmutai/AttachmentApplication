package com.example.attachmentapplication.student;

import android.os.Parcel;
import android.os.Parcelable;

public class AttachmentDetails implements Parcelable {
    private String town;
    private String county;
    private String companyName;
    private String location;
    private double latitude;  // Add latitude field
    private double longitude; // Add longitude field
    private String uid;
    private boolean selected;
    private boolean accessed;
    private String registrationNumber;
    private String phoneNumber;

    private String assignmentId;
    private String attachmentId;

    // Default constructor required for Firestore
    public AttachmentDetails() {
        // Default constructor is necessary for Firestore
    }

    // Constructor with uid and other details
    public AttachmentDetails(String uid, String town, String county, String companyName, String location) {
        this.uid = uid;
        this.town = town;
        this.county = county;
        this.companyName = companyName;
        this.location = location;

    }

    // Getter and Setter methods
    public String getTown() {
        return town;
    }

    public void setTown(String town) {
        this.town = town;
    }

    public String getCounty() {
        return county;
    }

    public void setCounty(String county) {
        this.county = county;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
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

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isAccessed() {
        return accessed;
    }

    public void setAccessed(boolean accessed) {
        this.accessed = accessed;
    }



    public String getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(String assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getAttachmentId() {
        return attachmentId;
    }

    public void setAttachmentId(String attachmentId) {
        this.attachmentId = attachmentId;
    }

    // Implement Parcelable methods
    protected AttachmentDetails(Parcel in) {
        town = in.readString();
        county = in.readString();
        companyName = in.readString();
        location = in.readString();
        latitude = in.readDouble(); // Read latitude
        longitude = in.readDouble(); // Read longitude
        registrationNumber = in.readString();
        phoneNumber = in.readString();
        uid = in.readString();
        selected = in.readByte() != 0; // Convert byte to boolean
        accessed = in.readByte() != 0;

        assignmentId = in.readString(); // Read assignmentId
        attachmentId = in.readString(); // Read attachmentId
    }

    public static final Creator<AttachmentDetails> CREATOR = new Creator<AttachmentDetails>() {
        @Override
        public AttachmentDetails createFromParcel(Parcel in) {
            return new AttachmentDetails(in);
        }

        @Override
        public AttachmentDetails[] newArray(int size) {
            return new AttachmentDetails[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(town);
        dest.writeString(county);
        dest.writeString(companyName);
        dest.writeString(location);
        dest.writeDouble(latitude); // Write latitude
        dest.writeDouble(longitude); // Write longitude
        dest.writeString(registrationNumber);
        dest.writeString(phoneNumber);
        dest.writeString(uid);
        dest.writeByte((byte) (selected ? 1 : 0)); // Convert boolean to byte
        dest.writeByte((byte) (accessed ? 1 : 0)); // Convert boolean to byte

        dest.writeString(assignmentId); // Write assignmentId
        dest.writeString(attachmentId); // Write attachmentId
    }
}
