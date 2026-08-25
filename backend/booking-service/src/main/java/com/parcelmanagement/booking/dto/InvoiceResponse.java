package com.parcelmanagement.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Invoice response matching US-9 acceptance criteria — all 12 fields.
 */
public class InvoiceResponse {

    private String bookingId;
    private String receiverName;
    private String receiverAddress;
    private String receiverPin;
    private String receiverMobile;
    private BigDecimal parcelWeight;
    private String parcelContentsDescription;
    private String parcelDeliveryType;
    private String parcelPackingPreference;
    private LocalTime parcelPickupTime;
    private LocalTime parcelDropoffTime;
    private BigDecimal parcelServiceCost;
    private LocalDateTime parcelPaymentTime;

    // Getters and Setters
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getReceiverAddress() { return receiverAddress; }
    public void setReceiverAddress(String receiverAddress) { this.receiverAddress = receiverAddress; }

    public String getReceiverPin() { return receiverPin; }
    public void setReceiverPin(String receiverPin) { this.receiverPin = receiverPin; }

    public String getReceiverMobile() { return receiverMobile; }
    public void setReceiverMobile(String receiverMobile) { this.receiverMobile = receiverMobile; }

    public BigDecimal getParcelWeight() { return parcelWeight; }
    public void setParcelWeight(BigDecimal parcelWeight) { this.parcelWeight = parcelWeight; }

    public String getParcelContentsDescription() { return parcelContentsDescription; }
    public void setParcelContentsDescription(String parcelContentsDescription) { this.parcelContentsDescription = parcelContentsDescription; }

    public String getParcelDeliveryType() { return parcelDeliveryType; }
    public void setParcelDeliveryType(String parcelDeliveryType) { this.parcelDeliveryType = parcelDeliveryType; }

    public String getParcelPackingPreference() { return parcelPackingPreference; }
    public void setParcelPackingPreference(String parcelPackingPreference) { this.parcelPackingPreference = parcelPackingPreference; }

    public LocalTime getParcelPickupTime() { return parcelPickupTime; }
    public void setParcelPickupTime(LocalTime parcelPickupTime) { this.parcelPickupTime = parcelPickupTime; }

    public LocalTime getParcelDropoffTime() { return parcelDropoffTime; }
    public void setParcelDropoffTime(LocalTime parcelDropoffTime) { this.parcelDropoffTime = parcelDropoffTime; }

    public BigDecimal getParcelServiceCost() { return parcelServiceCost; }
    public void setParcelServiceCost(BigDecimal parcelServiceCost) { this.parcelServiceCost = parcelServiceCost; }

    public LocalDateTime getParcelPaymentTime() { return parcelPaymentTime; }
    public void setParcelPaymentTime(LocalDateTime parcelPaymentTime) { this.parcelPaymentTime = parcelPaymentTime; }
}
