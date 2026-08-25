package com.parcelmanagement.booking.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_id", unique = true, nullable = false, length = 12)
    private String bookingId;

    @Column(name = "booked_by_user_id", nullable = false, length = 20)
    private String bookedByUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "booked_by_role", nullable = false, length = 20)
    private BookerRole bookedByRole;

    @Column(name = "customer_user_id", length = 20)
    private String customerUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BookingStatus status = BookingStatus.BOOKED;

    @Column(name = "booking_date")
    private LocalDateTime bookingDate;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private SenderInfo senderInfo;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private ReceiverInfo receiverInfo;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private ParcelDetails parcelDetails;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private ShippingOption shippingOption;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private BookingPrice bookingPrice;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private AdditionalService additionalService;

    public Booking() {
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.bookingDate == null) {
            this.bookingDate = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getBookedByUserId() { return bookedByUserId; }
    public void setBookedByUserId(String bookedByUserId) { this.bookedByUserId = bookedByUserId; }

    public BookerRole getBookedByRole() { return bookedByRole; }
    public void setBookedByRole(BookerRole bookedByRole) { this.bookedByRole = bookedByRole; }

    public String getCustomerUserId() { return customerUserId; }
    public void setCustomerUserId(String customerUserId) { this.customerUserId = customerUserId; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public SenderInfo getSenderInfo() { return senderInfo; }
    public void setSenderInfo(SenderInfo senderInfo) {
        this.senderInfo = senderInfo;
        if (senderInfo != null) { senderInfo.setBooking(this); }
    }

    public ReceiverInfo getReceiverInfo() { return receiverInfo; }
    public void setReceiverInfo(ReceiverInfo receiverInfo) {
        this.receiverInfo = receiverInfo;
        if (receiverInfo != null) { receiverInfo.setBooking(this); }
    }

    public ParcelDetails getParcelDetails() { return parcelDetails; }
    public void setParcelDetails(ParcelDetails parcelDetails) {
        this.parcelDetails = parcelDetails;
        if (parcelDetails != null) { parcelDetails.setBooking(this); }
    }

    public ShippingOption getShippingOption() { return shippingOption; }
    public void setShippingOption(ShippingOption shippingOption) {
        this.shippingOption = shippingOption;
        if (shippingOption != null) { shippingOption.setBooking(this); }
    }

    public BookingPrice getBookingPrice() { return bookingPrice; }
    public void setBookingPrice(BookingPrice bookingPrice) {
        this.bookingPrice = bookingPrice;
        if (bookingPrice != null) { bookingPrice.setBooking(this); }
    }

    public AdditionalService getAdditionalService() { return additionalService; }
    public void setAdditionalService(AdditionalService additionalService) {
        this.additionalService = additionalService;
        if (additionalService != null) { additionalService.setBooking(this); }
    }
}
