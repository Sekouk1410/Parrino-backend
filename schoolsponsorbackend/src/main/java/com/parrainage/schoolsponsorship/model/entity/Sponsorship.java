package com.parrainage.schoolsponsorship.model.entity;

import com.parrainage.schoolsponsorship.model.enums.SponsorshipStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Entité représentant la relation de parrainage entre un sponsor et un enfant
 */
@Entity
@Table(name = "sponsorships")
public class Sponsorship extends BaseEntity {

    @NotNull(message = "Le sponsor est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sponsor_id", nullable = false)
    private Sponsor sponsor;

    @NotNull(message = "L'enfant est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id", nullable = false)
    private Child child;

    @NotNull(message = "La date de début est obligatoire")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @NotNull(message = "Le montant mensuel est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le montant mensuel doit être positif")
    @Column(name = "monthly_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyAmount;

    @Column(name = "total_paid", precision = 15, scale = 2)
    private BigDecimal totalPaid = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SponsorshipStatus status = SponsorshipStatus.ACTIVE;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "contract_url")
    private String contractUrl;

    @Column(name = "is_renewable")
    private Boolean isRenewable = true;

    @Column(name = "auto_renew")
    private Boolean autoRenew = false;

    @Column(name = "renewal_date")
    private LocalDate renewalDate;

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    @Column(name = "cancellation_date")
    private LocalDate cancellationDate;

    // Relations
    @OneToMany(mappedBy = "sponsorship", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Payment> payments = new HashSet<>();

    // Constructors
    public Sponsorship() {}

    public Sponsorship(Sponsor sponsor, Child child, LocalDate startDate, BigDecimal monthlyAmount) {
        this.sponsor = sponsor;
        this.child = child;
        this.startDate = startDate;
        this.monthlyAmount = monthlyAmount;
    }

    // Getters and Setters
    public Sponsor getSponsor() {
        return sponsor;
    }

    public void setSponsor(Sponsor sponsor) {
        this.sponsor = sponsor;
    }

    public Child getChild() {
        return child;
    }

    public void setChild(Child child) {
        this.child = child;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getMonthlyAmount() {
        return monthlyAmount;
    }

    public void setMonthlyAmount(BigDecimal monthlyAmount) {
        this.monthlyAmount = monthlyAmount;
    }

    public BigDecimal getTotalPaid() {
        return totalPaid;
    }

    public void setTotalPaid(BigDecimal totalPaid) {
        this.totalPaid = totalPaid;
    }

    public SponsorshipStatus getStatus() {
        return status;
    }

    public void setStatus(SponsorshipStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getContractUrl() {
        return contractUrl;
    }

    public void setContractUrl(String contractUrl) {
        this.contractUrl = contractUrl;
    }

    public Boolean getIsRenewable() {
        return isRenewable;
    }

    public void setIsRenewable(Boolean isRenewable) {
        this.isRenewable = isRenewable;
    }

    public Boolean getAutoRenew() {
        return autoRenew;
    }

    public void setAutoRenew(Boolean autoRenew) {
        this.autoRenew = autoRenew;
    }

    public LocalDate getRenewalDate() {
        return renewalDate;
    }

    public void setRenewalDate(LocalDate renewalDate) {
        this.renewalDate = renewalDate;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public LocalDate getCancellationDate() {
        return cancellationDate;
    }

    public void setCancellationDate(LocalDate cancellationDate) {
        this.cancellationDate = cancellationDate;
    }

    public Set<Payment> getPayments() {
        return payments;
    }

    public void setPayments(Set<Payment> payments) {
        this.payments = payments;
    }

    // Utility methods
    public long getDurationInMonths() {
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        return java.time.temporal.ChronoUnit.MONTHS.between(startDate, end);
    }

    public BigDecimal getExpectedTotal() {
        return monthlyAmount.multiply(BigDecimal.valueOf(getDurationInMonths()));
    }

    public BigDecimal getOutstandingAmount() {
        return getExpectedTotal().subtract(totalPaid);
    }

    public boolean isActive() {
        return status == SponsorshipStatus.ACTIVE;
    }

    public boolean isOverdue() {
        return isActive() && getOutstandingAmount().compareTo(monthlyAmount) > 0;
    }

    public void activate() {
        this.status = SponsorshipStatus.ACTIVE;
        if (child != null) {
            child.setIsSponsored(true);
        }
    }

    public void suspend(String reason) {
        this.status = SponsorshipStatus.SUSPENDED;
        this.cancellationReason = reason;
    }

    public void complete() {
        this.status = SponsorshipStatus.COMPLETED;
        this.endDate = LocalDate.now();
    }

    public void cancel(String reason) {
        this.status = SponsorshipStatus.INACTIVE;
        this.cancellationReason = reason;
        this.cancellationDate = LocalDate.now();
        this.endDate = LocalDate.now();
        if (child != null) {
            child.setIsSponsored(false);
        }
    }
}