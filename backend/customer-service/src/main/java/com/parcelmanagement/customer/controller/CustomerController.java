package com.parcelmanagement.customer.controller;

import com.parcelmanagement.customer.dto.ApiResponse;
import com.parcelmanagement.customer.dto.CustomerCreateDto;
import com.parcelmanagement.customer.dto.CustomerProfileDto;
import com.parcelmanagement.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customer", description = "Customer Profile and Preferences Management APIs")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    @Operation(summary = "Create or Update Customer Profile", description = "Internal or registration-time creation of customer details & preferences.")
    public ResponseEntity<ApiResponse<CustomerProfileDto>> createCustomer(@Valid @RequestBody CustomerCreateDto dto) {
        CustomerProfileDto created = customerService.createCustomer(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Customer profile created successfully", created));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Get Logged-in Customer Profile", description = "Returns the customer's own details to populate home page (US-4) and pre-populate sender details in booking (US-6).")
    public ResponseEntity<ApiResponse<CustomerProfileDto>> getMyProfile(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Unauthenticated request"));
        }
        CustomerProfileDto profile = customerService.getCustomerByUserId(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Customer profile retrieved", profile));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('OFFICER')")
    @Operation(summary = "Get Customer Profile by User ID (Officer only)", description = "Allows an officer to search customer details when creating bookings or checking records (US-7, US-11, US-16).")
    public ResponseEntity<ApiResponse<CustomerProfileDto>> getCustomerByUserId(@PathVariable String userId) {
        CustomerProfileDto profile = customerService.getCustomerByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("Customer profile retrieved", profile));
    }
}
