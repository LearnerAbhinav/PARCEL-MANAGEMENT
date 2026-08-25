package com.parcelmanagement.booking.controller;

import com.parcelmanagement.booking.dto.*;
import com.parcelmanagement.booking.model.BookingPrice;
import com.parcelmanagement.booking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Booking Service", description = "Booking CRUD, Price Calculation, Invoice, and History APIs")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('OFFICER')")
    @Operation(summary = "Create Booking",
               description = "Creates a new parcel booking (US-6: Customer, US-7: Officer). " +
                             "For Customers, sender info is pre-populated and read-only. " +
                             "For Officers, sender fields are editable.")
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @Valid @RequestBody BookingRequest request,
            Authentication authentication,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        String userId = authentication.getName();
        String role = extractRole(authentication);

        BookingResponse response = bookingService.createBooking(request, userId, role, authorization);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Booking created successfully", response));
    }

    @PatchMapping("/{bookingId}/status")
    @PreAuthorize("hasRole('OFFICER')")
    @Operation(summary = "Update booking status",
               description = "Officer/internal sync when tracking status changes.")
    public ResponseEntity<ApiResponse<BookingResponse>> updateBookingStatus(
            @PathVariable String bookingId,
            @RequestBody java.util.Map<String, String> body,
            Authentication authentication) {

        String status = body != null ? body.get("status") : null;
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("status is required");
        }
        BookingResponse response = bookingService.updateStatus(bookingId, status, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Booking status updated", response));
    }

    @GetMapping("/{bookingId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('OFFICER')")
    @Operation(summary = "Get Booking by Booking ID",
               description = "Retrieves booking details by the 12-digit Booking ID. " +
                             "Customers can only access their own bookings.")
    public ResponseEntity<ApiResponse<BookingResponse>> getBooking(
            @PathVariable String bookingId,
            Authentication authentication) {

        String userId = authentication.getName();
        String role = extractRole(authentication);

        BookingResponse response = bookingService.getBookingByBookingId(bookingId, userId, role);
        return ResponseEntity.ok(ApiResponse.success("Booking retrieved successfully", response));
    }

    @PostMapping("/calculate-price")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('OFFICER')")
    @Operation(summary = "Calculate Price",
               description = "Calculates the booking price based on parcel size, weight, shipping, " +
                             "packaging, and additional services. Price is computed server-side only.")
    public ResponseEntity<ApiResponse<BookingResponse.PriceBreakdown>> calculatePrice(
            @Valid @RequestBody PriceCalculationRequest request) {

        BookingPrice price = bookingService.calculatePrice(request);

        BookingResponse.PriceBreakdown pb = new BookingResponse.PriceBreakdown();
        pb.setBaseCost(price.getBaseCost());
        pb.setSizeCost(price.getSizeCost());
        pb.setWeightCost(price.getWeightCost());
        pb.setShippingCost(price.getShippingCost());
        pb.setPackagingCost(price.getPackagingCost());
        pb.setInsuranceCost(price.getInsuranceCost());
        pb.setTrackingCost(price.getTrackingCost());
        pb.setTotalCost(price.getTotalCost());

        return ResponseEntity.ok(ApiResponse.success("Price calculated successfully", pb));
    }

    @GetMapping("/{bookingId}/invoice")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('OFFICER')")
    @Operation(summary = "Get Invoice Data",
               description = "Retrieves invoice data for a booking (US-9). " +
                             "Both Customer and Officer can view invoices. " +
                             "Customers can only view their own invoices.")
    public ResponseEntity<ApiResponse<InvoiceResponse>> getInvoice(
            @PathVariable String bookingId,
            Authentication authentication) {

        String userId = authentication.getName();
        String role = extractRole(authentication);

        InvoiceResponse invoice = bookingService.getInvoice(bookingId, userId, role);
        return ResponseEntity.ok(ApiResponse.success("Invoice retrieved successfully", invoice));
    }

    @GetMapping("/customer/history")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Customer Booking History",
               description = "Retrieves paginated booking history for the authenticated customer (US-15). " +
                             "Displays: Customer ID, Booking ID, Booking Date, Receiver Name, " +
                             "Delivered Address, Amount, Status. Previous/Next navigation supported.")
    public ResponseEntity<ApiResponse<PagedResponse<BookingHistoryRow>>> getCustomerHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        String userId = authentication.getName();
        Pageable pageable = PageRequest.of(page, size);

        PagedResponse<BookingHistoryRow> history = bookingService.getCustomerHistory(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Customer booking history retrieved", history));
    }

    @GetMapping("/officer/history")
    @PreAuthorize("hasRole('OFFICER')")
    @Operation(summary = "Officer Booking History",
               description = "Retrieves paginated booking history searched by Customer ID and Date Range (US-16). " +
                             "Displays: Customer ID, Booking ID, Booking Date, Receiver Name, " +
                             "Delivered Address, Amount, Status. Previous/Next navigation supported.")
    public ResponseEntity<ApiResponse<PagedResponse<BookingHistoryRow>>> getOfficerHistory(
            @RequestParam String customerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        Pageable pageable = PageRequest.of(page, size);

        PagedResponse<BookingHistoryRow> history = bookingService.getOfficerHistory(
                customerId, startDateTime, endDateTime, pageable);
        return ResponseEntity.ok(ApiResponse.success("Officer booking history retrieved", history));
    }

    private String extractRole(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5)) // Remove "ROLE_" prefix
                .findFirst()
                .orElse("CUSTOMER");
    }
}
