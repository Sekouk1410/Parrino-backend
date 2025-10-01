package com.parrainage.schoolsponsorship.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Entité représentant les notes par matière dans un rapport
 */
@Entity
@Table(name = "subject_grades")
public class SubjectGrade extends BaseEntity {

    @NotBlank(message = "Le nom de la matière est obligatoire")
    @Column(name = "subject_name", nullable = false, length = 100)
    private String subjectName;

    @NotNull(message = "La note est obligatoire")
    @DecimalMin(value = "0.0", message = "La note ne peut pas être négative")
    @DecimalMax(value = "20.0", message = "La note ne peut pas dépasser 20")
    @Column(name = "grade", nullable = false)
    private Double grade;

    @Column(name = "max_grade")
    private Double maxGrade = 20.0;

    @Column(name = "teacher_name", length = 100)
    private String teacherName;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @Column(name = "subject_code", length = 20)
    private String subjectCode;

    @Column(name = "coefficient")
    private Double coefficient = 1.0;

    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private ChildReport report;

    // Constructors
    public SubjectGrade() {}

    public SubjectGrade(String subjectName, Double grade, ChildReport report) {
        this.subjectName = subjectName;
        this.grade = grade;
        this.report = report;
    }

    // Getters and Setters
    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public Double getGrade() {
        return grade;
    }

    public void setGrade(Double grade) {
        this.grade = grade;
    }

    public Double getMaxGrade() {
        return maxGrade;
    }

    public void setMaxGrade(Double maxGrade) {
        this.maxGrade = maxGrade;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public Double getCoefficient() {
        return coefficient;
    }

    public void setCoefficient(Double coefficient) {
        this.coefficient = coefficient;
    }

    public ChildReport getReport() {
        return report;
    }

    public void setReport(ChildReport report) {
        this.report = report;
    }

    // Utility methods
    public double getPercentage() {
        if (maxGrade == null || maxGrade == 0) return 0.0;
        return (grade / maxGrade) * 100;
    }

    public String getLetterGrade() {
        double percentage = getPercentage();
        if (percentage >= 90) return "A";
        if (percentage >= 80) return "B";
        if (percentage >= 70) return "C";
        if (percentage >= 60) return "D";
        return "F";
    }

    public boolean isPassing() {
        return getPercentage() >= 60; // 60% as passing grade
    }

    public double getWeightedGrade() {
        return grade * (coefficient != null ? coefficient : 1.0);
    }
}