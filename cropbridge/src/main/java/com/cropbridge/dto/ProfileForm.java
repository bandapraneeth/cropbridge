package com.cropbridge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ProfileForm {

    @NotBlank(message = "Please enter your name")
    @Size(max = 100, message = "Name is too long")
    private String fullName;

    @NotBlank(message = "Please enter your mobile number")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a 10-digit Indian mobile number")
    private String phone;

    private String district;

    @Size(max = 120, message = "Business name is too long")
    private String businessName;

    private Long marketId;

    private String preferredLanguage = "en";

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }
    public Long getMarketId() { return marketId; }
    public void setMarketId(Long marketId) { this.marketId = marketId; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }
}
