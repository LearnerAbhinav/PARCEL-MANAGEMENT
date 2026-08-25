package com.parcelmanagement.customer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Payload for creating the current user's customer profile. The userId is taken
 * from the authenticated principal, never from the body.
 */
public record CreateCustomerRequest(

        @NotBlank(message = "Customer name is required")
        @Size(max = 50, message = "Customer name must not exceed 50 characters")
        String customerName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 255)
        String email,

        @Size(max = 10, message = "Country code must not exceed 10 characters")
        String countryCode,

        @NotBlank(message = "Mobile number is required")
        @Pattern(regexp = "\\d{10}", message = "Mobile number must be exactly 10 digits")
        String mobileNumber,

        @NotBlank(message = "Address is required")
        String address,

        @Size(max = 10, message = "Zip code must not exceed 10 characters")
        String zipCode,

        @Size(max = 10, message = "Postal code must not exceed 10 characters")
        String postalCode
) {
}
