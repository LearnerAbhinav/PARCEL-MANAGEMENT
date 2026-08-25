package com.parcelmanagement.customer.dto;

import java.time.Instant;

public record CustomerResponse(
        String userId,
        String customerName,
        String email,
        String countryCode,
        String mobileNumber,
        String address,
        String zipCode,
        String postalCode,
        PreferencesResponse preferences,
        Instant createdAt
) {
}
