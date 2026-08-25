package com.parcelmanagement.booking.controller;

import com.parcelmanagement.booking.dto.ApiResponse;
import com.parcelmanagement.booking.dto.PickupScheduleRequest;
import com.parcelmanagement.booking.dto.PickupScheduleResponse;
import com.parcelmanagement.booking.service.PickupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pickups")
@Tag(name = "Pickup Scheduling", description = "Officer pickup scheduling APIs (US-12)")
public class PickupController {

    private final PickupService pickupService;

    public PickupController(PickupService pickupService) {
        this.pickupService = pickupService;
    }

    @PostMapping
    @PreAuthorize("hasRole('OFFICER')")
    @Operation(summary = "Schedule Pickup",
               description = "Officer schedules pickup for a booking by Booking ID with date and time (US-12). " +
                             "Saves the information with proper message and validation.")
    public ResponseEntity<ApiResponse<PickupScheduleResponse>> schedulePickup(
            @Valid @RequestBody PickupScheduleRequest request,
            Authentication authentication) {

        String officerUserId = authentication.getName();
        PickupScheduleResponse response = pickupService.schedulePickup(request, officerUserId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Pickup scheduled successfully", response));
    }

    @GetMapping("/{bookingId}")
    @PreAuthorize("hasRole('OFFICER')")
    @Operation(summary = "Get Pickup Schedule",
               description = "Retrieves the pickup schedule for a specific booking.")
    public ResponseEntity<ApiResponse<PickupScheduleResponse>> getPickupSchedule(
            @PathVariable String bookingId) {

        PickupScheduleResponse response = pickupService.getPickupSchedule(bookingId);
        return ResponseEntity.ok(ApiResponse.success("Pickup schedule retrieved", response));
    }
}
