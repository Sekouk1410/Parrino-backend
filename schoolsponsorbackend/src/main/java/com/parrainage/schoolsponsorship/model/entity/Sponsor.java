package com.parrainage.schoolsponsorship.model.entity;

import com.parrainage.schoolsponsorship.model.enums.SponsorshipStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * Entité représentant un parrain dans le système
 */
@Entity
@Table(name = "sponsors")
public class Sponsor extends BaseEntity {

    @Column(name = "organization_name", length = 100)
    private String organizationName;

    @Column(name = "occupation", length = 100)
    private String occupation;

    @Column(name = "income_range", length = 50)
    private String incomeRange;

    @Column(name = "motivation", columnDefinition = "TEXT")
    private String motivation;

    @Column(name = "preferred_age_group", length = 50)
    private String preferredAgeGroup;

    @Column(name = "preferred_gender", length = 10)
    private String preferredGender;

    @Column(name = "preferred_location", length = 100)
    private String preferredLocation;

    @Column(name = "monthly_budget", precision = 10, scale = 2)
    private BigDecimal monthlyBudget;

    @Column(name = "total_contributed", precision = 15, scale = 2)
    private BigDecimal totalContributed = BigDecimal.ZERO;

    @Column(name = "is_anonymous")
    private Boolean isAnonymous = false;

    @Column(name = "communication_preference", length = 50)
    private String communicationPreference = "EMAIL";

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SponsorshipStatus status = SponsorshipStatus.ACTIVE;

    @Column(name = "verification_document_url")
    private String verificationDocumentUrl;

    @Column(name = "is_verified")
    private Boolean isVerified = false;

    @Column(name = "tax_receipt_required")
    private Boolean taxReceiptRequired = false;

    @Column(name = "max_children_sponsored")
    private Integer maxChildrenSponsored = 1;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "sponsor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Sponsorship> sponsorships = new HashSet<>();

    @OneToMany(mappedBy = "sponsor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Payment> payments = new HashSet<>();

    // Constructors
    public Sponsor() {}

    public Sponsor(User user) {
        this.user = user;
    }

    // Getters and Setters
    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public String getIncomeRange() {
        return incomeRange;
    }

    public void setIncomeRange(String incomeRange) {
        this.incomeRange = incomeRange;
    }

    public String getMotivation() {
        return motivation;
    }

    public void setMotivation(String motivation) {
        this.motivation = motivation;
    }

    public String getPreferredAgeGroup() {
        return preferredAgeGroup;
    }

    public void setPreferredAgeGroup(String preferredAgeGroup) {
        this.preferredAgeGroup = preferredAgeGroup;
    }

    public String getPreferredGender() {
        return preferredGender;
    }

    public void setPreferredGender(String preferredGender) {
        this.preferredGender = preferredGender;
    }

    public String getPreferredLocation() {
        return preferredLocation;
    }

    public void setPreferredLocation(String preferredLocation) {
        this.preferredLocation = preferredLocation;
    }

    public BigDecimal getMonthlyBudget() {
        return monthlyBudget;
    }

    public void setMonthlyBudget(BigDecimal monthlyBudget) {
        this.monthlyBudget = monthlyBudget;
    }

    public BigDecimal getTotalContributed() {
        return totalContributed;
    }

    public void setTotalContributed(BigDecimal totalContributed) {
        this.totalContributed = totalContributed;
    }

    public Boolean getIsAnonymous() {
        return isAnonymous;
    }

    public void setIsAnonymous(Boolean isAnonymous) {
        this.isAnonymous = isAnonymous;
    }

    public String getCommunicationPreference() {
        return communicationPreference;
    }

    public void setCommunicationPreference(String communicationPreference) {
        this.communicationPreference = communicationPreference;
    }

    public SponsorshipStatus getStatus() {
        return status;
    }

    public void setStatus(SponsorshipStatus status) {
        this.status = status;
    }

    public String getVerificationDocumentUrl() {
        return verificationDocumentUrl;
    }

    public void setVerificationDocumentUrl(String verificationDocumentUrl) {
        this.verificationDocumentUrl = verificationDocumentUrl;
    }

    public Boolean getIsVerified() {
        return isVerified;
    }

    public void setIsVerified(Boolean isVerified) {
        this.isVerified = isVerified;
    }

    public Boolean getTaxReceiptRequired() {
        return taxReceiptRequired;
    }

    public void setTaxReceiptRequired(Boolean taxReceiptRequired) {
        this.taxReceiptRequired = taxReceiptRequired;
    }

    public Integer getMaxChildrenSponsored() {
        return maxChildrenSponsored;
    }

    public void setMaxChildrenSponsored(Integer maxChildrenSponsored) {
        this.maxChildrenSponsored = maxChildrenSponsored;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Set<Sponsorship> getSponsorships() {
        return sponsorships;
    }

    public void setSponsorships(Set<Sponsorship> sponsorships) {
        this.sponsorships = sponsorships;
    }

    public Set<Payment> getPayments() {
        return payments;
    }

    public void setPayments(Set<Payment> payments) {
        this.payments = payments;
    }

    // Utility methods
    public int getCurrentSponsorshipCount() {
        return (int) sponsorships.stream()
                .filter(s -> s.getStatus() == SponsorshipStatus.ACTIVE)
                .count();
    }

    public boolean canSponsorMoreChildren() {
        return getCurrentSponsorshipCount() < maxChildrenSponsored;
    }

    public BigDecimal getAverageMonthlyContribution() {
        if (sponsorships.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return totalContributed.divide(BigDecimal.valueOf(sponsorships.size()), 2, 
                java.math.RoundingMode.HALF_UP);
    }
}