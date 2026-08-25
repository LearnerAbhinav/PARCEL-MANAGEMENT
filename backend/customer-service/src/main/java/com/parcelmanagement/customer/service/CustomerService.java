package com.parcelmanagement.customer.service;

import com.parcelmanagement.customer.dto.CustomerCreateDto;
import com.parcelmanagement.customer.dto.CustomerProfileDto;

public interface CustomerService {
    CustomerProfileDto createCustomer(CustomerCreateDto dto);
    CustomerProfileDto getCustomerByUserId(String userId);
}
