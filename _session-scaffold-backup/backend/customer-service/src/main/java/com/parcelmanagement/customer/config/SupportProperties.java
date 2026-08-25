package com.parcelmanagement.customer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Customer-support contact details, sourced from {@code app.support.*} config
 * and returned by {@code GET /api/customers/support-contact}.
 */
@Component
@ConfigurationProperties(prefix = "app.support")
public class SupportProperties {

    private String phone;
    private String email;
    private String address;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
