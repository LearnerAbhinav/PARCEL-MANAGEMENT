package com.parcelmanagement.booking.service;

import com.parcelmanagement.booking.config.PricingConfig;
import com.parcelmanagement.booking.exception.PricingConfigurationException;
import com.parcelmanagement.booking.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pricing engine — calculates booking cost from externalized configuration.
 * Price is NEVER determined by the frontend.
 */
@Service
public class PricingService {

    private static final Logger log = LoggerFactory.getLogger(PricingService.class);
    private final PricingConfig pricingConfig;

    public PricingService(PricingConfig pricingConfig) {
        this.pricingConfig = pricingConfig;
    }

    public BookingPrice calculatePrice(ParcelSize size, BigDecimal weight,
                                       DeliverySpeed deliverySpeed,
                                       PackagingPreference packagingPreference,
                                       boolean insuranceOptedIn,
                                       boolean trackingOptedIn) {

        BigDecimal sizeCost = getSizeRate(size);
        BigDecimal weightCost = getWeightCost(weight);
        BigDecimal shippingMultiplier = getDeliverySpeedMultiplier(deliverySpeed);
        BigDecimal packagingCost = getPackagingRate(packagingPreference);

        // Base cost = sizeCost + weightCost
        BigDecimal baseCost = sizeCost.add(weightCost);

        // Shipping cost = baseCost * multiplier (for express, multiplier > 1)
        BigDecimal shippingCost = baseCost.multiply(shippingMultiplier).subtract(baseCost)
                .setScale(2, RoundingMode.HALF_UP);
        if (shippingCost.compareTo(BigDecimal.ZERO) < 0) {
            shippingCost = BigDecimal.ZERO;
        }

        // Insurance cost = percentage of (baseCost + shippingCost)
        BigDecimal insuranceCost = BigDecimal.ZERO;
        if (insuranceOptedIn) {
            BigDecimal insurancePercentage = getInsuranceRatePercentage();
            insuranceCost = baseCost.add(shippingCost)
                    .multiply(insurancePercentage)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        // Tracking cost = flat rate
        BigDecimal trackingCost = BigDecimal.ZERO;
        if (trackingOptedIn) {
            trackingCost = getTrackingFlatRate();
        }

        // Total
        BigDecimal totalCost = baseCost
                .add(shippingCost)
                .add(packagingCost)
                .add(insuranceCost)
                .add(trackingCost)
                .setScale(2, RoundingMode.HALF_UP);

        BookingPrice price = new BookingPrice();
        price.setBaseCost(baseCost.setScale(2, RoundingMode.HALF_UP));
        price.setSizeCost(sizeCost.setScale(2, RoundingMode.HALF_UP));
        price.setWeightCost(weightCost.setScale(2, RoundingMode.HALF_UP));
        price.setShippingCost(shippingCost);
        price.setPackagingCost(packagingCost.setScale(2, RoundingMode.HALF_UP));
        price.setInsuranceCost(insuranceCost);
        price.setTrackingCost(trackingCost.setScale(2, RoundingMode.HALF_UP));
        price.setTotalCost(totalCost);

        log.debug("Price calculated: size={}, weight={}, speed={}, packaging={}, insurance={}, tracking={} => total={}",
                size, weight, deliverySpeed, packagingPreference, insuranceOptedIn, trackingOptedIn, totalCost);

        return price;
    }

    private BigDecimal getSizeRate(ParcelSize size) {
        if (pricingConfig.getSizeRates() == null || !pricingConfig.getSizeRates().containsKey(size.name())) {
            throw new PricingConfigurationException("Pricing configuration missing for parcel size: " + size.name());
        }
        return pricingConfig.getSizeRates().get(size.name());
    }

    private BigDecimal getWeightCost(BigDecimal weight) {
        BigDecimal ratePerKg = pricingConfig.getWeightRatePerKg();
        if (ratePerKg == null) {
            throw new PricingConfigurationException("Pricing configuration missing for weight-rate-per-kg");
        }
        return weight.multiply(ratePerKg).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal getDeliverySpeedMultiplier(DeliverySpeed speed) {
        if (pricingConfig.getDeliverySpeedMultipliers() == null ||
                !pricingConfig.getDeliverySpeedMultipliers().containsKey(speed.name())) {
            throw new PricingConfigurationException("Pricing configuration missing for delivery speed: " + speed.name());
        }
        return pricingConfig.getDeliverySpeedMultipliers().get(speed.name());
    }

    private BigDecimal getPackagingRate(PackagingPreference preference) {
        if (pricingConfig.getPackagingRates() == null ||
                !pricingConfig.getPackagingRates().containsKey(preference.name())) {
            throw new PricingConfigurationException("Pricing configuration missing for packaging: " + preference.name());
        }
        return pricingConfig.getPackagingRates().get(preference.name());
    }

    private BigDecimal getInsuranceRatePercentage() {
        BigDecimal rate = pricingConfig.getInsuranceRatePercentage();
        if (rate == null) {
            throw new PricingConfigurationException("Pricing configuration missing for insurance-rate-percentage");
        }
        return rate;
    }

    private BigDecimal getTrackingFlatRate() {
        BigDecimal rate = pricingConfig.getTrackingFlatRate();
        if (rate == null) {
            throw new PricingConfigurationException("Pricing configuration missing for tracking-flat-rate");
        }
        return rate;
    }
}
