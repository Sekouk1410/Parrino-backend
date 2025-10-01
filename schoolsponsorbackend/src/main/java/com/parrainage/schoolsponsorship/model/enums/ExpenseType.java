package com.parrainage.schoolsponsorship.model.enums;

/**
 * Énumération des types de dépenses
 */
public enum ExpenseType {
    TUITION("Frais de scolarité"),
    CANTEEN("Cantine"),
    UNIFORM("Uniforme"),
    SUPPLIES("Fournitures scolaires"),
    TRANSPORT("Transport"),
    BOOKS("Livres"),
    MEDICAL("Frais médicaux"),
    EXTRACURRICULAR("Activités extrascolaires"),
    OTHER("Autres");

    private final String description;

    ExpenseType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}