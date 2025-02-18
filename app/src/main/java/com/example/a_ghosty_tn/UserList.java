package com.example.a_ghosty_tn;

import com.google.firebase.Timestamp;

public class UserList {
    private String uid;
    private String username;
    private String email;
    private String phone; // Change to match Firestore field name
    private Timestamp lastLoginTime; // Change to match Firestore field name
    private String imageUrl;
    private String status;
    // Empty constructor needed for Firestore
    public UserList() {}

    // Getters and setters for each field
    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() { // Change to match Firestore field name
        return phone;
    }

    public void setPhone(String phone) { // Change to match Firestore field name
        this.phone = phone;
    }

    public Timestamp getLastLoginTime() { // Change to match Firestore field name
        return lastLoginTime;
    }

    public void setLastLoginTime(Timestamp lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }
    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
