package com.parrainage.schoolsponsorship.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * DTO pour les requêtes de paiement Mobile Money
 */
public class MobileMoneyPaymentRequest {

    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(value = "100.0", message = "Le montant minimum est de 100 FCFA")
    @DecimalMax(value = "2000000.0", message = "Le montant maximum est de 2,000,000 FCFA")
    private BigDecimal amount;

    @NotBlank(message = "Le numéro de téléphone est obligatoire")
    @Pattern(regexp = "^(\\+223|00223)?[0-9]{8}$", 
             message = "Format de numéro de téléphone malien invalide")
    private String phoneNumber;

    @NotBlank(message = "Le provider est obligatoire")
    @Pattern(regexp = "^(orange_money|moov_money)$", 
             message = "Provider doit être 'orange_money' ou 'moov_money'")
    private String provider;

    @NotNull(message = "L'ID de l'école est obligatoire")
    private Long schoolId;

    @NotNull(message = "L'ID du parrainage est obligatoire")
    private Long sponsorshipId;

    private Long childId;

    @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères")
    private String description;

    @NotBlank(message = "La devise est obligatoire")
    private String currency = "XOF";

    private String callbackUrl;

    private String returnUrl;

    // Données spécifiques au provider
    private String customerName;
    private String customerEmail;

    // Pour les paiements récurrents
    private Boolean isRecurring = false;
    private String recurringInterval; // MONTHLY, QUARTERLY, YEARLY

    // Constructors
    public MobileMoneyPaymentRequest() {}

    public MobileMoneyPaymentRequest(BigDecimal amount, String phoneNumber, String provider, 
                                   Long schoolId, Long sponsorshipId) {
        this.amount = amount;
        this.phoneNumber = phoneNumber;
        this.provider = provider;
        this.schoolId = schoolId;
        this.sponsorshipId = sponsorshipId;
    }

    // Getters and Setters
    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public Long getSchoolId() {
        return schoolId;
    }

    public void setSchoolId(Long schoolId) {
        this.schoolId = schoolId;
    }

    public Long getSponsorshipId() {
        return sponsorshipId;
    }

    public void setSponsorshipId(Long sponsorshipId) {
        this.sponsorshipId = sponsorshipId;
    }

    public Long getChildId() {
        return childId;
    }

    public void setChildId(Long childId) {
        this.childId = childId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public void setCallbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
    }

    public String getReturnUrl() {
        return returnUrl;
    }

    public void setReturnUrl(String returnUrl) {
        this.returnUrl = returnUrl;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public Boolean getIsRecurring() {
        return isRecurring;
    }

    public void setIsRecurring(Boolean isRecurring) {
        this.isRecurring = isRecurring;
    }

    public String getRecurringInterval() {
        return recurringInterval;
    }

    public void setRecurringInterval(String recurringInterval) {
        this.recurringInterval = recurringInterval;
    }

    // Utility methods
    public boolean isOrangeMoney() {
        return "orange_money".equals(provider);
    }

    public boolean isMoovMoney() {
        return "moov_money".equals(provider);
    }

    public String getFormattedPhoneNumber() {
        if (phoneNumber == null) return null;
        
        // Normaliser le numéro au format malien
        String cleaned = phoneNumber.replaceAll("[^0-9]", "");
        
        if (cleaned.startsWith("223")) {
            cleaned = cleaned.substring(3);
        }
        
        if (cleaned.length() == 8) {
            return "+223" + cleaned;
        }
        
        return phoneNumber;
    }
}