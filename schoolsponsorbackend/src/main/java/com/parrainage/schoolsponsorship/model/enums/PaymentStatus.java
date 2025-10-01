package com.parrainage.schoolsponsorship.model.enums;

/**
 * Énumération des statuts de paiement
 */
public enum PaymentStatus {
    PENDING("En attente"),
    PROCESSING("En cours de traitement"),
    COMPLETED("Terminé"),
    FAILED("Échoué"),
    CANCELLED("Annulé"),
    REFUNDED("Remboursé");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}