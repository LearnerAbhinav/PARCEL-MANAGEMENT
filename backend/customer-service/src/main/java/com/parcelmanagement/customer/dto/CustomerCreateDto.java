package com.parcelmanagement.customer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CustomerCreateDto {

    @NotBlank(message = "User ID is required")
    private String userId;

    @NotBlank(message = "Customer name is required")
    @Size(max = 50, message = "Customer name must not exceed 50 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Name must contain only letters and spaces")
    private String customerName;

    @NotBlank(message = "Email is required")
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "Please provide a valid email address with a proper domain")
    private String email;

    @NotBlank(message = "Country code is required")
    private String countryCode;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^(?!([0-9])\\1{9})[6-9][0-9]{9}$", message = "Enter a valid 10-digit Indian mobile number")
    private String mobileNumber;

    @NotBlank(message = "Address is required")
    @Pattern(regexp = ".*[a-zA-Z].*", message = "Address must contain letters")
    private String address;

    @Pattern(regexp = "^(?!([0-9])\\1{5})[1-9][0-9]{5}$", message = "PIN code must be exactly 6 digits, start with 1-9, and not be repetitive")
    private String zipCode;
    
    @Pattern(regexp = "^(?!([0-9])\\1{5})[1-9][0-9]{5}$", message = "PIN code must be exactly 6 digits, start with 1-9, and not be repetitive")
    private String postalCode;

    private CustomerPreferenceDto preferences;

    public CustomerCreateDto() {
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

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

    public CustomerPreferenceDto getPreferences() {
        return preferences;
    }

    public void setPreferences(CustomerPreferenceDto preferences) {
        this.preferences = preferences;
    }
}
