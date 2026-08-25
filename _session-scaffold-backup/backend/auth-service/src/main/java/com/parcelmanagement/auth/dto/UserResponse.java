package com.parcelmanagement.auth.dto;

import java.time.Instant;

public record UserResponse(
        String userId,
        String username,
        String email,
        String fullName,
        String role,
        boolean enabled,
        Instant createdAt
) {
}
