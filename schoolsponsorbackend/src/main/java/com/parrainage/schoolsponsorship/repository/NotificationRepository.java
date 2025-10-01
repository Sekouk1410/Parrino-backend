package com.parrainage.schoolsponsorship.repository;

import com.parrainage.schoolsponsorship.model.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository pour l'entité Notification
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserId(Long userId);

    Page<Notification> findByUserId(Long userId, Pageable pageable);

    List<Notification> findByNotificationType(String notificationType);

    Page<Notification> findByNotificationType(String notificationType, Pageable pageable);

    List<Notification> findByCategory(String category);

    Page<Notification> findByCategory(String category, Pageable pageable);

    @Query("SELECT n FROM Notification n WHERE n.isSent = false")
    List<Notification> findUnsentNotifications();

    @Query("SELECT n FROM Notification n WHERE n.isSent = false ORDER BY n.priority DESC, n.scheduledFor ASC")
    List<Notification> findUnsentNotificationsOrderedByPriority();

    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.isRead = false ORDER BY n.createdAt DESC")
    List<Notification> findUnreadNotificationsByUser(@Param("userId") Long userId);

    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.isRead = false ORDER BY n.createdAt DESC")
    Page<Notification> findUnreadNotificationsByUser(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND n.isRead = true ORDER BY n.readAt DESC")
    Page<Notification> findReadNotificationsByUser(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT n FROM Notification n WHERE n.scheduledFor <= :now AND n.isSent = false")
    List<Notification> findNotificationsDueForSending(@Param("now") LocalDateTime now);

    @Query("SELECT n FROM Notification n WHERE n.isSent = false AND n.retryCount < n.maxRetries")
    List<Notification> findNotificationsEligibleForRetry();

    @Query("SELECT n FROM Notification n WHERE n.priority = :priority AND n.isSent = false")
    List<Notification> findNotificationsByPriority(@Param("priority") String priority);

    @Query("SELECT n FROM Notification n WHERE " +
           "(:userId IS NULL OR n.user.id = :userId) AND " +
           "(:notificationType IS NULL OR n.notificationType = :notificationType) AND " +
           "(:category IS NULL OR n.category = :category) AND " +
           "(:isSent IS NULL OR n.isSent = :isSent) AND " +
           "(:isRead IS NULL OR n.isRead = :isRead) AND " +
           "(:priority IS NULL OR n.priority = :priority) AND " +
           "(:startDate IS NULL OR n.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR n.createdAt <= :endDate)")
    Page<Notification> findNotificationsWithFilters(
        @Param("userId") Long userId,
        @Param("notificationType") String notificationType,
        @Param("category") String category,
        @Param("isSent") Boolean isSent,
        @Param("isRead") Boolean isRead,
        @Param("priority") String priority,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable
    );

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user.id = :userId AND n.isRead = false")
    long countUnreadNotificationsByUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.isSent = false")
    long countUnsentNotifications();

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.isSent = false AND n.retryCount >= n.maxRetries")
    long countFailedNotifications();

    @Query("SELECT n.notificationType, COUNT(n) FROM Notification n WHERE n.isSent = true GROUP BY n.notificationType ORDER BY COUNT(n) DESC")
    List<Object[]> getNotificationStatisticsByType();

    @Query("SELECT n.category, COUNT(n) FROM Notification n WHERE n.isSent = true GROUP BY n.category ORDER BY COUNT(n) DESC")
    List<Object[]> getNotificationStatisticsByCategory();

    @Query("SELECT DATE(n.sentAt), COUNT(n) FROM Notification n WHERE n.isSent = true AND n.sentAt >= :startDate GROUP BY DATE(n.sentAt) ORDER BY DATE(n.sentAt)")
    List<Object[]> getDailyNotificationStatistics(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT n FROM Notification n WHERE n.templateName = :templateName")
    List<Notification> findNotificationsByTemplate(@Param("templateName") String templateName);

    @Query("SELECT n FROM Notification n WHERE n.recipientEmail = :email")
    List<Notification> findNotificationsByEmail(@Param("email") String email);

    @Query("SELECT n FROM Notification n WHERE n.recipientPhone = :phone")
    List<Notification> findNotificationsByPhone(@Param("phone") String phone);

    @Query("SELECT n FROM Notification n WHERE n.errorMessage IS NOT NULL")
    List<Notification> findNotificationsWithErrors();

    @Query("SELECT DISTINCT n.templateName FROM Notification n WHERE n.templateName IS NOT NULL ORDER BY n.templateName")
    List<String> findAllTemplateNames();

    @Query("SELECT DISTINCT n.category FROM Notification n WHERE n.category IS NOT NULL ORDER BY n.category")
    List<String> findAllCategories();

    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId ORDER BY n.createdAt DESC")
    Page<Notification> findAllNotificationsByUser(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT AVG(TIMESTAMPDIFF(SECOND, n.createdAt, n.sentAt)) FROM Notification n WHERE n.isSent = true AND n.sentAt IS NOT NULL")
    Double getAverageDeliveryTimeInSeconds();

    // Méthodes supplémentaires pour le contrôleur

    @Query("SELECT n FROM Notification n WHERE n.user.id = :userId AND " +
           "(:type IS NULL OR n.notificationType = :type) AND " +
           "(:category IS NULL OR n.category = :category) AND " +
           "(:isRead IS NULL OR n.isRead = :isRead) " +
           "ORDER BY n.createdAt DESC")
    Page<Notification> findUserNotificationsWithFilters(
        @Param("userId") Long userId,
        @Param("type") String type,
        @Param("category") String category,
        @Param("isRead") Boolean isRead,
        Pageable pageable
    );

    @Query("SELECT n FROM Notification n WHERE " +
           "(:userId IS NULL OR n.user.id = :userId) AND " +
           "(:type IS NULL OR n.notificationType = :type) AND " +
           "(:category IS NULL OR n.category = :category) AND " +
           "(:isSent IS NULL OR n.isSent = :isSent) AND " +
           "(:isRead IS NULL OR n.isRead = :isRead) " +
           "ORDER BY n.createdAt DESC")
    Page<Notification> findNotificationsHistory(
        @Param("userId") Long userId,
        @Param("type") String type,
        @Param("category") String category,
        @Param("isSent") Boolean isSent,
        @Param("isRead") Boolean isRead,
        Pageable pageable
    );

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.isSent = :sent")
    long countBySent(@Param("sent") Boolean sent);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.isRead = :read")
    long countByRead(@Param("read") Boolean read);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.isSent = false AND n.retryCount >= n.maxRetries")
    long countByFailed();

    // Méthodes supplémentaires manquantes
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.isSent = true")
    long countBySentTrue();
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.isSent = false")
    long countBySentFalse();
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.isSent = false AND n.retryCount >= n.maxRetries AND n.updatedAt < :cutoffTime")
    long countByIsSentFalseAndLastAttemptBefore(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.notificationType = :type")
    long countByNotificationType(@Param("type") String type);
    
    @Query("SELECT n FROM Notification n WHERE " +
           "(:userId IS NULL OR n.user.id = :userId) AND " +
           "(:type IS NULL OR n.notificationType = :type) AND " +
           "(:category IS NULL OR n.category = :category) AND " +
           "(:isSent IS NULL OR n.isSent = :isSent) AND " +
           "(:isRead IS NULL OR n.isRead = :isRead) " +
           "ORDER BY n.createdAt DESC")
    Page<Notification> findNotificationsHistoryWithFilters(
        @Param("userId") Long userId,
        @Param("type") String type,
        @Param("category") String category,
        @Param("isSent") Boolean isSent,
        @Param("isRead") Boolean isRead,
        Pageable pageable
    );
}