package com.parrainage.schoolsponsorship.repository;

import com.parrainage.schoolsponsorship.model.entity.Child;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository pour l'entité Child
 */
@Repository
public interface ChildRepository extends JpaRepository<Child, Long> {

    List<Child> findBySchoolId(Long schoolId);

    Page<Child> findBySchoolId(Long schoolId, Pageable pageable);

    List<Child> findByParentId(Long parentId);

    Page<Child> findByParentId(Long parentId, Pageable pageable);

    @Query("SELECT c FROM Child c WHERE c.isActive = true")
    List<Child> findActiveChildren();

    @Query("SELECT c FROM Child c WHERE c.isActive = true")
    Page<Child> findActiveChildren(Pageable pageable);

    @Query("SELECT c FROM Child c WHERE c.isSponsored = false AND c.isActive = true")
    List<Child> findUnsponsoredChildren();

    @Query("SELECT c FROM Child c WHERE c.isSponsored = false AND c.isActive = true")
    Page<Child> findUnsponsoredChildren(Pageable pageable);

    @Query("SELECT c FROM Child c WHERE c.isSponsored = true AND c.isActive = true")
    List<Child> findSponsoredChildren();

    @Query("SELECT c FROM Child c WHERE c.isSponsored = true AND c.isActive = true")
    Page<Child> findSponsoredChildren(Pageable pageable);

    @Query("SELECT c FROM Child c WHERE c.needsUrgentSupport = true AND c.isActive = true")
    List<Child> findChildrenNeedingUrgentSupport();

    @Query("SELECT c FROM Child c WHERE c.gender = :gender AND c.isActive = true")
    List<Child> findChildrenByGender(@Param("gender") String gender);

    @Query("SELECT c FROM Child c WHERE c.gradeLevel = :gradeLevel AND c.isActive = true")
    List<Child> findChildrenByGradeLevel(@Param("gradeLevel") String gradeLevel);

    @Query("SELECT c FROM Child c WHERE c.school.city = :city AND c.isActive = true")
    List<Child> findChildrenByCity(@Param("city") String city);

    @Query("SELECT c FROM Child c WHERE c.school.region = :region AND c.isActive = true")
    List<Child> findChildrenByRegion(@Param("region") String region);

    @Query("SELECT c FROM Child c WHERE YEAR(CURRENT_DATE) - YEAR(c.dateOfBirth) BETWEEN :minAge AND :maxAge AND c.isActive = true")
    List<Child> findChildrenByAgeRange(@Param("minAge") int minAge, @Param("maxAge") int maxAge);

    @Query("SELECT c FROM Child c WHERE " +
           "(:schoolId IS NULL OR c.school.id = :schoolId) AND " +
           "(:gender IS NULL OR c.gender = :gender) AND " +
           "(:gradeLevel IS NULL OR c.gradeLevel = :gradeLevel) AND " +
           "(:isSponsored IS NULL OR c.isSponsored = :isSponsored) AND " +
           "(:needsUrgentSupport IS NULL OR c.needsUrgentSupport = :needsUrgentSupport) AND " +
           "(:minAge IS NULL OR YEAR(CURRENT_DATE) - YEAR(c.dateOfBirth) >= :minAge) AND " +
           "(:maxAge IS NULL OR YEAR(CURRENT_DATE) - YEAR(c.dateOfBirth) <= :maxAge) AND " +
           "c.isActive = true AND " +
           "(LOWER(c.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Child> findChildrenWithFilters(
        @Param("schoolId") Long schoolId,
        @Param("gender") String gender,
        @Param("gradeLevel") String gradeLevel,
        @Param("isSponsored") Boolean isSponsored,
        @Param("needsUrgentSupport") Boolean needsUrgentSupport,
        @Param("minAge") Integer minAge,
        @Param("maxAge") Integer maxAge,
        @Param("search") String search,
        Pageable pageable
    );

    @Query("SELECT COUNT(c) FROM Child c WHERE c.isActive = true")
    long countActiveChildren();

    @Query("SELECT COUNT(c) FROM Child c WHERE c.isSponsored = true AND c.isActive = true")
    long countSponsoredChildren();

    @Query("SELECT COUNT(c) FROM Child c WHERE c.isSponsored = false AND c.isActive = true")
    long countUnsponsoredChildren();

    @Query("SELECT COUNT(c) FROM Child c WHERE c.needsUrgentSupport = true AND c.isActive = true")
    long countChildrenNeedingUrgentSupport();

    @Query("SELECT c.gender, COUNT(c) FROM Child c WHERE c.isActive = true GROUP BY c.gender")
    List<Object[]> getChildrenStatisticsByGender();

    @Query("SELECT c.gradeLevel, COUNT(c) FROM Child c WHERE c.isActive = true AND c.gradeLevel IS NOT NULL GROUP BY c.gradeLevel ORDER BY c.gradeLevel")
    List<Object[]> getChildrenStatisticsByGradeLevel();

    @Query("SELECT s.city, COUNT(c) FROM Child c JOIN c.school s WHERE c.isActive = true GROUP BY s.city ORDER BY COUNT(c) DESC")
    List<Object[]> getChildrenStatisticsByCity();

    @Query("SELECT " +
           "CASE " +
           "WHEN YEAR(CURRENT_DATE) - YEAR(c.dateOfBirth) <= 5 THEN '0-5 ans' " +
           "WHEN YEAR(CURRENT_DATE) - YEAR(c.dateOfBirth) <= 10 THEN '6-10 ans' " +
           "WHEN YEAR(CURRENT_DATE) - YEAR(c.dateOfBirth) <= 15 THEN '11-15 ans' " +
           "ELSE '16+ ans' END as ageGroup, COUNT(c) " +
           "FROM Child c WHERE c.isActive = true GROUP BY ageGroup ORDER BY ageGroup")
    List<Object[]> getChildrenStatisticsByAgeGroup();

    @Query("SELECT c FROM Child c WHERE c.enrollmentDate >= :startDate AND c.enrollmentDate <= :endDate AND c.isActive = true")
    List<Child> findChildrenEnrolledBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT DISTINCT c.gradeLevel FROM Child c WHERE c.gradeLevel IS NOT NULL ORDER BY c.gradeLevel")
    List<String> findAllGradeLevels();

    @Query("SELECT c FROM Child c JOIN c.sponsorships s WHERE s.status = 'ACTIVE' AND s.sponsor.id = :sponsorId")
    List<Child> findChildrenBySponsorId(@Param("sponsorId") Long sponsorId);

    @Query("SELECT c FROM Child c WHERE c.isSponsored = false AND c.isActive = true AND c.needsUrgentSupport = false ORDER BY c.enrollmentDate ASC")
    List<Child> findAvailableChildrenForSponsorship();

    @Query("SELECT c FROM Child c WHERE c.isSponsored = false AND c.isActive = true AND " +
           "(:preferredGender IS NULL OR c.gender = :preferredGender) AND " +
           "(:preferredAgeGroup IS NULL OR " +
           "(CASE " +
           "WHEN :preferredAgeGroup = '0-5 ans' THEN YEAR(CURRENT_DATE) - YEAR(c.dateOfBirth) <= 5 " +
           "WHEN :preferredAgeGroup = '6-10 ans' THEN YEAR(CURRENT_DATE) - YEAR(c.dateOfBirth) BETWEEN 6 AND 10 " +
           "WHEN :preferredAgeGroup = '11-15 ans' THEN YEAR(CURRENT_DATE) - YEAR(c.dateOfBirth) BETWEEN 11 AND 15 " +
           "WHEN :preferredAgeGroup = '16+ ans' THEN YEAR(CURRENT_DATE) - YEAR(c.dateOfBirth) >= 16 " +
           "ELSE true END)) AND " +
           "(:preferredLocation IS NULL OR LOWER(c.school.city) LIKE LOWER(CONCAT('%', :preferredLocation, '%')))")
    List<Child> findChildrenMatchingSponsorPreferences(
        @Param("preferredGender") String preferredGender,
        @Param("preferredAgeGroup") String preferredAgeGroup,
        @Param("preferredLocation") String preferredLocation
    );
}