package com.parcelmanagement.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking_prices")
public class BookingPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(name = "base_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal baseCost = BigDecimal.ZERO;

    @Column(name = "size_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal sizeCost = BigDecimal.ZERO;

    @Column(name = "weight_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal weightCost = BigDecimal.ZERO;

    @Column(name = "shipping_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal shippingCost = BigDecimal.ZERO;

    @Column(name = "packaging_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal packagingCost = BigDecimal.ZERO;

    @Column(name = "insurance_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal insuranceCost = BigDecimal.ZERO;

    @Column(name = "tracking_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal trackingCost = BigDecimal.ZERO;

    @Column(name = "total_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCost = BigDecimal.ZERO;

    @Column(name = "calculated_at")
    private LocalDateTime calculatedAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public BookingPrice() {}

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.calculatedAt == null) {
            this.calculatedAt = LocalDateTime.now();
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }

    public BigDecimal getBaseCost() { return baseCost; }
    public void setBaseCost(BigDecimal baseCost) { this.baseCost = baseCost; }

    public BigDecimal getSizeCost() { return sizeCost; }
    public void setSizeCost(BigDecimal sizeCost) { this.sizeCost = sizeCost; }

    public BigDecimal getWeightCost() { return weightCost; }
    public void setWeightCost(BigDecimal weightCost) { this.weightCost = weightCost; }

    public BigDecimal getShippingCost() { return shippingCost; }
    public void setShippingCost(BigDecimal shippingCost) { this.shippingCost = shippingCost; }

    public BigDecimal getPackagingCost() { return packagingCost; }
    public void setPackagingCost(BigDecimal packagingCost) { this.packagingCost = packagingCost; }

    public BigDecimal getInsuranceCost() { return insuranceCost; }
    public void setInsuranceCost(BigDecimal insuranceCost) { this.insuranceCost = insuranceCost; }

    public BigDecimal getTrackingCost() { return trackingCost; }
    public void setTrackingCost(BigDecimal trackingCost) { this.trackingCost = trackingCost; }

    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }

    public LocalDateTime getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
