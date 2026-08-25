package com.parcelmanagement.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "additional_services")
public class AdditionalService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(name = "insurance_opted_in")
    private Boolean insuranceOptedIn = false;

    @Column(name = "tracking_opted_in")
    private Boolean trackingOptedIn = false;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public AdditionalService() {}

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }

    public Boolean getInsuranceOptedIn() { return insuranceOptedIn; }
    public void setInsuranceOptedIn(Boolean insuranceOptedIn) { this.insuranceOptedIn = insuranceOptedIn; }

    public Boolean getTrackingOptedIn() { return trackingOptedIn; }
    public void setTrackingOptedIn(Boolean trackingOptedIn) { this.trackingOptedIn = trackingOptedIn; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
