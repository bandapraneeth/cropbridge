package com.cropbridge.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegistrationForm {

    @NotBlank(message = "Please enter your name")
    @Size(max = 100, message = "Name is too long")
    private String fullName;

    @NotBlank(message = "Please enter your email")
    @Email(message = "Enter a valid email address")
    private String email;

    @NotBlank(message = "Please enter your mobile number")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a 10-digit Indian mobile number")
    private String phone;

    /** SELLER or BUYER. */
    private String accountType = "SELLER";

    /** Sellers choose their district. */
    private String district;

    /** Buyers give a business name and choose the market where they trade. */
    @Size(max = 120, message = "Business name is too long")
    private String businessName;

    private Long marketId;

    @NotBlank(message = "Please choose a password")
    @Size(min = 6, max = 60, message = "Password must be 6 to 60 characters")
    private String password;

    @NotBlank(message = "Please repeat the password")
    private String confirmPassword;

    private String preferredLanguage = "en";

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }
    public Long getMarketId() { return marketId; }
    public void setMarketId(Long marketId) { this.marketId = marketId; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }
}
