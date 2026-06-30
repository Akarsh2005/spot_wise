package com.spotwise.user.dto;

import jakarta.validation.constraints.NotBlank;

public class SeekerProfileUpdate {

    @NotBlank(message = "Username is required")
    private String userName;

    @NotBlank(message = "Contact number is required")
    private String contactNumber;

    public SeekerProfileUpdate() {}

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
}
