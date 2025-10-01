package com.parrainage.schoolsponsorship.model.enums;

/**
 * Énumération des rôles d'utilisateur dans le système
 */
public enum UserRole {
    ADMIN("Administrateur système"),
    SCHOOL("École/Institution"),
    SPONSOR("Parrain/Marraine"),
    PARENT("Parent/Tuteur");

    private final String description;

    UserRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}