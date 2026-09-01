package com.parcelmanagement.auth.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    // 1. Personal Information (US-3)
    @NotBlank(message = "Customer name is required")
    @Size(max = 50, message = "Customer name must not exceed 50 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Name must contain only letters and spaces")
    private String customerName;

    @NotBlank(message = "Email is required")
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "Please provide a valid email address with a proper domain")
    private String email;

    @NotBlank(message = "Country code is required")
    @Size(max = 6, message = "Country code is invalid")
    private String countryCode;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^(?!([0-9])\\1{9})[6-9][0-9]{9}$", message = "Enter a valid 10-digit Indian mobile number")
    private String mobileNumber;

    @NotBlank(message = "Address is required")
    @Pattern(regexp = ".*[a-zA-Z].*", message = "Address must contain letters")
    private String address;

    @NotBlank(message = "ZIP code is required")
    @Pattern(regexp = "^(?!([0-9])\\1{5})[1-9][0-9]{5}$", message = "PIN code must be exactly 6 digits, start with 1-9, and not be repetitive")
    private String zipCode;

    @NotBlank(message = "Postal code is required")
    @Pattern(regexp = "^(?!([0-9])\\1{5})[1-9][0-9]{5}$", message = "PIN code must be exactly 6 digits, start with 1-9, and not be repetitive")
    private String postalCode;

    // 2. Username and Password (US-3)
    @NotBlank(message = "User ID is required")
    @Size(min = 5, max = 20, message = "User ID must be between 5 and 20 characters")
    private String userId;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 30, message = "Password must be between 8 and 30 characters")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).+$",
        message = "Password must contain at least one uppercase letter, one lowercase letter, and one special character"
    )
    private String password;

    @NotBlank(message = "Confirm password is required")
    @Size(max = 30, message = "Confirm password must not exceed 30 characters")
    private String confirmPassword;

    // 3. Preferences (US-3)
    @Valid
    private CustomerPreferencesDto preferences = new CustomerPreferencesDto();

    public RegisterRequest() {
    }

    // Getters and Setters
    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId != null ? userId.trim() : null;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public CustomerPreferencesDto getPreferences() {
        return preferences;
    }

    public void setPreferences(CustomerPreferencesDto preferences) {
        this.preferences = preferences;
    }
}
