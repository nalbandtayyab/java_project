package com.sms.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Minimal form DTO for student self-service profile edits.
 * Limits binding strictly to mobile and address so other fields cannot be tampered with.
 */
public class ContactForm {

    @NotBlank(message = "Mobile number is required.")
    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be exactly 10 digits.")
    private String mobile;

    @NotBlank(message = "Address is required.")
    @Size(max = 255, message = "Address must be at most 255 characters.")
    private String address;

    public ContactForm() {
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
