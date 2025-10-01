package com.parrainage.schoolsponsorship.repository;

import com.parrainage.schoolsponsorship.model.entity.SubjectGrade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository pour l'entité SubjectGrade
 */
@Repository
public interface SubjectGradeRepository extends JpaRepository<SubjectGrade, Long> {

    List<SubjectGrade> findByReportId(Long reportId);

    List<SubjectGrade> findBySubjectName(String subjectName);

    List<SubjectGrade> findBySubjectCode(String subjectCode);

    List<SubjectGrade> findByTeacherName(String teacherName);

    @Query("SELECT g FROM SubjectGrade g WHERE g.report.id = :reportId AND g.subjectName = :subjectName")
    List<SubjectGrade> findByReportIdAndSubjectName(@Param("reportId") Long reportId, @Param("subjectName") String subjectName);

    @Query("SELECT g FROM SubjectGrade g WHERE g.grade >= :minGrade")
    List<SubjectGrade> findGradesAboveThreshold(@Param("minGrade") Double minGrade);

    @Query("SELECT g FROM SubjectGrade g WHERE g.grade < :maxGrade")
    List<SubjectGrade> findGradesBelowThreshold(@Param("maxGrade") Double maxGrade);

    @Query("SELECT AVG(g.grade) FROM SubjectGrade g WHERE g.report.child.id = :childId")
    Double getAverageGradeForChild(@Param("childId") Long childId);

    @Query("SELECT AVG(g.grade) FROM SubjectGrade g WHERE g.subjectName = :subjectName")
    Double getAverageGradeForSubject(@Param("subjectName") String subjectName);

    @Query("SELECT AVG(g.grade) FROM SubjectGrade g WHERE g.report.child.school.id = :schoolId")
    Double getAverageGradeForSchool(@Param("schoolId") Long schoolId);

    @Query("SELECT g.subjectName, AVG(g.grade) FROM SubjectGrade g GROUP BY g.subjectName ORDER BY AVG(g.grade) DESC")
    List<Object[]> getAverageGradesBySubject();

    @Query("SELECT g.subjectName, COUNT(g) FROM SubjectGrade g GROUP BY g.subjectName ORDER BY COUNT(g) DESC")
    List<Object[]> getGradeStatisticsBySubject();

    @Query("SELECT g FROM SubjectGrade g WHERE g.report.child.id = :childId AND g.subjectName = :subjectName ORDER BY g.report.periodEnd DESC")
    List<SubjectGrade> findGradesByChildAndSubject(@Param("childId") Long childId, @Param("subjectName") String subjectName);

    @Query("SELECT MAX(g.grade) FROM SubjectGrade g WHERE g.report.child.id = :childId")
    Double getHighestGradeForChild(@Param("childId") Long childId);

    @Query("SELECT MIN(g.grade) FROM SubjectGrade g WHERE g.report.child.id = :childId")
    Double getLowestGradeForChild(@Param("childId") Long childId);

    @Query("SELECT COUNT(g) FROM SubjectGrade g WHERE g.grade >= 10.0")
    long countPassingGrades();

    @Query("SELECT COUNT(g) FROM SubjectGrade g WHERE g.grade < 10.0")
    long countFailingGrades();

    @Query("SELECT DISTINCT g.subjectName FROM SubjectGrade g ORDER BY g.subjectName")
    List<String> findAllSubjectNames();

    @Query("SELECT DISTINCT g.teacherName FROM SubjectGrade g WHERE g.teacherName IS NOT NULL ORDER BY g.teacherName")
    List<String> findAllTeacherNames();

    @Query("SELECT g FROM SubjectGrade g WHERE g.coefficient > 1.0")
    List<SubjectGrade> findWeightedSubjects();

    @Query("SELECT g.subjectName, AVG(g.coefficient) FROM SubjectGrade g WHERE g.coefficient IS NOT NULL GROUP BY g.subjectName")
    List<Object[]> getAverageCoefficientBySubject();
}