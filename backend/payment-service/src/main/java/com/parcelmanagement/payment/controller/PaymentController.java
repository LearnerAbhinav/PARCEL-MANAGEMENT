package com.parcelmanagement.payment.controller;

import com.parcelmanagement.payment.dto.ApiResponse;
import com.parcelmanagement.payment.dto.PaymentRequest;
import com.parcelmanagement.payment.dto.PaymentResponse;
import com.parcelmanagement.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payment Service", description = "Mock Payment Processing APIs (US-8)")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Process Payment",
               description = "Processes a mock payment for a booking (US-8 — Customer only). " +
                             "Accepts Debit/Credit card details with 16-digit card number, MM/YY expiry, " +
                             "and 3-digit CVV. CVV is NEVER stored. Returns 'Payment Successful' with Booking ID.")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(
            @Valid @RequestBody PaymentRequest request,
            Authentication authentication,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        String userId = authentication.getName();
        PaymentResponse response = paymentService.processPayment(request, userId, authorization);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment Successful", response));
    }

    @GetMapping("/booking/{bookingId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('OFFICER')")
    @Operation(summary = "Get Payment by Booking ID",
               description = "Retrieves payment details for a specific booking. " +
                             "Both Customer (own) and Officer can view payments. " +
                             "Used for Invoice page (US-9).")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByBookingId(
            @PathVariable String bookingId,
            Authentication authentication) {

        String userId = authentication.getName();
        String role = extractRole(authentication);

        PaymentResponse response = paymentService.getPaymentByBookingId(bookingId, userId, role);
        return ResponseEntity.ok(ApiResponse.success("Payment retrieved successfully", response));
    }

    private String extractRole(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .findFirst()
                .orElse("CUSTOMER");
    }
}
