package com.parcelmanagement.customer.service;

import com.parcelmanagement.customer.dto.CustomerCreateDto;
import com.parcelmanagement.customer.dto.CustomerPreferenceDto;
import com.parcelmanagement.customer.dto.CustomerProfileDto;
import com.parcelmanagement.customer.exception.ResourceNotFoundException;
import com.parcelmanagement.customer.model.Customer;
import com.parcelmanagement.customer.model.CustomerPreference;
import com.parcelmanagement.customer.repository.CustomerPreferenceRepository;
import com.parcelmanagement.customer.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerServiceImpl implements CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerServiceImpl.class);

    private final CustomerRepository customerRepository;
    private final CustomerPreferenceRepository preferenceRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository,
                               CustomerPreferenceRepository preferenceRepository) {
        this.customerRepository = customerRepository;
        this.preferenceRepository = preferenceRepository;
    }

    @Override
    @Transactional
    public CustomerProfileDto createCustomer(CustomerCreateDto dto) {
        log.info("Creating customer profile for userId: {}", dto.getUserId());

        Customer customer = customerRepository.findByUserId(dto.getUserId())
                .orElseGet(() -> new Customer(
                        dto.getUserId(),
                        dto.getCustomerName(),
                        dto.getEmail(),
                        dto.getCountryCode(),
                        dto.getMobileNumber(),
                        dto.getAddress(),
                        dto.getZipCode(),
                        dto.getPostalCode()
                ));

        // Update fields if already exists
        customer.setCustomerName(dto.getCustomerName());
        customer.setEmail(dto.getEmail());
        customer.setCountryCode(dto.getCountryCode());
        customer.setMobileNumber(dto.getMobileNumber());
        customer.setAddress(dto.getAddress());
        customer.setZipCode(dto.getZipCode());
        customer.setPostalCode(dto.getPostalCode());

        CustomerPreference preference = customer.getPreference();
        if (preference == null) {
            preference = new CustomerPreference();
        }

        if (dto.getPreferences() != null) {
            preference.setMailDeliveryNotification(
                    Boolean.TRUE.equals(dto.getPreferences().getMailDeliveryNotification()));
            preference.setSmsNotification(
                    Boolean.TRUE.equals(dto.getPreferences().getSmsNotification()));
            preference.setEmailNotification(
                    Boolean.TRUE.equals(dto.getPreferences().getEmailNotification()));
        }

        customer.setPreference(preference);
        Customer savedCustomer = customerRepository.save(customer);

        log.info("Customer profile successfully saved with ID: {} for userId: {}", savedCustomer.getId(), savedCustomer.getUserId());
        return mapToProfileDto(savedCustomer);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerProfileDto getCustomerByUserId(String userId) {
        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for userId: " + userId));

        return mapToProfileDto(customer);
    }

    private CustomerProfileDto mapToProfileDto(Customer customer) {
        CustomerPreferenceDto prefDto = null;
        if (customer.getPreference() != null) {
            prefDto = new CustomerPreferenceDto(
                    customer.getPreference().getMailDeliveryNotification(),
                    customer.getPreference().getSmsNotification(),
                    customer.getPreference().getEmailNotification()
            );
        }

        return new CustomerProfileDto(
                customer.getUserId(),
                customer.getCustomerName(),
                customer.getEmail(),
                customer.getCountryCode(),
                customer.getMobileNumber(),
                customer.getAddress(),
                customer.getZipCode(),
                customer.getPostalCode(),
                prefDto
        );
    }
}
