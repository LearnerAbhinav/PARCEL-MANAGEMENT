package com.parcelmanagement.tracking.controller;

import com.parcelmanagement.tracking.dto.ApiResponse;
import com.parcelmanagement.tracking.dto.StatusUpdateRequest;
import com.parcelmanagement.tracking.dto.TrackingCreateRequest;
import com.parcelmanagement.tracking.dto.TrackingResponse;
import com.parcelmanagement.tracking.service.TrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tracking")
@Tag(name = "Tracking Service", description = "Parcel Tracking & Delivery Status APIs (US-10, US-11, US-13)")
public class TrackingController {

    private final TrackingService trackingService;

    public TrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('OFFICER')")
    @Operation(summary = "Initialize Tracking Record",
               description = "Called by Booking Service or Officer to initialize the tracking aggregate with status BOOKED upon successful booking creation.")
    public ResponseEntity<ApiResponse<TrackingResponse>> createTrackingRecord(
            @Valid @RequestBody TrackingCreateRequest request,
            Authentication authentication) {

        if (request.getCreatedByUserId() == null && authentication != null) {
            request.setCreatedByUserId(authentication.getName());
            request.setCreatedByRole(extractRole(authentication));
        }

        TrackingResponse response = trackingService.createTrackingRecord(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tracking record initialized successfully", response));
    }

    @GetMapping("/{bookingId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('OFFICER')")
    @Operation(summary = "Get Tracking Status & History",
               description = "Queries real-time milestone tracking by 12-digit Booking ID (US-10). " +
                             "Customers can only view their own shipments. Officers can view any shipment.")
    public ResponseEntity<ApiResponse<TrackingResponse>> getTrackingStatus(
            @PathVariable String bookingId,
            Authentication authentication) {

        String userId = authentication.getName();
        String role = extractRole(authentication);

        TrackingResponse response = trackingService.getTrackingStatus(bookingId, userId, role);
        return ResponseEntity.ok(ApiResponse.success("Tracking status retrieved successfully", response));
    }

    @GetMapping("/shipped")
    @PreAuthorize("hasRole('OFFICER')")
    @Operation(summary = "Get All Shipped Packages (Officer only)",
               description = "Retrieves all packages sorted latest activity first (US-11).")
    public ResponseEntity<ApiResponse<List<TrackingResponse>>> getAllShippedPackages() {
        List<TrackingResponse> packages = trackingService.getAllShippedPackages();
        return ResponseEntity.ok(ApiResponse.success("Shipped packages retrieved", packages));
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('OFFICER')")
    @Operation(summary = "Search Packages (Officer only)",
               description = "Searches packages by Booking ID or Customer ID (US-11).")
    public ResponseEntity<ApiResponse<List<TrackingResponse>>> searchPackages(
            @RequestParam(required = false) String bookingId,
            @RequestParam(required = false) String customerId) {

        List<TrackingResponse> packages = trackingService.searchTracking(bookingId, customerId);
        return ResponseEntity.ok(ApiResponse.success("Search completed", packages));
    }

    @PostMapping("/{bookingId}/status")
    @PreAuthorize("hasRole('OFFICER')")
    @Operation(summary = "Update Delivery Status (Officer only)",
               description = "Transitions package delivery status per state machine rules (US-13): " +
                             "BOOKED -> PICKED_UP -> IN_TRANSIT -> DELIVERED / RETURNED.")
    public ResponseEntity<ApiResponse<TrackingResponse>> updateDeliveryStatus(
            @PathVariable String bookingId,
            @Valid @RequestBody StatusUpdateRequest request,
            Authentication authentication,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        String officerUserId = authentication.getName();
        String officerRole = extractRole(authentication);

        TrackingResponse response = trackingService.updateDeliveryStatus(bookingId, request, officerUserId, officerRole, authorization);
        return ResponseEntity.ok(ApiResponse.success("Delivery status updated successfully", response));
    }

    private String extractRole(Authentication authentication) {
        if (authentication == null) return "CUSTOMER";
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .findFirst()
                .orElse("CUSTOMER");
    }
}
