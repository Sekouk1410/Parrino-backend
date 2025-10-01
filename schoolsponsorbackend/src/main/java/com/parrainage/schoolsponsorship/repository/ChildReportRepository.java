package com.parrainage.schoolsponsorship.repository;

import com.parrainage.schoolsponsorship.model.entity.ChildReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository pour l'entité ChildReport
 */
@Repository
public interface ChildReportRepository extends JpaRepository<ChildReport, Long> {

    List<ChildReport> findByChildId(Long childId);

    Page<ChildReport> findByChildId(Long childId, Pageable pageable);

    List<ChildReport> findByReportType(String reportType);

    Page<ChildReport> findByReportType(String reportType, Pageable pageable);

    @Query("SELECT r FROM ChildReport r WHERE r.isPublished = true")
    List<ChildReport> findPublishedReports();

    @Query("SELECT r FROM ChildReport r WHERE r.isPublished = true")
    Page<ChildReport> findPublishedReports(Pageable pageable);

    @Query("SELECT r FROM ChildReport r WHERE r.isPublished = false OR r.isPublished IS NULL")
    List<ChildReport> findUnpublishedReports();

    @Query("SELECT r FROM ChildReport r WHERE r.child.id = :childId AND r.isPublished = true ORDER BY r.periodEnd DESC")
    List<ChildReport> findPublishedReportsByChild(@Param("childId") Long childId);

    @Query("SELECT r FROM ChildReport r WHERE r.child.id = :childId AND r.reportType = :reportType ORDER BY r.periodEnd DESC")
    List<ChildReport> findReportsByChildAndType(@Param("childId") Long childId, @Param("reportType") String reportType);

    @Query("SELECT r FROM ChildReport r WHERE r.periodStart >= :startDate AND r.periodEnd <= :endDate")
    List<ChildReport> findReportsByPeriod(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT r FROM ChildReport r WHERE r.child.school.id = :schoolId")
    List<ChildReport> findReportsBySchool(@Param("schoolId") Long schoolId);

    @Query("SELECT r FROM ChildReport r WHERE r.child.school.id = :schoolId")
    Page<ChildReport> findReportsBySchool(@Param("schoolId") Long schoolId, Pageable pageable);

    @Query("SELECT r FROM ChildReport r JOIN r.child.sponsorships s WHERE s.sponsor.id = :sponsorId AND s.status = 'ACTIVE' AND r.isPublished = true")
    List<ChildReport> findReportsBySponsor(@Param("sponsorId") Long sponsorId);

    @Query("SELECT r FROM ChildReport r JOIN r.child.sponsorships s WHERE s.sponsor.id = :sponsorId AND s.status = 'ACTIVE' AND r.isPublished = true")
    Page<ChildReport> findReportsBySponsor(@Param("sponsorId") Long sponsorId, Pageable pageable);

    @Query("SELECT r FROM ChildReport r WHERE " +
           "(:childId IS NULL OR r.child.id = :childId) AND " +
           "(:schoolId IS NULL OR r.child.school.id = :schoolId) AND " +
           "(:reportType IS NULL OR r.reportType = :reportType) AND " +
           "(:isPublished IS NULL OR r.isPublished = :isPublished) AND " +
           "(:startDate IS NULL OR r.periodStart >= :startDate) AND " +
           "(:endDate IS NULL OR r.periodEnd <= :endDate)")
    Page<ChildReport> findReportsWithFilters(
        @Param("childId") Long childId,
        @Param("schoolId") Long schoolId,
        @Param("reportType") String reportType,
        @Param("isPublished") Boolean isPublished,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        Pageable pageable
    );

    @Query("SELECT COUNT(r) FROM ChildReport r WHERE r.isPublished = true")
    long countPublishedReports();

    @Query("SELECT COUNT(r) FROM ChildReport r WHERE r.isPublished = false OR r.isPublished IS NULL")
    long countUnpublishedReports();

    @Query("SELECT r.reportType, COUNT(r) FROM ChildReport r WHERE r.isPublished = true GROUP BY r.reportType ORDER BY COUNT(r) DESC")
    List<Object[]> getReportStatisticsByType();

    @Query("SELECT YEAR(r.publishedDate), MONTH(r.publishedDate), COUNT(r) FROM ChildReport r WHERE r.isPublished = true AND r.publishedDate IS NOT NULL GROUP BY YEAR(r.publishedDate), MONTH(r.publishedDate) ORDER BY YEAR(r.publishedDate), MONTH(r.publishedDate)")
    List<Object[]> getMonthlyReportStatistics();

    @Query("SELECT s.name, COUNT(r) FROM ChildReport r JOIN r.child c JOIN c.school s WHERE r.isPublished = true GROUP BY s.name ORDER BY COUNT(r) DESC")
    List<Object[]> getReportStatisticsBySchool();

    @Query("SELECT r FROM ChildReport r WHERE r.child.id = :childId ORDER BY r.periodEnd DESC")
    List<ChildReport> findLatestReportsByChild(@Param("childId") Long childId, Pageable pageable);

    @Query("SELECT r FROM ChildReport r WHERE r.child.id = :childId AND r.periodStart <= :date AND r.periodEnd >= :date")
    List<ChildReport> findReportsByChildAndDate(@Param("childId") Long childId, @Param("date") LocalDate date);

    @Query("SELECT AVG(r.attendanceRate) FROM ChildReport r WHERE r.child.id = :childId AND r.attendanceRate IS NOT NULL")
    Double getAverageAttendanceRateForChild(@Param("childId") Long childId);

    @Query("SELECT r FROM ChildReport r WHERE r.attendanceRate < :minAttendanceRate AND r.isPublished = true")
    List<ChildReport> findReportsWithLowAttendance(@Param("minAttendanceRate") Double minAttendanceRate);

    @Query("SELECT DISTINCT r.reportType FROM ChildReport r ORDER BY r.reportType")
    List<String> findAllReportTypes();

    @Query("SELECT r FROM ChildReport r WHERE r.generatedBy = :generatedBy")
    List<ChildReport> findReportsByGenerator(@Param("generatedBy") String generatedBy);

    @Query("SELECT r FROM ChildReport r WHERE r.child.id = :childId AND r.reportType = :reportType AND r.periodStart >= :startDate ORDER BY r.periodStart DESC")
    List<ChildReport> findRecentReportsByChildAndType(
        @Param("childId") Long childId,
        @Param("reportType") String reportType,
        @Param("startDate") LocalDate startDate
    );
}