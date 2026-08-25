package com.parcelmanagement.booking.dto;

import com.parcelmanagement.booking.model.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class BookingResponse {

    private String bookingId;
    private String bookedByUserId;
    private BookerRole bookedByRole;
    private String customerUserId;
    private BookingStatus status;
    private LocalDateTime bookingDate;

    // Sender
    private String senderName;
    private String senderAddress;
    private String senderContactDetails;

    // Receiver
    private String receiverName;
    private String receiverAddress;
    private String receiverPinCode;
    private String receiverContactDetails;

    // Parcel
    private ParcelSize parcelSize;
    private BigDecimal parcelWeight;
    private String contentsDescription;

    // Shipping
    private DeliverySpeed deliverySpeed;
    private PackagingPreference packagingPreference;
    private LocalDate pickupDate;
    private LocalTime pickupTime;
    private LocalDate dropoffDate;
    private LocalTime dropoffTime;

    // Price
    private PriceBreakdown priceBreakdown;

    // Additional
    private Boolean insuranceOptedIn;
    private Boolean trackingOptedIn;

    private LocalDateTime createdAt;

    public static class PriceBreakdown {
        private BigDecimal baseCost;
        private BigDecimal sizeCost;
        private BigDecimal weightCost;
        private BigDecimal shippingCost;
        private BigDecimal packagingCost;
        private BigDecimal insuranceCost;
        private BigDecimal trackingCost;
        private BigDecimal totalCost;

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
    }

    // Getters and Setters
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

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getSenderAddress() { return senderAddress; }
    public void setSenderAddress(String senderAddress) { this.senderAddress = senderAddress; }

    public String getSenderContactDetails() { return senderContactDetails; }
    public void setSenderContactDetails(String senderContactDetails) { this.senderContactDetails = senderContactDetails; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getReceiverAddress() { return receiverAddress; }
    public void setReceiverAddress(String receiverAddress) { this.receiverAddress = receiverAddress; }

    public String getReceiverPinCode() { return receiverPinCode; }
    public void setReceiverPinCode(String receiverPinCode) { this.receiverPinCode = receiverPinCode; }

    public String getReceiverContactDetails() { return receiverContactDetails; }
    public void setReceiverContactDetails(String receiverContactDetails) { this.receiverContactDetails = receiverContactDetails; }

    public ParcelSize getParcelSize() { return parcelSize; }
    public void setParcelSize(ParcelSize parcelSize) { this.parcelSize = parcelSize; }

    public BigDecimal getParcelWeight() { return parcelWeight; }
    public void setParcelWeight(BigDecimal parcelWeight) { this.parcelWeight = parcelWeight; }

    public String getContentsDescription() { return contentsDescription; }
    public void setContentsDescription(String contentsDescription) { this.contentsDescription = contentsDescription; }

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

    public PriceBreakdown getPriceBreakdown() { return priceBreakdown; }
    public void setPriceBreakdown(PriceBreakdown priceBreakdown) { this.priceBreakdown = priceBreakdown; }

    public Boolean getInsuranceOptedIn() { return insuranceOptedIn; }
    public void setInsuranceOptedIn(Boolean insuranceOptedIn) { this.insuranceOptedIn = insuranceOptedIn; }

    public Boolean getTrackingOptedIn() { return trackingOptedIn; }
    public void setTrackingOptedIn(Boolean trackingOptedIn) { this.trackingOptedIn = trackingOptedIn; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
