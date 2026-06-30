package com.spotwise.provider.dto;

import java.util.List;
import java.util.UUID;

public class ProviderCredential {
    private UUID id;
    private String name;
    private String email;
    private String password;
    private String contactNumber;
    private List<String> skills;
    private String role;

    public ProviderCredential() {}

    public ProviderCredential(UUID id, String name, String email, String password, String contactNumber, List<String> skills, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.contactNumber = contactNumber;
        this.skills = skills;
        this.role = role;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
