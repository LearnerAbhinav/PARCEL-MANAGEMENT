package com.parcelmanagement.auth.service;

import com.parcelmanagement.auth.client.CustomerServiceClient;
import com.parcelmanagement.auth.dto.*;
import com.parcelmanagement.auth.exception.BadRequestException;
import com.parcelmanagement.auth.exception.InvalidCredentialsException;
import com.parcelmanagement.auth.exception.ResourceNotFoundException;
import com.parcelmanagement.auth.exception.UserAlreadyExistsException;
import com.parcelmanagement.auth.model.Role;
import com.parcelmanagement.auth.model.User;
import com.parcelmanagement.auth.repository.UserRepository;
import com.parcelmanagement.auth.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final CustomerServiceClient customerServiceClient;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtTokenProvider tokenProvider,
                           CustomerServiceClient customerServiceClient) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.customerServiceClient = customerServiceClient;
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("Attempting login for userId: {}", request.getUserId());

        User user = userRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid User ID or Password"));

        if (!user.getActive()) {
            throw new InvalidCredentialsException("Account is deactivated. Please contact support.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Password mismatch for userId: {}", request.getUserId());
            throw new InvalidCredentialsException("Invalid User ID or Password");
        }

        String token = tokenProvider.generateToken(user.getUserId(), user.getRole());
        log.info("Login successful for userId: {} with role: {}", user.getUserId(), user.getRole());

        return new AuthResponse(token, user.getUserId(), user.getRole(), tokenProvider.getExpirationMs());
    }

    @Override
    @Transactional
    public ApiResponse<String> register(RegisterRequest request) {
        log.info("Processing customer registration for userId: {}", request.getUserId());

        // Validate password confirmation
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Password and Confirm Password do not match");
        }

        // Check if userId already exists
        if (userRepository.existsByUserId(request.getUserId())) {
            throw new UserAlreadyExistsException("User ID '" + request.getUserId() + "' is already registered. Please choose another.");
        }

        // Create and save User in auth_db
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        User user = new User(request.getUserId(), hashedPassword, Role.CUSTOMER);
        userRepository.save(user);

        log.info("User entity created for userId: {}", request.getUserId());

        // Propagate customer profile and preferences to customer-service
        customerServiceClient.createCustomerProfile(request);

        return ApiResponse.success("Consumer Registration successful", request.getUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileDto getCurrentUser(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        return new UserProfileDto(user.getUserId(), user.getRole(), user.getActive());
    }
}
