package com.spotwise.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class BookingCreateRequest {

    @NotNull(message = "Provider ID is required")
    private UUID providerId;

    @NotBlank(message = "Service type is required")
    private String serviceType;

    @NotBlank(message = "Booking date is required")
    private String date; // format ISO String or YYYY-MM-DD

    @NotBlank(message = "Booking time is required")
    private String time;

    private String issueDescription;

    public BookingCreateRequest() {}

    public UUID getProviderId() { return providerId; }
    public void setProviderId(UUID providerId) { this.providerId = providerId; }

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getIssueDescription() { return issueDescription; }
    public void setIssueDescription(String issueDescription) { this.issueDescription = issueDescription; }
}
