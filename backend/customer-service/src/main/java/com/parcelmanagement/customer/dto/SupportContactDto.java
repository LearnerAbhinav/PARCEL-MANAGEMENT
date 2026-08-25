package com.parcelmanagement.customer.dto;

public class SupportContactDto {

    private String contactNumber;
    private String mailId;
    private String address;

    public SupportContactDto() {
    }

    public SupportContactDto(String contactNumber, String mailId, String address) {
        this.contactNumber = contactNumber;
        this.mailId = mailId;
        this.address = address;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getMailId() {
        return mailId;
    }

    public void setMailId(String mailId) {
        this.mailId = mailId;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
