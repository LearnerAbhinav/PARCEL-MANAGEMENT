package com.parcelmanagement.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "shipping_options")
public class ShippingOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_speed", nullable = false, length = 20)
    private DeliverySpeed deliverySpeed;

    @Enumerated(EnumType.STRING)
    @Column(name = "packaging_preference", nullable = false, length = 30)
    private PackagingPreference packagingPreference;

    @Column(name = "pickup_date")
    private LocalDate pickupDate;

    @Column(name = "pickup_time")
    private LocalTime pickupTime;

    @Column(name = "dropoff_date")
    private LocalDate dropoffDate;

    @Column(name = "dropoff_time")
    private LocalTime dropoffTime;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public ShippingOption() {}

    @PrePersist
    protected void onCreate() { this.createdAt = LocalDateTime.now(); }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }

    public DeliverySpeed getDeliverySpeed() { return deliverySpeed; }
    public void setDeliverySpeed(DeliverySpeed deliverySpeed) { this.deliverySpeed = deliverySpeed; }

    public PackagingPreference getPackagingPreference() { return packagingPreference; }
    public void setPackagingPreference(PackagingPreference packagingPreference) { this.packagingPreference = packagingPreference; }

    public LocalDate getPickupDate() { return pickupDate; }
    public void setPickupDate(LocalDate pickupDate) { this.pickupDate = pickupDate; }

    public LocalTime getPickupTime() { return pickupTime; }
    public void setPickupTime(LocalTime pickupTime) { this.pickupTime = pickupTime; }

    public LocalDate getDropoffDate() { return dropoffDate; }
    public void setDropoffDate(LocalDate dropoffDate) { this.dropoffDate = dropoffDate; }

    public LocalTime getDropoffTime() { return dropoffTime; }
    public void setDropoffTime(LocalTime dropoffTime) { this.dropoffTime = dropoffTime; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
