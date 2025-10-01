package com.parrainage.schoolsponsorship.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Set;

/**
 * Entité représentant une école dans le système
 */
@Entity
@Table(name = "schools",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "registration_number"),
           @UniqueConstraint(columnNames = "email")
       })
public class School extends BaseEntity {

    @NotBlank(message = "Le nom de l'école est obligatoire")
    @Size(max = 100, message = "Le nom de l'école ne peut pas dépasser 100 caractères")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Le numéro d'enregistrement est obligatoire")
    @Size(max = 50, message = "Le numéro d'enregistrement ne peut pas dépasser 50 caractères")
    @Column(name = "registration_number", nullable = false, unique = true, length = 50)
    private String registrationNumber;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @NotBlank(message = "L'adresse est obligatoire")
    @Column(name = "address", nullable = false, columnDefinition = "TEXT")
    private String address;

    @NotBlank(message = "La ville est obligatoire")
    @Size(max = 50, message = "La ville ne peut pas dépasser 50 caractères")
    @Column(name = "city", nullable = false, length = 50)
    private String city;

    @Size(max = 50, message = "La région ne peut pas dépasser 50 caractères")
    @Column(name = "region", length = 50)
    private String region;

    @Size(max = 50, message = "Le pays ne peut pas dépasser 50 caractères")
    @Column(name = "country", length = 50)
    private String country = "Mali";

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Format de téléphone invalide")
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Email(message = "Format d'email invalide")
    @Size(max = 100, message = "L'email ne peut pas dépasser 100 caractères")
    @Column(name = "email", unique = true, length = 100)
    private String email;

    @Column(name = "website_url")
    private String websiteUrl;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "director_name", length = 100)
    private String directorName;

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Format de téléphone invalide")
    @Column(name = "director_phone", length = 20)
    private String directorPhone;

    @Email(message = "Format d'email invalide")
    @Column(name = "director_email", length = 100)
    private String directorEmail;

    @Column(name = "establishment_date")
    private java.time.LocalDate establishmentDate;

    @Column(name = "student_capacity")
    private Integer studentCapacity;

    @Column(name = "current_student_count")
    private Integer currentStudentCount = 0;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "is_verified")
    private Boolean isVerified = false;

    @Column(name = "bank_account_number")
    private String bankAccountNumber;

    @Column(name = "bank_name")
    private String bankName;

    @Column(name = "mobile_money_number")
    private String mobileMoneyNumber;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "school", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Child> children = new HashSet<>();

    @OneToMany(mappedBy = "school", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Payment> payments = new HashSet<>();

    @OneToMany(mappedBy = "school", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Expense> expenses = new HashSet<>();

    // Constructors
    public School() {}

    public School(String name, String registrationNumber, String address, 
                  String city, User user) {
        this.name = name;
        this.registrationNumber = registrationNumber;
        this.address = address;
        this.city = city;
        this.user = user;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getDirectorName() {
        return directorName;
    }

    public void setDirectorName(String directorName) {
        this.directorName = directorName;
    }

    public String getDirectorPhone() {
        return directorPhone;
    }

    public void setDirectorPhone(String directorPhone) {
        this.directorPhone = directorPhone;
    }

    public String getDirectorEmail() {
        return directorEmail;
    }

    public void setDirectorEmail(String directorEmail) {
        this.directorEmail = directorEmail;
    }

    public java.time.LocalDate getEstablishmentDate() {
        return establishmentDate;
    }

    public void setEstablishmentDate(java.time.LocalDate establishmentDate) {
        this.establishmentDate = establishmentDate;
    }

    public Integer getStudentCapacity() {
        return studentCapacity;
    }

    public void setStudentCapacity(Integer studentCapacity) {
        this.studentCapacity = studentCapacity;
    }

    public Integer getCurrentStudentCount() {
        return currentStudentCount;
    }

    public void setCurrentStudentCount(Integer currentStudentCount) {
        this.currentStudentCount = currentStudentCount;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsVerified() {
        return isVerified;
    }

    public void setIsVerified(Boolean isVerified) {
        this.isVerified = isVerified;
    }

    public String getBankAccountNumber() {
        return bankAccountNumber;
    }

    public void setBankAccountNumber(String bankAccountNumber) {
        this.bankAccountNumber = bankAccountNumber;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getMobileMoneyNumber() {
        return mobileMoneyNumber;
    }

    public void setMobileMoneyNumber(String mobileMoneyNumber) {
        this.mobileMoneyNumber = mobileMoneyNumber;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Set<Child> getChildren() {
        return children;
    }

    public void setChildren(Set<Child> children) {
        this.children = children;
    }

    public Set<Payment> getPayments() {
        return payments;
    }

    public void setPayments(Set<Payment> payments) {
        this.payments = payments;
    }

    public Set<Expense> getExpenses() {
        return expenses;
    }

    public void setExpenses(Set<Expense> expenses) {
        this.expenses = expenses;
    }

    // Utility methods
    public double getOccupancyRate() {
        if (studentCapacity == null || studentCapacity == 0) {
            return 0.0;
        }
        return (double) currentStudentCount / studentCapacity * 100;
    }

    public boolean hasCapacity() {
        return studentCapacity == null || currentStudentCount < studentCapacity;
    }
}