package com.parcelmanagement.customer.dto;

public record PreferencesResponse(
        boolean mailDeliveryNotification,
        boolean smsNotification,
        boolean emailNotification
) {
}
