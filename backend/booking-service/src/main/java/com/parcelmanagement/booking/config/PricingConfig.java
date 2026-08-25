package com.parcelmanagement.booking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Externalized pricing configuration.
 * All rates are loaded from application.yml / environment variables.
 * Per the implementation plan, NO default rates are assumed.
 */
@Configuration
@ConfigurationProperties(prefix = "pricing")
public class PricingConfig {

    private Map<String, BigDecimal> sizeRates;
    private BigDecimal weightRatePerKg;
    private Map<String, BigDecimal> deliverySpeedMultipliers;
    private Map<String, BigDecimal> packagingRates;
    private BigDecimal insuranceRatePercentage;
    private BigDecimal trackingFlatRate;

    // Getters and Setters
    public Map<String, BigDecimal> getSizeRates() { return sizeRates; }
    public void setSizeRates(Map<String, BigDecimal> sizeRates) { this.sizeRates = sizeRates; }

    public BigDecimal getWeightRatePerKg() { return weightRatePerKg; }
    public void setWeightRatePerKg(BigDecimal weightRatePerKg) { this.weightRatePerKg = weightRatePerKg; }

    public Map<String, BigDecimal> getDeliverySpeedMultipliers() { return deliverySpeedMultipliers; }
    public void setDeliverySpeedMultipliers(Map<String, BigDecimal> deliverySpeedMultipliers) { this.deliverySpeedMultipliers = deliverySpeedMultipliers; }

    public Map<String, BigDecimal> getPackagingRates() { return packagingRates; }
    public void setPackagingRates(Map<String, BigDecimal> packagingRates) { this.packagingRates = packagingRates; }

    public BigDecimal getInsuranceRatePercentage() { return insuranceRatePercentage; }
    public void setInsuranceRatePercentage(BigDecimal insuranceRatePercentage) { this.insuranceRatePercentage = insuranceRatePercentage; }

    public BigDecimal getTrackingFlatRate() { return trackingFlatRate; }
    public void setTrackingFlatRate(BigDecimal trackingFlatRate) { this.trackingFlatRate = trackingFlatRate; }
}
