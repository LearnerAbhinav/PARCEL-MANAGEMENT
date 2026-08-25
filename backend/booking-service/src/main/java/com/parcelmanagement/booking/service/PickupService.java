package com.parcelmanagement.booking.service;

import com.parcelmanagement.booking.dto.PickupScheduleRequest;
import com.parcelmanagement.booking.dto.PickupScheduleResponse;

public interface PickupService {

    /**
     * Schedule a pickup for a booking (US-12 — Officer only).
     */
    PickupScheduleResponse schedulePickup(PickupScheduleRequest request, String officerUserId);

    /**
     * Get the pickup schedule for a booking.
     */
    PickupScheduleResponse getPickupSchedule(String bookingId);
}
