package com.parcelmanagement.customer.dto;

public record SupportContactResponse(
        String phone,
        String email,
        String address
) {
}
