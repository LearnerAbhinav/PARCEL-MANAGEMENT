package com.parcelmanagement.tracking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;

public class TrackingCreateRequest {

    @NotBlank(message = "Booking ID is required")
    @Pattern(regexp = "^\\d{12}$", message = "Booking ID must be exactly 12 digits")
    private String bookingId;

    @NotBlank(message = "Customer ID is required")
    private String customerId;

    private String receiverName;

    private LocalDateTime bookingDate;

    private String createdByUserId;

    private String createdByRole;

    public TrackingCreateRequest() {}

    public TrackingCreateRequest(String bookingId, String customerId, String receiverName,
                                 LocalDateTime bookingDate, String createdByUserId, String createdByRole) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.receiverName = receiverName;
        this.bookingDate = bookingDate;
        this.createdByUserId = createdByUserId;
        this.createdByRole = createdByRole;
    }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

    public String getCreatedByUserId() { return createdByUserId; }
    public void setCreatedByUserId(String createdByUserId) { this.createdByUserId = createdByUserId; }

    public String getCreatedByRole() { return createdByRole; }
    public void setCreatedByRole(String createdByRole) { this.createdByRole = createdByRole; }
}
