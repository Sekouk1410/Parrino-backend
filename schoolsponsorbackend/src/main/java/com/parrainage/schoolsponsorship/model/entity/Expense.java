package com.parrainage.schoolsponsorship.model.entity;

import com.parrainage.schoolsponsorship.model.enums.ExpenseType;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Entité représentant une dépense effectuée pour un enfant
 */
@Entity
@Table(name = "expenses")
public class Expense extends BaseEntity {

    @NotNull(message = "Le type de dépense est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(name = "expense_type", nullable = false)
    private ExpenseType expenseType;

    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le montant doit être positif")
    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères")
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "La date de dépense est obligatoire")
    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    @Column(name = "vendor_name", length = 100)
    private String vendorName;

    @Column(name = "receipt_number", length = 50)
    private String receiptNumber;

    @Column(name = "receipt_url")
    private String receiptUrl;

    @Column(name = "invoice_url")
    private String invoiceUrl;

    @Column(name = "justification", columnDefinition = "TEXT")
    private String justification;

    @Column(name = "is_approved")
    private Boolean isApproved = false;

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "approval_date")
    private LocalDate approvalDate;

    @Column(name = "approval_notes", columnDefinition = "TEXT")
    private String approvalNotes;

    @Column(name = "is_reimbursed")
    private Boolean isReimbursed = false;

    @Column(name = "reimbursement_date")
    private LocalDate reimbursementDate;

    @Column(name = "academic_year", length = 20)
    private String academicYear;

    @Column(name = "quarter", length = 10)
    private String quarter;

    @Column(name = "currency", length = 3)
    private String currency = "XOF"; // Franc CFA

    @Column(name = "exchange_rate", precision = 10, scale = 4)
    private BigDecimal exchangeRate = BigDecimal.ONE;

    @Column(name = "tags", length = 500)
    private String tags;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id", nullable = false)
    private Child child;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "school_id", nullable = false)
    private School school;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id")
    private Payment payment;

    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<ExpenseDocument> documents = new HashSet<>();

    // Constructors
    public Expense() {}

    public Expense(ExpenseType expenseType, BigDecimal amount, String description, 
                   LocalDate expenseDate, Child child, School school) {
        this.expenseType = expenseType;
        this.amount = amount;
        this.description = description;
        this.expenseDate = expenseDate;
        this.child = child;
        this.school = school;
    }

    // Getters and Setters
    public ExpenseType getExpenseType() {
        return expenseType;
    }

    public void setExpenseType(ExpenseType expenseType) {
        this.expenseType = expenseType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public void setExpenseDate(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public String getReceiptUrl() {
        return receiptUrl;
    }

    public void setReceiptUrl(String receiptUrl) {
        this.receiptUrl = receiptUrl;
    }

    public String getInvoiceUrl() {
        return invoiceUrl;
    }

    public void setInvoiceUrl(String invoiceUrl) {
        this.invoiceUrl = invoiceUrl;
    }

    public String getJustification() {
        return justification;
    }

    public void setJustification(String justification) {
        this.justification = justification;
    }

    public Boolean getIsApproved() {
        return isApproved;
    }

    public void setIsApproved(Boolean isApproved) {
        this.isApproved = isApproved;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public LocalDate getApprovalDate() {
        return approvalDate;
    }

    public void setApprovalDate(LocalDate approvalDate) {
        this.approvalDate = approvalDate;
    }

    public String getApprovalNotes() {
        return approvalNotes;
    }

    public void setApprovalNotes(String approvalNotes) {
        this.approvalNotes = approvalNotes;
    }

    public Boolean getIsReimbursed() {
        return isReimbursed;
    }

    public void setIsReimbursed(Boolean isReimbursed) {
        this.isReimbursed = isReimbursed;
    }

    public LocalDate getReimbursementDate() {
        return reimbursementDate;
    }

    public void setReimbursementDate(LocalDate reimbursementDate) {
        this.reimbursementDate = reimbursementDate;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public String getQuarter() {
        return quarter;
    }

    public void setQuarter(String quarter) {
        this.quarter = quarter;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public void setExchangeRate(BigDecimal exchangeRate) {
        this.exchangeRate = exchangeRate;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Child getChild() {
        return child;
    }

    public void setChild(Child child) {
        this.child = child;
    }

    public School getSchool() {
        return school;
    }

    public void setSchool(School school) {
        this.school = school;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public Set<ExpenseDocument> getDocuments() {
        return documents;
    }

    public void setDocuments(Set<ExpenseDocument> documents) {
        this.documents = documents;
    }

    // Utility methods
    public void approve(String approvedBy, String notes) {
        this.isApproved = true;
        this.approvedBy = approvedBy;
        this.approvalDate = LocalDate.now();
        this.approvalNotes = notes;
    }

    public void reject(String approvedBy, String reason) {
        this.isApproved = false;
        this.approvedBy = approvedBy;
        this.approvalDate = LocalDate.now();
        this.approvalNotes = reason;
    }

    public void markAsReimbursed() {
        this.isReimbursed = true;
        this.reimbursementDate = LocalDate.now();
    }

    public boolean isPending() {
        return isApproved == null || !isApproved;
    }

    public boolean needsApproval() {
        return isApproved == null;
    }

    public boolean hasDocuments() {
        return documents != null && !documents.isEmpty();
    }

    public boolean isRecent() {
        return expenseDate.isAfter(LocalDate.now().minusDays(30));
    }
}