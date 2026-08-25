package com.parcelmanagement.customer.service;

import com.parcelmanagement.customer.dto.SupportContactDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SupportServiceImpl implements SupportService {

    private final String phone;
    private final String email;
    private final String address;

    public SupportServiceImpl(
            @Value("${support.contact.phone:}") String phone,
            @Value("${support.contact.email:}") String email,
            @Value("${support.contact.address:}") String address) {
        this.phone = phone != null && !phone.trim().isEmpty() ? phone.trim() : "Support phone line is currently being configured";
        this.email = email != null && !email.trim().isEmpty() ? email.trim() : "support-desk@parcelmanagement.internal";
        this.address = address != null && !address.trim().isEmpty() ? address.trim() : "Parcel Operations Support Center";
    }

    @Override
    public SupportContactDto getSupportContact() {
        return new SupportContactDto(phone, email, address);
    }
}
