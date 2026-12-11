package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.sql.Timestamp;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class User {
    private Integer userId;
    private Integer id;
    private String fullName;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String password;
    private String role;
    private Integer nearestBoutiqueId;
    private Timestamp createdAt;
    private String profileImage;
    private String status = "Active";

    public User() {}

    public User(Integer userId, String fullName, String email, String phone, String password, String role) {
        this.userId = userId;
        this.id = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.role = role;
    }

    public Integer getUserId() {
        return userId != null ? userId : id;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
        if (this.id == null) this.id = userId;
    }

    public Integer getId() {
        return id != null ? id : userId;
    }

    public void setId(Integer id) {
        this.id = id;
        if (this.userId == null) this.userId = id;
    }

    public String getName() {
        return getFullName();
    }

    public void setName(String name) {
        setFullName(name);
    }

    public String getFullName() {
        if (fullName != null && !fullName.trim().isEmpty()) return fullName;
        String f = firstName != null ? firstName.trim() : "";
        String l = lastName != null ? lastName.trim() : "";
        String full = (f + " " + l).trim();
        return !full.isEmpty() ? full : "Valued Client";
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
        if (fullName != null && (this.firstName == null || this.firstName.isEmpty())) {
            String[] parts = fullName.trim().split("\\s+", 2);
            this.firstName = parts[0];
            if (parts.length > 1) this.lastName = parts[1];
        }
    }

    public String getFirstName() {
        if (firstName != null && !firstName.isEmpty()) return firstName;
        if (fullName != null && !fullName.isEmpty()) {
            return fullName.trim().split("\\s+", 2)[0];
        }
        return "Client";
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

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Integer getNearestBoutiqueId() { return nearestBoutiqueId; }
    public void setNearestBoutiqueId(Integer nearestBoutiqueId) { this.nearestBoutiqueId = nearestBoutiqueId; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }

    public String getStatus() { return status != null ? status : "Active"; }
    public void setStatus(String status) { this.status = status; }
}
