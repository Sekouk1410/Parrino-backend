package com.parrainage.schoolsponsorship.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Entité représentant un rapport sur un enfant
 */
@Entity
@Table(name = "child_reports")
public class ChildReport extends BaseEntity {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 200, message = "Le titre ne peut pas dépasser 200 caractères")
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @NotNull(message = "La période de début est obligatoire")
    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @NotNull(message = "La période de fin est obligatoire")
    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "report_type", length = 50)
    private String reportType; // MONTHLY, QUARTERLY, ANNUAL, SPECIAL

    @Column(name = "academic_performance", columnDefinition = "TEXT")
    private String academicPerformance;

    @Column(name = "attendance_rate", precision = 5, scale = 2)
    private BigDecimal attendanceRate;

    @Column(name = "days_present")
    private Integer daysPresent;

    @Column(name = "days_absent")
    private Integer daysAbsent;

    @Column(name = "behavior_notes", columnDefinition = "TEXT")
    private String behaviorNotes;

    @Column(name = "health_status", columnDefinition = "TEXT")
    private String healthStatus;

    @Column(name = "extracurricular_activities", columnDefinition = "TEXT")
    private String extracurricularActivities;

    @Column(name = "teacher_comments", columnDefinition = "TEXT")
    private String teacherComments;

    @Column(name = "achievements", columnDefinition = "TEXT")
    private String achievements;

    @Column(name = "challenges", columnDefinition = "TEXT")
    private String challenges;

    @Column(name = "recommendations", columnDefinition = "TEXT")
    private String recommendations;

    @Column(name = "overall_grade", length = 5)
    private String overallGrade;

    @Column(name = "class_rank")
    private Integer classRank;

    @Column(name = "total_students_in_class")
    private Integer totalStudentsInClass;

    @Column(name = "financial_summary", columnDefinition = "TEXT")
    private String financialSummary;

    @Column(name = "expenses_covered", precision = 10, scale = 2)
    private BigDecimal expensesCovered;

    @Column(name = "photo_urls", columnDefinition = "TEXT")
    private String photoUrls; // JSON array of photo URLs

    @Column(name = "is_published")
    private Boolean isPublished = false;

    @Column(name = "published_date")
    private LocalDate publishedDate;

    @Column(name = "generated_by")
    private String generatedBy;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "child_id", nullable = false)
    private Child child;

    @OneToMany(mappedBy = "report", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<SubjectGrade> subjectGrades = new HashSet<>();

    // Constructors
    public ChildReport() {}

    public ChildReport(String title, LocalDate periodStart, LocalDate periodEnd, Child child) {
        this.title = title;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.child = child;
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getPeriodStart() {
        return periodStart;
    }

    public void setPeriodStart(LocalDate periodStart) {
        this.periodStart = periodStart;
    }

    public LocalDate getPeriodEnd() {
        return periodEnd;
    }

    public void setPeriodEnd(LocalDate periodEnd) {
        this.periodEnd = periodEnd;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getAcademicPerformance() {
        return academicPerformance;
    }

    public void setAcademicPerformance(String academicPerformance) {
        this.academicPerformance = academicPerformance;
    }

    public BigDecimal getAttendanceRate() {
        return attendanceRate;
    }

    public void setAttendanceRate(BigDecimal attendanceRate) {
        this.attendanceRate = attendanceRate;
    }

    public Integer getDaysPresent() {
        return daysPresent;
    }

    public void setDaysPresent(Integer daysPresent) {
        this.daysPresent = daysPresent;
    }

    public Integer getDaysAbsent() {
        return daysAbsent;
    }

    public void setDaysAbsent(Integer daysAbsent) {
        this.daysAbsent = daysAbsent;
    }

    public String getBehaviorNotes() {
        return behaviorNotes;
    }

    public void setBehaviorNotes(String behaviorNotes) {
        this.behaviorNotes = behaviorNotes;
    }

    public String getHealthStatus() {
        return healthStatus;
    }

    public void setHealthStatus(String healthStatus) {
        this.healthStatus = healthStatus;
    }

    public String getExtracurricularActivities() {
        return extracurricularActivities;
    }

    public void setExtracurricularActivities(String extracurricularActivities) {
        this.extracurricularActivities = extracurricularActivities;
    }

    public String getTeacherComments() {
        return teacherComments;
    }

    public void setTeacherComments(String teacherComments) {
        this.teacherComments = teacherComments;
    }

    public String getAchievements() {
        return achievements;
    }

    public void setAchievements(String achievements) {
        this.achievements = achievements;
    }

    public String getChallenges() {
        return challenges;
    }

    public void setChallenges(String challenges) {
        this.challenges = challenges;
    }

    public String getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(String recommendations) {
        this.recommendations = recommendations;
    }

    public String getOverallGrade() {
        return overallGrade;
    }

    public void setOverallGrade(String overallGrade) {
        this.overallGrade = overallGrade;
    }

    public Integer getClassRank() {
        return classRank;
    }

    public void setClassRank(Integer classRank) {
        this.classRank = classRank;
    }

    public Integer getTotalStudentsInClass() {
        return totalStudentsInClass;
    }

    public void setTotalStudentsInClass(Integer totalStudentsInClass) {
        this.totalStudentsInClass = totalStudentsInClass;
    }

    public String getFinancialSummary() {
        return financialSummary;
    }

    public void setFinancialSummary(String financialSummary) {
        this.financialSummary = financialSummary;
    }

    public BigDecimal getExpensesCovered() {
        return expensesCovered;
    }

    public void setExpensesCovered(BigDecimal expensesCovered) {
        this.expensesCovered = expensesCovered;
    }

    public String getPhotoUrls() {
        return photoUrls;
    }

    public void setPhotoUrls(String photoUrls) {
        this.photoUrls = photoUrls;
    }

    public Boolean getIsPublished() {
        return isPublished;
    }

    public void setIsPublished(Boolean isPublished) {
        this.isPublished = isPublished;
    }

    public LocalDate getPublishedDate() {
        return publishedDate;
    }

    public void setPublishedDate(LocalDate publishedDate) {
        this.publishedDate = publishedDate;
    }

    public String getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(String generatedBy) {
        this.generatedBy = generatedBy;
    }

    public Child getChild() {
        return child;
    }

    public void setChild(Child child) {
        this.child = child;
    }

    public Set<SubjectGrade> getSubjectGrades() {
        return subjectGrades;
    }

    public void setSubjectGrades(Set<SubjectGrade> subjectGrades) {
        this.subjectGrades = subjectGrades;
    }

    // Utility methods
    public void publish() {
        this.isPublished = true;
        this.publishedDate = LocalDate.now();
    }

    public void unpublish() {
        this.isPublished = false;
        this.publishedDate = null;
    }

    public double getAverageGrade() {
        if (subjectGrades.isEmpty()) return 0.0;
        
        return subjectGrades.stream()
                .mapToDouble(SubjectGrade::getGrade)
                .average()
                .orElse(0.0);
    }

    public int getTotalDays() {
        return (daysPresent != null ? daysPresent : 0) + (daysAbsent != null ? daysAbsent : 0);
    }

    public BigDecimal calculateAttendanceRate() {
        int totalDays = getTotalDays();
        if (totalDays == 0) return BigDecimal.ZERO;
        
        return BigDecimal.valueOf(daysPresent != null ? daysPresent : 0)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totalDays), 2, java.math.RoundingMode.HALF_UP);
    }
}