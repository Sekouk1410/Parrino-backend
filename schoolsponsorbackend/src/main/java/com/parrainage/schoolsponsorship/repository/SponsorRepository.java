package com.parrainage.schoolsponsorship.repository;

import com.parrainage.schoolsponsorship.model.entity.Sponsor;
import com.parrainage.schoolsponsorship.model.enums.SponsorshipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité Sponsor
 */
@Repository
public interface SponsorRepository extends JpaRepository<Sponsor, Long> {

    Optional<Sponsor> findByUserId(Long userId);

    List<Sponsor> findByStatus(SponsorshipStatus status);

    Page<Sponsor> findByStatus(SponsorshipStatus status, Pageable pageable);

    @Query("SELECT s FROM Sponsor s WHERE s.isVerified = true AND s.status = :status")
    List<Sponsor> findVerifiedSponsorsByStatus(@Param("status") SponsorshipStatus status);

    @Query("SELECT s FROM Sponsor s WHERE s.isVerified = true AND s.status = 'ACTIVE'")
    Page<Sponsor> findVerifiedActiveSponsors(Pageable pageable);

    @Query("SELECT s FROM Sponsor s JOIN s.sponsorships sp WHERE sp.status = 'ACTIVE' GROUP BY s HAVING COUNT(sp) < s.maxChildrenSponsored")
    List<Sponsor> findSponsorsWithAvailableCapacity();

    @Query("SELECT s FROM Sponsor s WHERE s.monthlyBudget >= :minBudget AND s.status = 'ACTIVE'")
    List<Sponsor> findSponsorsByMinimumBudget(@Param("minBudget") BigDecimal minBudget);

    @Query("SELECT s FROM Sponsor s WHERE s.preferredLocation = :location AND s.status = 'ACTIVE'")
    List<Sponsor> findSponsorsByPreferredLocation(@Param("location") String location);

    @Query("SELECT s FROM Sponsor s WHERE s.preferredGender = :gender AND s.status = 'ACTIVE'")
    List<Sponsor> findSponsorsByPreferredGender(@Param("gender") String gender);

    @Query("SELECT s FROM Sponsor s WHERE s.preferredAgeGroup = :ageGroup AND s.status = 'ACTIVE'")
    List<Sponsor> findSponsorsByPreferredAgeGroup(@Param("ageGroup") String ageGroup);

    @Query("SELECT s FROM Sponsor s WHERE " +
           "(:status IS NULL OR s.status = :status) AND " +
           "(:isVerified IS NULL OR s.isVerified = :isVerified) AND " +
           "(:minBudget IS NULL OR s.monthlyBudget >= :minBudget) AND " +
           "(:maxBudget IS NULL OR s.monthlyBudget <= :maxBudget) AND " +
           "(:location IS NULL OR LOWER(s.preferredLocation) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(LOWER(s.user.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.user.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.organizationName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Sponsor> findSponsorsWithFilters(
        @Param("status") SponsorshipStatus status,
        @Param("isVerified") Boolean isVerified,
        @Param("minBudget") BigDecimal minBudget,
        @Param("maxBudget") BigDecimal maxBudget,
        @Param("location") String location,
        @Param("search") String search,
        Pageable pageable
    );

    @Query("SELECT COUNT(s) FROM Sponsor s WHERE s.status = 'ACTIVE'")
    long countActiveSponsors();

    @Query("SELECT COUNT(s) FROM Sponsor s WHERE s.isVerified = true")
    long countVerifiedSponsors();

    @Query("SELECT SUM(s.totalContributed) FROM Sponsor s WHERE s.status = 'ACTIVE'")
    BigDecimal getTotalContributions();

    @Query("SELECT AVG(s.monthlyBudget) FROM Sponsor s WHERE s.status = 'ACTIVE' AND s.monthlyBudget IS NOT NULL")
    BigDecimal getAverageMonthlyBudget();

    @Query("SELECT s.preferredLocation, COUNT(s) FROM Sponsor s WHERE s.status = 'ACTIVE' AND s.preferredLocation IS NOT NULL GROUP BY s.preferredLocation ORDER BY COUNT(s) DESC")
    List<Object[]> getSponsorStatisticsByLocation();

    @Query("SELECT s.preferredAgeGroup, COUNT(s) FROM Sponsor s WHERE s.status = 'ACTIVE' AND s.preferredAgeGroup IS NOT NULL GROUP BY s.preferredAgeGroup ORDER BY COUNT(s) DESC")
    List<Object[]> getSponsorStatisticsByAgeGroup();

    @Query("SELECT s FROM Sponsor s JOIN s.sponsorships sp WHERE sp.status = 'ACTIVE' GROUP BY s ORDER BY COUNT(sp) DESC")
    Page<Sponsor> findTopSponsorsByActiveChildrenCount(Pageable pageable);

    @Query("SELECT s FROM Sponsor s WHERE s.totalContributed > 0 ORDER BY s.totalContributed DESC")
    Page<Sponsor> findTopSponsorsByContribution(Pageable pageable);

    @Query("SELECT s FROM Sponsor s LEFT JOIN s.sponsorships sp WHERE s.status = 'ACTIVE' GROUP BY s HAVING COUNT(sp) = 0")
    List<Sponsor> findSponsorsWithoutActiveSponsorship();

    @Query("SELECT s FROM Sponsor s WHERE s.isAnonymous = false AND s.status = 'ACTIVE'")
    List<Sponsor> findPublicSponsors();

    @Query("SELECT DISTINCT s.incomeRange FROM Sponsor s WHERE s.incomeRange IS NOT NULL ORDER BY s.incomeRange")
    List<String> findAllIncomeRanges();

    @Query("SELECT DISTINCT s.preferredLocation FROM Sponsor s WHERE s.preferredLocation IS NOT NULL ORDER BY s.preferredLocation")
    List<String> findAllPreferredLocations();

    @Query("SELECT DISTINCT s.preferredAgeGroup FROM Sponsor s WHERE s.preferredAgeGroup IS NOT NULL ORDER BY s.preferredAgeGroup")
    List<String> findAllPreferredAgeGroups();
}