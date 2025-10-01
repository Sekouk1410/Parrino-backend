package com.parrainage.schoolsponsorship.repository;

import com.parrainage.schoolsponsorship.model.entity.ExpenseDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository pour l'entité ExpenseDocument
 */
@Repository
public interface ExpenseDocumentRepository extends JpaRepository<ExpenseDocument, Long> {

    List<ExpenseDocument> findByExpenseId(Long expenseId);

    List<ExpenseDocument> findByDocumentType(String documentType);

    List<ExpenseDocument> findByFileType(String fileType);

    @Query("SELECT d FROM ExpenseDocument d WHERE d.expense.id = :expenseId AND d.documentType = :documentType")
    List<ExpenseDocument> findByExpenseIdAndDocumentType(@Param("expenseId") Long expenseId, @Param("documentType") String documentType);

    @Query("SELECT d FROM ExpenseDocument d WHERE d.fileName LIKE %:fileName%")
    List<ExpenseDocument> findByFileNameContaining(@Param("fileName") String fileName);

    @Query("SELECT COUNT(d) FROM ExpenseDocument d WHERE d.expense.id = :expenseId")
    long countDocumentsByExpense(@Param("expenseId") Long expenseId);

    @Query("SELECT d.documentType, COUNT(d) FROM ExpenseDocument d GROUP BY d.documentType ORDER BY COUNT(d) DESC")
    List<Object[]> getDocumentStatisticsByType();

    @Query("SELECT d.fileType, COUNT(d) FROM ExpenseDocument d GROUP BY d.fileType ORDER BY COUNT(d) DESC")
    List<Object[]> getDocumentStatisticsByFileType();

    @Query("SELECT SUM(d.fileSize) FROM ExpenseDocument d WHERE d.fileSize IS NOT NULL")
    Long getTotalFilesSize();

    @Query("SELECT AVG(d.fileSize) FROM ExpenseDocument d WHERE d.fileSize IS NOT NULL")
    Double getAverageFileSize();

    @Query("SELECT DISTINCT d.documentType FROM ExpenseDocument d WHERE d.documentType IS NOT NULL ORDER BY d.documentType")
    List<String> findAllDocumentTypes();

    @Query("SELECT DISTINCT d.fileType FROM ExpenseDocument d WHERE d.fileType IS NOT NULL ORDER BY d.fileType")
    List<String> findAllFileTypes();
}