package com.spotwise.user.dto;

import java.util.UUID;

public class SeekerCredential {
    private UUID id;
    private String userName;
    private String email;
    private String password;
    private String contactNumber;
    private String role;

    public SeekerCredential() {}

    public SeekerCredential(UUID id, String userName, String email, String password, String contactNumber, String role) {
        this.id = id;
        this.userName = userName;
        this.email = email;
        this.password = password;
        this.contactNumber = contactNumber;
        this.role = role;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
