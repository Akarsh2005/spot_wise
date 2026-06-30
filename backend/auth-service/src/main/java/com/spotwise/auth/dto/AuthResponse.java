package com.spotwise.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {
    private String message;
    private String token;
    private SeekerResponse seeker;
    private ProviderResponse provider;

    public AuthResponse() {}

    public AuthResponse(String message, String token, SeekerResponse seeker) {
        this.message = message;
        this.token = token;
        this.seeker = seeker;
    }

    public AuthResponse(String message, String token, ProviderResponse provider) {
        this.message = message;
        this.token = token;
        this.provider = provider;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public SeekerResponse getSeeker() { return seeker; }
    public void setSeeker(SeekerResponse seeker) { this.seeker = seeker; }

    public ProviderResponse getProvider() { return provider; }
    public void setProvider(ProviderResponse provider) { this.provider = provider; }

    public static class SeekerResponse {
        private UUID id;
        private String userName;
        private String email;
        private String contactNumber;
        private String role;

        public SeekerResponse() {}

        public SeekerResponse(UUID id, String userName, String email, String contactNumber, String role) {
            this.id = id;
            this.userName = userName;
            this.email = email;
            this.contactNumber = contactNumber;
            this.role = role;
        }

        public UUID getId() { return id; }
        public void setId(UUID id) { this.id = id; }

        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getContactNumber() { return contactNumber; }
        public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }

    public static class ProviderResponse {
        private UUID id;
        private String name;
        private String email;
        private String contactNumber;
        private List<String> skills;
        private String role;

        public ProviderResponse() {}

        public ProviderResponse(UUID id, String name, String email, String contactNumber, List<String> skills, String role) {
            this.id = id;
            this.name = name;
            this.email = email;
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

        public String getContactNumber() { return contactNumber; }
        public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

        public List<String> getSkills() { return skills; }
        public void setSkills(List<String> skills) { this.skills = skills; }

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }
}
