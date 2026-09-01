package com.parcelmanagement.booking.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO for booking status update requests (PATCH /{bookingId}/status).
 * Replaces the raw Map<String, String> that provided no validation.
 */
public class StatusUpdateDto {

    @NotBlank(message = "Status is required")
    private String status;

    public StatusUpdateDto() {
    }

    public StatusUpdateDto(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
