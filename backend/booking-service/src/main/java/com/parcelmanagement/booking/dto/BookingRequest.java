package com.parcelmanagement.booking.dto;

import com.parcelmanagement.booking.model.DeliverySpeed;
import com.parcelmanagement.booking.model.PackagingPreference;
import com.parcelmanagement.booking.model.ParcelSize;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class BookingRequest {

    // --- Sender Information ---
    @Valid
    @NotNull(message = "Sender information is required")
    private SenderDto sender;

    // --- Receiver Information ---
    @Valid
    @NotNull(message = "Receiver information is required")
    private ReceiverDto receiver;

    // --- Parcel Details ---
    @NotNull(message = "Parcel size is required")
    private ParcelSize parcelSize;

    @NotNull(message = "Parcel weight is required")
    @DecimalMin(value = "0.01", message = "Parcel weight must be greater than 0")
    private BigDecimal parcelWeight;

    private String contentsDescription;

    // --- Shipping Options ---
    @NotNull(message = "Delivery speed is required")
    private DeliverySpeed deliverySpeed;

    @NotNull(message = "Packaging preference is required")
    private PackagingPreference packagingPreference;

    // --- Date and Time Selection ---
    private LocalDate pickupDate;
    private LocalTime pickupTime;
    private LocalDate dropoffDate;
    private LocalTime dropoffTime;

    // --- Additional Services ---
    private Boolean insuranceOptedIn = false;
    private Boolean trackingOptedIn = false;

    // --- Officer-only: Customer User ID for linking ---
    private String customerUserId;

    // Inner DTOs
    public static class SenderDto {
        @NotBlank(message = "Sender name is required")
        @Size(max = 100, message = "Sender name cannot exceed 100 characters")
        private String name;

        @NotBlank(message = "Sender address is required")
        private String address;

        @NotBlank(message = "Sender contact details are required")
        @Size(max = 50, message = "Sender contact details cannot exceed 50 characters")
        private String contactDetails;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getContactDetails() { return contactDetails; }
        public void setContactDetails(String contactDetails) { this.contactDetails = contactDetails; }
    }

    public static class ReceiverDto {
        @NotBlank(message = "Receiver name is required")
        @Size(max = 100, message = "Receiver name cannot exceed 100 characters")
        private String name;

        @NotBlank(message = "Receiver address is required")
        private String address;

        @NotBlank(message = "Receiver pin code is required")
        @Size(max = 10, message = "Pin code cannot exceed 10 characters")
        private String pinCode;

        @NotBlank(message = "Receiver contact details are required")
        @Size(max = 50, message = "Receiver contact details cannot exceed 50 characters")
        private String contactDetails;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getPinCode() { return pinCode; }
        public void setPinCode(String pinCode) { this.pinCode = pinCode; }
        public String getContactDetails() { return contactDetails; }
        public void setContactDetails(String contactDetails) { this.contactDetails = contactDetails; }
    }

    // Getters and Setters
    public SenderDto getSender() { return sender; }
    public void setSender(SenderDto sender) { this.sender = sender; }

    public ReceiverDto getReceiver() { return receiver; }
    public void setReceiver(ReceiverDto receiver) { this.receiver = receiver; }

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

    public Boolean getInsuranceOptedIn() { return insuranceOptedIn; }
    public void setInsuranceOptedIn(Boolean insuranceOptedIn) { this.insuranceOptedIn = insuranceOptedIn; }

    public Boolean getTrackingOptedIn() { return trackingOptedIn; }
    public void setTrackingOptedIn(Boolean trackingOptedIn) { this.trackingOptedIn = trackingOptedIn; }

    public String getCustomerUserId() { return customerUserId; }
    public void setCustomerUserId(String customerUserId) { this.customerUserId = customerUserId; }
}
