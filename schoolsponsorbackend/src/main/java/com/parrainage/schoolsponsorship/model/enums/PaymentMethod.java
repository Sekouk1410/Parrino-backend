package com.parrainage.schoolsponsorship.model.enums;

/**
 * Énumération des méthodes de paiement disponibles
 */
public enum PaymentMethod {
    ORANGE_MONEY("Orange Money"),
    MOOV_MONEY("Moov Money"),
    BANK_CARD("Carte bancaire"),
    PAYPAL("PayPal"),
    BANK_TRANSFER("Virement bancaire"),
    CASH("Espèces");

    private final String description;

    PaymentMethod(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}