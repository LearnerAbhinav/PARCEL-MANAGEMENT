package com.parcelmanagement.customer.dto;

/**
 * Notification preferences update payload. Fields are nullable so a caller may
 * update a subset; any field left {@code null} keeps its current value.
 */
public record PreferencesRequest(
        Boolean mailDeliveryNotification,
        Boolean smsNotification,
        Boolean emailNotification
) {
}
