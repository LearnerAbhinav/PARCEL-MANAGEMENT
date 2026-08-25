package com.parcelmanagement.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Booking history row — matches US-15/US-16 table columns:
 * Customer ID | Booking ID | Booking Date | Receiver Name | Delivered address | Amount | Status
 */
public class BookingHistoryRow {

    private String customerId;
    private String bookingId;
    private LocalDateTime bookingDate;
    private String receiverName;
    private String deliveredAddress;
    private BigDecimal amount;
    private String status;

    // Getters and Setters
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getDeliveredAddress() { return deliveredAddress; }
    public void setDeliveredAddress(String deliveredAddress) { this.deliveredAddress = deliveredAddress; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
