package com.parcelmanagement.booking.dto;

import com.parcelmanagement.booking.model.DeliverySpeed;
import com.parcelmanagement.booking.model.PackagingPreference;
import com.parcelmanagement.booking.model.ParcelSize;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class PriceCalculationRequest {

    @NotNull(message = "Parcel size is required for price calculation")
    private ParcelSize parcelSize;

    @NotNull(message = "Parcel weight is required for price calculation")
    @DecimalMin(value = "0.01", message = "Parcel weight must be greater than 0")
    @DecimalMax(value = "500.00", message = "Parcel weight cannot exceed 500 kg")
    private BigDecimal parcelWeight;

    @NotNull(message = "Delivery speed is required for price calculation")
    private DeliverySpeed deliverySpeed;

    @NotNull(message = "Packaging preference is required for price calculation")
    private PackagingPreference packagingPreference;

    private Boolean insuranceOptedIn = false;
    private Boolean trackingOptedIn = false;

    // Getters and Setters
    public ParcelSize getParcelSize() { return parcelSize; }
    public void setParcelSize(ParcelSize parcelSize) { this.parcelSize = parcelSize; }

    public BigDecimal getParcelWeight() { return parcelWeight; }
    public void setParcelWeight(BigDecimal parcelWeight) { this.parcelWeight = parcelWeight; }

    public DeliverySpeed getDeliverySpeed() { return deliverySpeed; }
    public void setDeliverySpeed(DeliverySpeed deliverySpeed) { this.deliverySpeed = deliverySpeed; }

    public PackagingPreference getPackagingPreference() { return packagingPreference; }
    public void setPackagingPreference(PackagingPreference packagingPreference) { this.packagingPreference = packagingPreference; }

    public Boolean getInsuranceOptedIn() { return insuranceOptedIn; }
    public void setInsuranceOptedIn(Boolean insuranceOptedIn) { this.insuranceOptedIn = insuranceOptedIn; }

    public Boolean getTrackingOptedIn() { return trackingOptedIn; }
    public void setTrackingOptedIn(Boolean trackingOptedIn) { this.trackingOptedIn = trackingOptedIn; }
}
