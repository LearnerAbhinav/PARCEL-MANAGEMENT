package com.parcelmanagement.customer.dto;

public class CustomerProfileDto {

    private String userId;
    private String customerName;
    private String email;
    private String countryCode;
    private String mobileNumber;
    private String address;
    private String zipCode;
    private String postalCode;
    private CustomerPreferenceDto preferences;

    public CustomerProfileDto() {
    }

    public CustomerProfileDto(String userId, String customerName, String email, String countryCode,
                              String mobileNumber, String address, String zipCode, String postalCode,
                              CustomerPreferenceDto preferences) {
        this.userId = userId;
        this.customerName = customerName;
        this.email = email;
        this.countryCode = countryCode;
        this.mobileNumber = mobileNumber;
        this.address = address;
        this.zipCode = zipCode;
        this.postalCode = postalCode;
        this.preferences = preferences;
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
