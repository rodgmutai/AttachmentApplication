package com.example.attachmentapplication.model;

import java.util.HashMap;
import java.util.Map;

public class UserProfilee {
    private String uid;
    private String email;
    private String role;

    // Default constructor required for Firestore
    public UserProfilee() {
    }

    // Constructor with parameters
    public UserProfilee(String uid, String email, String role) {
        this.uid = uid;
        this.email = email;
        this.role = role;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    // Add a method to convert the object to a Map for Firestore
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("uid", uid);
        map.put("email", email);
        map.put("role", role);
        return map;
    }
}
