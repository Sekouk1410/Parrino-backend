package com.parrainage.schoolsponsorship.repository;

import com.parrainage.schoolsponsorship.model.entity.School;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité School
 */
@Repository
public interface SchoolRepository extends JpaRepository<School, Long> {

    Optional<School> findByRegistrationNumber(String registrationNumber);

    Optional<School> findByEmail(String email);

    Boolean existsByRegistrationNumber(String registrationNumber);

    Boolean existsByEmail(String email);

    List<School> findByUserId(Long userId);

    @Query("SELECT s FROM School s WHERE s.isActive = true")
    List<School> findActiveSchools();

    @Query("SELECT s FROM School s WHERE s.isActive = true")
    Page<School> findActiveSchools(Pageable pageable);

    @Query("SELECT s FROM School s WHERE s.isVerified = true AND s.isActive = true")
    List<School> findVerifiedSchools();

    @Query("SELECT s FROM School s WHERE s.isVerified = true AND s.isActive = true")
    Page<School> findVerifiedSchools(Pageable pageable);

    @Query("SELECT s FROM School s WHERE s.city = :city AND s.isActive = true")
    List<School> findSchoolsByCity(@Param("city") String city);

    @Query("SELECT s FROM School s WHERE s.region = :region AND s.isActive = true")
    List<School> findSchoolsByRegion(@Param("region") String region);

    @Query("SELECT s FROM School s WHERE s.currentStudentCount < s.studentCapacity AND s.isActive = true")
    List<School> findSchoolsWithCapacity();

    @Query("SELECT s FROM School s WHERE " +
           "(:city IS NULL OR LOWER(s.city) = LOWER(:city)) AND " +
           "(:region IS NULL OR LOWER(s.region) = LOWER(:region)) AND " +
           "(:isVerified IS NULL OR s.isVerified = :isVerified) AND " +
           "(:isActive IS NULL OR s.isActive = :isActive) AND " +
           "(LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.registrationNumber) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<School> findSchoolsWithFilters(
        @Param("city") String city,
        @Param("region") String region,
        @Param("isVerified") Boolean isVerified,
        @Param("isActive") Boolean isActive,
        @Param("search") String search,
        Pageable pageable
    );

    @Modifying
    @Query("UPDATE School s SET s.isVerified = :isVerified WHERE s.id = :schoolId")
    int updateSchoolVerificationStatus(@Param("schoolId") Long schoolId, @Param("isVerified") Boolean isVerified);

    @Modifying
    @Query("UPDATE School s SET s.isActive = :isActive WHERE s.id = :schoolId")
    int updateSchoolStatus(@Param("schoolId") Long schoolId, @Param("isActive") Boolean isActive);

    @Modifying
    @Query("UPDATE School s SET s.currentStudentCount = :count WHERE s.id = :schoolId")
    int updateStudentCount(@Param("schoolId") Long schoolId, @Param("count") Integer count);

    @Query("SELECT COUNT(s) FROM School s WHERE s.isActive = true")
    long countActiveSchools();

    @Query("SELECT COUNT(s) FROM School s WHERE s.isVerified = true AND s.isActive = true")
    long countVerifiedSchools();

    @Query("SELECT s.city, COUNT(s) FROM School s WHERE s.isActive = true GROUP BY s.city ORDER BY COUNT(s) DESC")
    List<Object[]> getSchoolStatisticsByCity();

    @Query("SELECT s.region, COUNT(s) FROM School s WHERE s.isActive = true GROUP BY s.region ORDER BY COUNT(s) DESC")
    List<Object[]> getSchoolStatisticsByRegion();

    @Query("SELECT SUM(s.currentStudentCount), SUM(s.studentCapacity) FROM School s WHERE s.isActive = true")
    Object[] getStudentCapacityStatistics();

    @Query("SELECT s FROM School s WHERE s.currentStudentCount >= (s.studentCapacity * 0.9) AND s.isActive = true")
    List<School> findSchoolsNearCapacity();

    @Query("SELECT s FROM School s LEFT JOIN s.children c WHERE s.isActive = true GROUP BY s ORDER BY COUNT(c) DESC")
    Page<School> findSchoolsOrderByChildrenCount(Pageable pageable);

    @Query("SELECT DISTINCT s.city FROM School s WHERE s.isActive = true ORDER BY s.city")
    List<String> findAllCities();

    @Query("SELECT DISTINCT s.region FROM School s WHERE s.isActive = true ORDER BY s.region")
    List<String> findAllRegions();
}