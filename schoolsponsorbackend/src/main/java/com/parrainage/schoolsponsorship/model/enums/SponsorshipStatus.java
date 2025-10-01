package com.parrainage.schoolsponsorship.model.enums;

/**
 * Énumération des statuts de parrainage
 */
public enum SponsorshipStatus {
    ACTIVE("Actif"),
    INACTIVE("Inactif"),
    SUSPENDED("Suspendu"),
    COMPLETED("Terminé");

    private final String description;

    SponsorshipStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}