package com.parcelmanagement.auth.service;

import com.parcelmanagement.auth.dto.ApiResponse;
import com.parcelmanagement.auth.dto.AuthResponse;
import com.parcelmanagement.auth.dto.LoginRequest;
import com.parcelmanagement.auth.dto.RegisterRequest;
import com.parcelmanagement.auth.dto.UserProfileDto;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    ApiResponse<String> register(RegisterRequest request);
    UserProfileDto getCurrentUser(String userId);
}
