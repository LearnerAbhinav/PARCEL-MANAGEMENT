package com.parcelmanagement.customer.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_preferences")
public class CustomerPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "mail_delivery_notification")
    private Boolean mailDeliveryNotification = false;

    @Column(name = "sms_notification")
    private Boolean smsNotification = false;

    @Column(name = "email_notification")
    private Boolean emailNotification = true;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public CustomerPreference() {
    }

    public CustomerPreference(Boolean mailDeliveryNotification, Boolean smsNotification, Boolean emailNotification) {
        this.mailDeliveryNotification = mailDeliveryNotification;
        this.smsNotification = smsNotification;
        this.emailNotification = emailNotification;
    }

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Boolean getMailDeliveryNotification() {
        return mailDeliveryNotification;
    }

    public void setMailDeliveryNotification(Boolean mailDeliveryNotification) {
        this.mailDeliveryNotification = mailDeliveryNotification;
    }

    public Boolean getSmsNotification() {
        return smsNotification;
    }

    public void setSmsNotification(Boolean smsNotification) {
        this.smsNotification = smsNotification;
    }

    public Boolean getEmailNotification() {
        return emailNotification;
    }

    public void setEmailNotification(Boolean emailNotification) {
        this.emailNotification = emailNotification;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
