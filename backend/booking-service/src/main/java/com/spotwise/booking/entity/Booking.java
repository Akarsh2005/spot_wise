package com.spotwise.booking.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "seeker_id", nullable = false)
    private UUID seekerId;

    @Column(name = "provider_id", nullable = false)
    private UUID providerId;

    @Column(name = "service_type", nullable = false)
    private String serviceType;

    @Column(name = "booking_date", nullable = false)
    private LocalDateTime date;

    @Column(name = "booking_time", nullable = false)
    private String time;

    @Column(name = "issue_description")
    private String issueDescription;

    @Column(name = "status", nullable = false)
    private String status = "Pending";

    @Column(name = "hours_worked", nullable = false)
    private double hoursWorked = 0.0;

    @Column(name = "extra_costs", nullable = false)
    private double extraCosts = 0.0;

    @Column(name = "total_cost", nullable = false)
    private double totalCost = 0.0;

    @Column(name = "is_paid", nullable = false)
    private boolean isPaid = false;

    @Column(name = "rating")
    private Integer rating;

    @Column(name = "review")
    private String review;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<BookingExtra> extrasList = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Booking() {}

    public void addExtra(BookingExtra extra) {
        extrasList.add(extra);
        extra.setBooking(this);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getSeekerId() { return seekerId; }
    public void setSeekerId(UUID seekerId) { this.seekerId = seekerId; }

    public UUID getProviderId() { return providerId; }
    public void setProviderId(UUID providerId) { this.providerId = providerId; }

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getIssueDescription() { return issueDescription; }
    public void setIssueDescription(String issueDescription) { this.issueDescription = issueDescription; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getHoursWorked() { return hoursWorked; }
    public void setHoursWorked(double hoursWorked) { this.hoursWorked = hoursWorked; }

    public double getExtraCosts() { return extraCosts; }
    public void setExtraCosts(double extraCosts) { this.extraCosts = extraCosts; }

    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }

    public boolean isPaid() { return isPaid; }
    public void setPaid(boolean paid) { isPaid = paid; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getReview() { return review; }
    public void setReview(String review) { this.review = review; }

    public List<BookingExtra> getExtrasList() { return extrasList; }
    public void setExtrasList(List<BookingExtra> extrasList) { this.extrasList = extrasList; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
