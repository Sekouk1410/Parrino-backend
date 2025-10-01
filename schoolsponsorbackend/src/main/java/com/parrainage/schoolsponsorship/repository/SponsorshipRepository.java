package com.parrainage.schoolsponsorship.repository;

import com.parrainage.schoolsponsorship.model.entity.Sponsorship;
import com.parrainage.schoolsponsorship.model.enums.SponsorshipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité Sponsorship
 */
@Repository
public interface SponsorshipRepository extends JpaRepository<Sponsorship, Long> {

    List<Sponsorship> findBySponsorId(Long sponsorId);

    Page<Sponsorship> findBySponsorId(Long sponsorId, Pageable pageable);

    List<Sponsorship> findByChildId(Long childId);

    Page<Sponsorship> findByChildId(Long childId, Pageable pageable);

    List<Sponsorship> findByStatus(SponsorshipStatus status);

    Page<Sponsorship> findByStatus(SponsorshipStatus status, Pageable pageable);

    Optional<Sponsorship> findBySponsorIdAndChildIdAndStatus(Long sponsorId, Long childId, SponsorshipStatus status);

    @Query("SELECT sp FROM Sponsorship sp WHERE sp.sponsor.id = :sponsorId AND sp.status = 'ACTIVE'")
    List<Sponsorship> findActiveSponsorshipsBySponsor(@Param("sponsorId") Long sponsorId);

    @Query("SELECT sp FROM Sponsorship sp WHERE sp.child.id = :childId AND sp.status = 'ACTIVE'")
    Optional<Sponsorship> findActiveSponsorshipByChild(@Param("childId") Long childId);

    @Query("SELECT sp FROM Sponsorship sp WHERE sp.status = 'ACTIVE'")
    List<Sponsorship> findActiveSponshorships();

    @Query("SELECT sp FROM Sponsorship sp WHERE sp.status = 'ACTIVE'")
    Page<Sponsorship> findActiveSponshorships(Pageable pageable);

    @Query("SELECT sp FROM Sponsorship sp WHERE sp.renewalDate <= :date AND sp.status = 'ACTIVE' AND sp.isRenewable = true")
    List<Sponsorship> findSponsorshipsForRenewal(@Param("date") LocalDate date);

    @Query("SELECT sp FROM Sponsorship sp WHERE sp.endDate <= :date AND sp.status = 'ACTIVE'")
    List<Sponsorship> findExpiredSponsorships(@Param("date") LocalDate date);

    @Query("SELECT sp FROM Sponsorship sp WHERE " +
           "(:sponsorId IS NULL OR sp.sponsor.id = :sponsorId) AND " +
           "(:childId IS NULL OR sp.child.id = :childId) AND " +
           "(:status IS NULL OR sp.status = :status) AND " +
           "(:startDate IS NULL OR sp.startDate >= :startDate) AND " +
           "(:endDate IS NULL OR sp.endDate <= :endDate)")
    Page<Sponsorship> findSponsorshipsWithFilters(
        @Param("sponsorId") Long sponsorId,
        @Param("childId") Long childId,
        @Param("status") SponsorshipStatus status,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        Pageable pageable
    );

    @Query("SELECT COUNT(sp) FROM Sponsorship sp WHERE sp.status = 'ACTIVE'")
    long countActiveSponsorships();

    @Query("SELECT COUNT(sp) FROM Sponsorship sp WHERE sp.status = :status")
    long countSponsorshipsByStatus(@Param("status") SponsorshipStatus status);

    @Query("SELECT SUM(sp.monthlyAmount) FROM Sponsorship sp WHERE sp.status = 'ACTIVE'")
    BigDecimal getTotalMonthlyCommitments();

    @Query("SELECT SUM(sp.totalPaid) FROM Sponsorship sp WHERE sp.status IN ('ACTIVE', 'COMPLETED')")
    BigDecimal getTotalPaidAmount();

    @Query("SELECT AVG(sp.monthlyAmount) FROM Sponsorship sp WHERE sp.status = 'ACTIVE'")
    BigDecimal getAverageMonthlyAmount();

    @Query("SELECT sp.status, COUNT(sp) FROM Sponsorship sp GROUP BY sp.status")
    List<Object[]> getSponsorshipStatisticsByStatus();

    @Query("SELECT YEAR(sp.startDate), MONTH(sp.startDate), COUNT(sp) FROM Sponsorship sp WHERE sp.startDate >= :startDate GROUP BY YEAR(sp.startDate), MONTH(sp.startDate) ORDER BY YEAR(sp.startDate), MONTH(sp.startDate)")
    List<Object[]> getSponsorshipStatisticsByMonth(@Param("startDate") LocalDate startDate);

    @Query("SELECT sp FROM Sponsorship sp WHERE sp.status = 'ACTIVE' ORDER BY sp.totalPaid DESC")
    Page<Sponsorship> findTopSponsorshipsByPaidAmount(Pageable pageable);

    @Query("SELECT sp FROM Sponsorship sp WHERE sp.status = 'ACTIVE' ORDER BY sp.monthlyAmount DESC")
    Page<Sponsorship> findTopSponsorshipsByMonthlyAmount(Pageable pageable);

    @Query("SELECT sp FROM Sponsorship sp WHERE sp.status = 'ACTIVE' AND sp.totalPaid < (sp.monthlyAmount * FUNCTION('DATEDIFF', CURRENT_DATE, sp.startDate) / 30)")
    List<Sponsorship> findOverdueSponsorships();

    @Query("SELECT sp FROM Sponsorship sp WHERE sp.autoRenew = true AND sp.renewalDate <= :date AND sp.status = 'ACTIVE'")
    List<Sponsorship> findSponsorshipsForAutoRenewal(@Param("date") LocalDate date);

    @Query("SELECT sp FROM Sponsorship sp JOIN sp.child c JOIN c.school s WHERE s.city = :city AND sp.status = 'ACTIVE'")
    List<Sponsorship> findActiveSponsorshipsByCity(@Param("city") String city);

    @Query("SELECT sp FROM Sponsorship sp JOIN sp.child c JOIN c.school s WHERE s.region = :region AND sp.status = 'ACTIVE'")
    List<Sponsorship> findActiveSponsorshipsByRegion(@Param("region") String region);

    @Query("SELECT s.city, COUNT(sp) FROM Sponsorship sp JOIN sp.child c JOIN c.school s WHERE sp.status = 'ACTIVE' GROUP BY s.city ORDER BY COUNT(sp) DESC")
    List<Object[]> getSponsorshipStatisticsByCity();

    @Query("SELECT FUNCTION('DATEDIFF', CURRENT_DATE, sp.startDate) / 365.25 as years, COUNT(sp) FROM Sponsorship sp WHERE sp.status IN ('ACTIVE', 'COMPLETED') GROUP BY years ORDER BY years")
    List<Object[]> getSponsorshipDurationStatistics();
}