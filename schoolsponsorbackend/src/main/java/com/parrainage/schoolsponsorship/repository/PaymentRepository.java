package com.parrainage.schoolsponsorship.repository;

import com.parrainage.schoolsponsorship.model.entity.Payment;
import com.parrainage.schoolsponsorship.model.enums.PaymentMethod;
import com.parrainage.schoolsponsorship.model.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité Payment
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByTransactionId(String transactionId);

    Optional<Payment> findByExternalTransactionId(String externalTransactionId);

    List<Payment> findBySponsorId(Long sponsorId);

    Page<Payment> findBySponsorId(Long sponsorId, Pageable pageable);

    List<Payment> findBySchoolId(Long schoolId);

    Page<Payment> findBySchoolId(Long schoolId, Pageable pageable);

    List<Payment> findBySponsorshipId(Long sponsorshipId);

    Page<Payment> findBySponsorshipId(Long sponsorshipId, Pageable pageable);

    List<Payment> findByStatus(PaymentStatus status);

    Page<Payment> findByStatus(PaymentStatus status, Pageable pageable);

    List<Payment> findByPaymentMethod(PaymentMethod paymentMethod);

    Page<Payment> findByPaymentMethod(PaymentMethod paymentMethod, Pageable pageable);

    @Query("SELECT p FROM Payment p WHERE p.status = 'COMPLETED'")
    List<Payment> findCompletedPayments();

    @Query("SELECT p FROM Payment p WHERE p.status = 'COMPLETED'")
    Page<Payment> findCompletedPayments(Pageable pageable);

    @Query("SELECT p FROM Payment p WHERE p.status = 'PENDING'")
    List<Payment> findPendingPayments();

    @Query("SELECT p FROM Payment p WHERE p.status = 'FAILED'")
    List<Payment> findFailedPayments();

    @Query("SELECT p FROM Payment p WHERE p.dueDate < CURRENT_TIMESTAMP AND p.status != 'COMPLETED'")
    List<Payment> findOverduePayments();

    @Query("SELECT p FROM Payment p WHERE p.isRecurring = true AND p.nextPaymentDate <= :date AND p.status = 'COMPLETED'")
    List<Payment> findRecurringPaymentsDue(@Param("date") LocalDateTime date);

    @Query("SELECT p FROM Payment p WHERE " +
           "(:sponsorId IS NULL OR p.sponsor.id = :sponsorId) AND " +
           "(:schoolId IS NULL OR p.school.id = :schoolId) AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:paymentMethod IS NULL OR p.paymentMethod = :paymentMethod) AND " +
           "(:startDate IS NULL OR p.paymentDate >= :startDate) AND " +
           "(:endDate IS NULL OR p.paymentDate <= :endDate) AND " +
           "(:minAmount IS NULL OR p.amount >= :minAmount) AND " +
           "(:maxAmount IS NULL OR p.amount <= :maxAmount)")
    Page<Payment> findPaymentsWithFilters(
        @Param("sponsorId") Long sponsorId,
        @Param("schoolId") Long schoolId,
        @Param("status") PaymentStatus status,
        @Param("paymentMethod") PaymentMethod paymentMethod,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("minAmount") BigDecimal minAmount,
        @Param("maxAmount") BigDecimal maxAmount,
        Pageable pageable
    );

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.status = 'COMPLETED'")
    long countCompletedPayments();

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.status = :status")
    long countPaymentsByStatus(@Param("status") PaymentStatus status);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'COMPLETED'")
    BigDecimal getTotalCompletedPaymentsAmount();

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'COMPLETED' AND p.paymentDate >= :startDate AND p.paymentDate <= :endDate")
    BigDecimal getTotalPaymentsAmountByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT AVG(p.amount) FROM Payment p WHERE p.status = 'COMPLETED'")
    BigDecimal getAveragePaymentAmount();

    @Query("SELECT p.paymentMethod, COUNT(p) FROM Payment p WHERE p.status = 'COMPLETED' GROUP BY p.paymentMethod ORDER BY COUNT(p) DESC")
    List<Object[]> getPaymentStatisticsByMethod();

    @Query("SELECT p.status, COUNT(p) FROM Payment p GROUP BY p.status")
    List<Object[]> getPaymentStatisticsByStatus();

    @Query("SELECT DATE(p.paymentDate), SUM(p.amount) FROM Payment p WHERE p.status = 'COMPLETED' AND p.paymentDate >= :startDate GROUP BY DATE(p.paymentDate) ORDER BY DATE(p.paymentDate)")
    List<Object[]> getDailyPaymentStatistics(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT YEAR(p.paymentDate), MONTH(p.paymentDate), SUM(p.amount) FROM Payment p WHERE p.status = 'COMPLETED' AND p.paymentDate >= :startDate GROUP BY YEAR(p.paymentDate), MONTH(p.paymentDate) ORDER BY YEAR(p.paymentDate), MONTH(p.paymentDate)")
    List<Object[]> getMonthlyPaymentStatistics(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT p FROM Payment p WHERE p.status = 'COMPLETED' ORDER BY p.amount DESC")
    Page<Payment> findTopPaymentsByAmount(Pageable pageable);

    @Query("SELECT p.sponsor, SUM(p.amount) FROM Payment p WHERE p.status = 'COMPLETED' GROUP BY p.sponsor ORDER BY SUM(p.amount) DESC")
    Page<Object[]> findTopSponsorsByPaymentAmount(Pageable pageable);

    @Query("SELECT p.school, SUM(p.amount) FROM Payment p WHERE p.status = 'COMPLETED' GROUP BY p.school ORDER BY SUM(p.amount) DESC")
    Page<Object[]> findTopSchoolsByPaymentAmount(Pageable pageable);

    @Query("SELECT p FROM Payment p WHERE p.paymentDate >= :startDate AND p.paymentDate <= :endDate AND p.status = 'COMPLETED'")
    List<Payment> findPaymentsByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT p FROM Payment p WHERE p.referenceNumber = :referenceNumber")
    Optional<Payment> findByReferenceNumber(@Param("referenceNumber") String referenceNumber);

    @Query("SELECT p FROM Payment p WHERE p.receiptNumber = :receiptNumber")
    Optional<Payment> findByReceiptNumber(@Param("receiptNumber") String receiptNumber);

    @Query("SELECT p FROM Payment p WHERE p.phoneNumber = :phoneNumber AND p.paymentMethod IN ('ORANGE_MONEY', 'MOOV_MONEY')")
    List<Payment> findMobileMoneyPaymentsByPhone(@Param("phoneNumber") String phoneNumber);

    @Query("SELECT p FROM Payment p WHERE p.fees > 0 AND p.status = 'COMPLETED'")
    List<Payment> findPaymentsWithFees();

    @Query("SELECT SUM(p.fees) FROM Payment p WHERE p.status = 'COMPLETED' AND p.fees > 0")
    BigDecimal getTotalFeesCollected();

    @Query("SELECT p FROM Payment p JOIN p.sponsor s WHERE s.user.id = :userId AND " +
           "p.paymentMethod IN ('ORANGE_MONEY', 'MOOV_MONEY') AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:method IS NULL OR p.paymentMethod = :method) " +
           "ORDER BY p.paymentDate DESC")
    Page<Payment> findMobileMoneyPaymentsByUser(
        @Param("userId") Long userId,
        @Param("status") PaymentStatus status,
        @Param("method") PaymentMethod method,
        Pageable pageable
    );
}