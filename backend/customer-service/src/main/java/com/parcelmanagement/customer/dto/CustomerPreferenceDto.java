package com.parcelmanagement.customer.dto;

public class CustomerPreferenceDto {

    private Boolean mailDeliveryNotification = false;
    private Boolean smsNotification = false;
    private Boolean emailNotification = true;

    public CustomerPreferenceDto() {
    }

    public CustomerPreferenceDto(Boolean mailDeliveryNotification, Boolean smsNotification, Boolean emailNotification) {
        this.mailDeliveryNotification = mailDeliveryNotification;
        this.smsNotification = smsNotification;
        this.emailNotification = emailNotification;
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
}
