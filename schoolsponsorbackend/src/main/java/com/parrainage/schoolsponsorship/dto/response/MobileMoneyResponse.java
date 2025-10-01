package com.parrainage.schoolsponsorship.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO pour les réponses des paiements Mobile Money
 */
public class MobileMoneyResponse {

    private String transactionId;
    private String externalTransactionId;
    private String status; // PENDING, PROCESSING, COMPLETED, FAILED, CANCELLED
    private BigDecimal amount;
    private BigDecimal fees;
    private BigDecimal netAmount;
    private String currency;
    private String provider; // orange_money, moov_money
    private String phoneNumber;
    private String message;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime transactionDate;
    private LocalDateTime expiryDate;
    private String paymentUrl;
    private String qrCode;
    private String receiptNumber;
    private String providerReference;
    private String customerName;
    private String merchantName;
    private Boolean requiresUserAction;
    private String actionUrl;
    private String actionMessage;

    // Constructors
    public MobileMoneyResponse() {}

    public MobileMoneyResponse(String transactionId, String status, BigDecimal amount, String provider) {
        this.transactionId = transactionId;
        this.status = status;
        this.amount = amount;
        this.provider = provider;
        this.transactionDate = LocalDateTime.now();
    }

    // Static factory methods
    public static MobileMoneyResponse success(String transactionId, BigDecimal amount, String provider) {
        MobileMoneyResponse response = new MobileMoneyResponse(transactionId, "PENDING", amount, provider);
        response.setMessage("Transaction initiée avec succès");
        return response;
    }

    public static MobileMoneyResponse completed(String transactionId, BigDecimal amount, String provider, 
                                              String receiptNumber) {
        MobileMoneyResponse response = new MobileMoneyResponse(transactionId, "COMPLETED", amount, provider);
        response.setMessage("Paiement complété avec succès");
        response.setReceiptNumber(receiptNumber);
        return response;
    }

    public static MobileMoneyResponse failed(String transactionId, String errorCode, String errorMessage) {
        MobileMoneyResponse response = new MobileMoneyResponse();
        response.setTransactionId(transactionId);
        response.setStatus("FAILED");
        response.setErrorCode(errorCode);
        response.setErrorMessage(errorMessage);
        response.setMessage("Échec du paiement");
        response.setTransactionDate(LocalDateTime.now());
        return response;
    }

    public static MobileMoneyResponse pending(String transactionId, BigDecimal amount, String provider, 
                                            String actionMessage, String actionUrl) {
        MobileMoneyResponse response = new MobileMoneyResponse(transactionId, "PENDING", amount, provider);
        response.setMessage("Paiement en attente de confirmation");
        response.setRequiresUserAction(true);
        response.setActionMessage(actionMessage);
        response.setActionUrl(actionUrl);
        return response;
    }

    // Getters and Setters
    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getExternalTransactionId() {
        return externalTransactionId;
    }

    public void setExternalTransactionId(String externalTransactionId) {
        this.externalTransactionId = externalTransactionId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getFees() {
        return fees;
    }

    public void setFees(BigDecimal fees) {
        this.fees = fees;
    }

    public BigDecimal getNetAmount() {
        return netAmount;
    }

    public void setNetAmount(BigDecimal netAmount) {
        this.netAmount = netAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getPaymentUrl() {
        return paymentUrl;
    }

    public void setPaymentUrl(String paymentUrl) {
        this.paymentUrl = paymentUrl;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public String getProviderReference() {
        return providerReference;
    }

    public void setProviderReference(String providerReference) {
        this.providerReference = providerReference;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    public Boolean getRequiresUserAction() {
        return requiresUserAction;
    }

    public void setRequiresUserAction(Boolean requiresUserAction) {
        this.requiresUserAction = requiresUserAction;
    }

    public String getActionUrl() {
        return actionUrl;
    }

    public void setActionUrl(String actionUrl) {
        this.actionUrl = actionUrl;
    }

    public String getActionMessage() {
        return actionMessage;
    }

    public void setActionMessage(String actionMessage) {
        this.actionMessage = actionMessage;
    }

    // Utility methods
    public boolean isSuccessful() {
        return "COMPLETED".equals(status);
    }

    public boolean isPending() {
        return "PENDING".equals(status) || "PROCESSING".equals(status);
    }

    public boolean isFailed() {
        return "FAILED".equals(status) || "CANCELLED".equals(status);
    }

    public boolean needsUserAction() {
        return Boolean.TRUE.equals(requiresUserAction);
    }

    public void calculateNetAmount() {
        if (amount != null && fees != null) {
            this.netAmount = amount.subtract(fees);
        } else if (amount != null) {
            this.netAmount = amount;
        }
    }
}