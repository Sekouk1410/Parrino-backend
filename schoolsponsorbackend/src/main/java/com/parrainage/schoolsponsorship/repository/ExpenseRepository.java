package com.parrainage.schoolsponsorship.repository;

import com.parrainage.schoolsponsorship.model.entity.Expense;
import com.parrainage.schoolsponsorship.model.enums.ExpenseType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Repository pour l'entité Expense
 */
@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByChildId(Long childId);

    Page<Expense> findByChildId(Long childId, Pageable pageable);

    List<Expense> findBySchoolId(Long schoolId);

    Page<Expense> findBySchoolId(Long schoolId, Pageable pageable);

    List<Expense> findByPaymentId(Long paymentId);

    List<Expense> findByExpenseType(ExpenseType expenseType);

    Page<Expense> findByExpenseType(ExpenseType expenseType, Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.isApproved = true")
    List<Expense> findApprovedExpenses();

    @Query("SELECT e FROM Expense e WHERE e.isApproved = true")
    Page<Expense> findApprovedExpenses(Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.isApproved = false OR e.isApproved IS NULL")
    List<Expense> findPendingExpenses();

    @Query("SELECT e FROM Expense e WHERE e.isApproved = false OR e.isApproved IS NULL")
    Page<Expense> findPendingExpenses(Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.isReimbursed = false AND e.isApproved = true")
    List<Expense> findUnreimbursedExpenses();

    @Query("SELECT e FROM Expense e WHERE e.expenseDate >= :startDate AND e.expenseDate <= :endDate")
    List<Expense> findExpensesByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT e FROM Expense e WHERE e.academicYear = :academicYear")
    List<Expense> findExpensesByAcademicYear(@Param("academicYear") String academicYear);

    @Query("SELECT e FROM Expense e WHERE e.quarter = :quarter AND e.academicYear = :academicYear")
    List<Expense> findExpensesByQuarter(@Param("quarter") String quarter, @Param("academicYear") String academicYear);

    @Query("SELECT e FROM Expense e WHERE " +
           "(:childId IS NULL OR e.child.id = :childId) AND " +
           "(:schoolId IS NULL OR e.school.id = :schoolId) AND " +
           "(:expenseType IS NULL OR e.expenseType = :expenseType) AND " +
           "(:isApproved IS NULL OR e.isApproved = :isApproved) AND " +
           "(:isReimbursed IS NULL OR e.isReimbursed = :isReimbursed) AND " +
           "(:startDate IS NULL OR e.expenseDate >= :startDate) AND " +
           "(:endDate IS NULL OR e.expenseDate <= :endDate) AND " +
           "(:minAmount IS NULL OR e.amount >= :minAmount) AND " +
           "(:maxAmount IS NULL OR e.amount <= :maxAmount) AND " +
           "(:academicYear IS NULL OR e.academicYear = :academicYear)")
    Page<Expense> findExpensesWithFilters(
        @Param("childId") Long childId,
        @Param("schoolId") Long schoolId,
        @Param("expenseType") ExpenseType expenseType,
        @Param("isApproved") Boolean isApproved,
        @Param("isReimbursed") Boolean isReimbursed,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("minAmount") BigDecimal minAmount,
        @Param("maxAmount") BigDecimal maxAmount,
        @Param("academicYear") String academicYear,
        Pageable pageable
    );

    @Query("SELECT COUNT(e) FROM Expense e WHERE e.isApproved = true")
    long countApprovedExpenses();

    @Query("SELECT COUNT(e) FROM Expense e WHERE e.isApproved = false OR e.isApproved IS NULL")
    long countPendingExpenses();

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.isApproved = true")
    BigDecimal getTotalApprovedExpensesAmount();

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.child.id = :childId AND e.isApproved = true")
    BigDecimal getTotalExpensesForChild(@Param("childId") Long childId);

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.school.id = :schoolId AND e.isApproved = true")
    BigDecimal getTotalExpensesForSchool(@Param("schoolId") Long schoolId);

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.expenseDate >= :startDate AND e.expenseDate <= :endDate AND e.isApproved = true")
    BigDecimal getTotalExpensesByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT e.expenseType, COUNT(e) FROM Expense e WHERE e.isApproved = true GROUP BY e.expenseType ORDER BY COUNT(e) DESC")
    List<Object[]> getExpenseStatisticsByType();

    @Query("SELECT e.expenseType, SUM(e.amount) FROM Expense e WHERE e.isApproved = true GROUP BY e.expenseType ORDER BY SUM(e.amount) DESC")
    List<Object[]> getExpenseAmountStatisticsByType();

    @Query("SELECT DATE(e.expenseDate), SUM(e.amount) FROM Expense e WHERE e.isApproved = true AND e.expenseDate >= :startDate GROUP BY DATE(e.expenseDate) ORDER BY DATE(e.expenseDate)")
    List<Object[]> getDailyExpenseStatistics(@Param("startDate") LocalDate startDate);

    @Query("SELECT YEAR(e.expenseDate), MONTH(e.expenseDate), SUM(e.amount) FROM Expense e WHERE e.isApproved = true AND e.expenseDate >= :startDate GROUP BY YEAR(e.expenseDate), MONTH(e.expenseDate) ORDER BY YEAR(e.expenseDate), MONTH(e.expenseDate)")
    List<Object[]> getMonthlyExpenseStatistics(@Param("startDate") LocalDate startDate);

    @Query("SELECT e.school, SUM(e.amount) FROM Expense e WHERE e.isApproved = true GROUP BY e.school ORDER BY SUM(e.amount) DESC")
    Page<Object[]> findTopSchoolsByExpenseAmount(Pageable pageable);

    @Query("SELECT e FROM Expense e WHERE e.isApproved = true ORDER BY e.amount DESC")
    Page<Expense> findTopExpensesByAmount(Pageable pageable);

    @Query("SELECT AVG(e.amount) FROM Expense e WHERE e.expenseType = :expenseType AND e.isApproved = true")
    BigDecimal getAverageExpenseAmountByType(@Param("expenseType") ExpenseType expenseType);

    @Query("SELECT e FROM Expense e WHERE e.receiptUrl IS NOT NULL AND e.isApproved = true")
    List<Expense> findExpensesWithReceipts();

    @Query("SELECT e FROM Expense e WHERE e.receiptUrl IS NULL AND e.isApproved = true")
    List<Expense> findExpensesWithoutReceipts();

    @Query("SELECT DISTINCT e.academicYear FROM Expense e WHERE e.academicYear IS NOT NULL ORDER BY e.academicYear DESC")
    List<String> findAllAcademicYears();

    @Query("SELECT DISTINCT e.quarter FROM Expense e WHERE e.quarter IS NOT NULL ORDER BY e.quarter")
    List<String> findAllQuarters();

    @Query("SELECT e FROM Expense e WHERE e.child.id = :childId AND e.expenseType = :expenseType AND e.isApproved = true")
    List<Expense> findChildExpensesByType(@Param("childId") Long childId, @Param("expenseType") ExpenseType expenseType);

    @Query("SELECT e FROM Expense e WHERE e.vendorName = :vendorName AND e.isApproved = true")
    List<Expense> findExpensesByVendor(@Param("vendorName") String vendorName);
}