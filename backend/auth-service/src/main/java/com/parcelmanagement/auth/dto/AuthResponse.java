package com.parcelmanagement.auth.dto;

import com.parcelmanagement.auth.model.Role;

public class AuthResponse {

    private String token;
    private String tokenType = "Bearer";
    private String userId;
    private Role role;
    private Long expiresIn;

    public AuthResponse() {
    }

    public AuthResponse(String token, String userId, Role role, Long expiresIn) {
        this.token = token;
        this.tokenType = "Bearer";
        this.userId = userId;
        this.role = role;
        this.expiresIn = expiresIn;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }
}
