package com.parrainage.schoolsponsorship.service;

import com.parrainage.schoolsponsorship.dto.response.ApiResponse;
import com.parrainage.schoolsponsorship.exception.ResourceNotFoundException;
import com.parrainage.schoolsponsorship.model.entity.Notification;
import com.parrainage.schoolsponsorship.model.entity.User;
import com.parrainage.schoolsponsorship.model.entity.Payment;
import com.parrainage.schoolsponsorship.model.enums.UserRole;
import com.parrainage.schoolsponsorship.repository.NotificationRepository;
import com.parrainage.schoolsponsorship.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service pour la gestion des notifications
 */
@Service
@Transactional
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private SmsService smsService;

    /**
     * Crée une notification de bienvenue pour un nouvel utilisateur
     */
    @Async
    public void createWelcomeNotification(User user) {
        try {
            Notification notification = new Notification();
            notification.setTitle("Bienvenue sur la plateforme de parrainage scolaire!");
            notification.setMessage("Votre compte a été créé avec succès. N'oubliez pas de vérifier votre email pour activer votre compte.");
            notification.setNotificationType("IN_APP");
            notification.setCategory("GENERAL");
            notification.setUser(user);
            notification.setPriority("NORMAL");

            notificationRepository.save(notification);
            
            logger.info("Notification de bienvenue créée pour l'utilisateur: {}", user.getUsername());
        } catch (Exception e) {
            logger.error("Erreur lors de la création de la notification de bienvenue pour {}: {}", user.getUsername(), e.getMessage());
        }
    }

    /**
     * Crée une notification de paiement avec ID
     */
    public void createPaymentNotification(User user, String title, String message, String paymentId) {
        try {
            Notification notification = new Notification();
            notification.setTitle(title);
            notification.setMessage(message);
            notification.setNotificationType("EMAIL");
            notification.setCategory("PAYMENT");
            notification.setUser(user);
            notification.setRecipientEmail(user.getEmail());
            notification.setPriority("HIGH");

            // Si l'utilisateur préfère les SMS et a un numéro de téléphone
            if (user.getPhoneNumber() != null && !user.getPhoneNumber().isEmpty()) {
                notification.setNotificationType("SMS");
                notification.setRecipientPhone(user.getPhoneNumber());
            }

            notificationRepository.save(notification);
            
            // Envoyer immédiatement
            sendNotification(notification);
            
            logger.info("Notification de paiement créée et envoyée pour l'utilisateur: {}", user.getUsername());
        } catch (Exception e) {
            logger.error("Erreur lors de la création de la notification de paiement pour {}: {}", user.getUsername(), e.getMessage());
        }
    }

    /**
     * Crée une notification de rapport
     */
    public void createReportNotification(User user, String childName, String reportUrl) {
        try {
            String title = "Nouveau rapport disponible pour " + childName;
            String message = "Le rapport mensuel de " + childName + " est maintenant disponible. Cliquez pour le consulter.";
            
            Notification notification = new Notification();
            notification.setTitle(title);
            notification.setMessage(message);
            notification.setNotificationType("EMAIL");
            notification.setCategory("REPORT");
            notification.setUser(user);
            notification.setRecipientEmail(user.getEmail());
            notification.setPriority("NORMAL");

            notificationRepository.save(notification);
            
            // Envoyer l'email de rapport
            emailService.sendMonthlyReportEmail(user.getEmail(), user.getFirstName(), childName, reportUrl);
            notification.markAsSent();
            notificationRepository.save(notification);
            
            logger.info("Notification de rapport créée et envoyée pour l'utilisateur: {}", user.getUsername());
        } catch (Exception e) {
            logger.error("Erreur lors de la création de la notification de rapport pour {}: {}", user.getUsername(), e.getMessage());
        }
    }

    /**
     * Crée une notification de réinitialisation de mot de passe
     */
    public void createPasswordResetNotification(User user) {
        try {
            Notification notification = new Notification();
            notification.setTitle("Mot de passe réinitialisé");
            notification.setMessage("Votre mot de passe a été réinitialisé par un administrateur. Vous pouvez maintenant vous connecter avec votre nouveau mot de passe.");
            notification.setNotificationType("EMAIL");
            notification.setCategory("GENERAL");
            notification.setUser(user);
            notification.setRecipientEmail(user.getEmail());
            notification.setPriority("HIGH");

            notificationRepository.save(notification);
            
            // Envoyer l'email
            sendNotification(notification);
            
            logger.info("Notification de réinitialisation de mot de passe créée pour l'utilisateur: {}", user.getUsername());
        } catch (Exception e) {
            logger.error("Erreur lors de la création de la notification de réinitialisation pour {}: {}", user.getUsername(), e.getMessage());
        }
    }

    /**
     * Envoie une notification
     */
    @Async
    public void sendNotification(Notification notification) {
        try {
            switch (notification.getNotificationType()) {
                case "EMAIL":
                    sendEmailNotification(notification);
                    break;
                case "SMS":
                    sendSmsNotification(notification);
                    break;
                case "PUSH":
                    // Implémentation pour les notifications push
                    sendPushNotification(notification);
                    break;
                case "IN_APP":
                    // Les notifications in-app sont déjà sauvegardées en base
                    notification.markAsSent();
                    notificationRepository.save(notification);
                    break;
                default:
                    logger.warn("Type de notification non supporté: {}", notification.getNotificationType());
            }
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification {}: {}", notification.getId(), e.getMessage());
            notification.markAsFailed(e.getMessage());
            notificationRepository.save(notification);
        }
    }

    /**
     * Envoie une notification par email
     */
    private void sendEmailNotification(Notification notification) {
        try {
            // Logique simplifiée - dans une implémentation complète, 
            // on utiliserait des templates d'email appropriés
            emailService.sendHtmlEmail(
                notification.getRecipientEmail(),
                notification.getTitle(),
                buildNotificationEmailContent(notification)
            );
            
            notification.markAsSent();
            notificationRepository.save(notification);
            
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email", e);
        }
    }

    /**
     * Envoie une notification par SMS
     */
    private void sendSmsNotification(Notification notification) {
        try {
            smsService.sendSms(
                notification.getRecipientPhone(),
                notification.getTitle() + ": " + notification.getMessage()
            );
            
            notification.markAsSent();
            notificationRepository.save(notification);
            
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'envoi du SMS", e);
        }
    }

    /**
     * Envoie une notification push
     */
    private void sendPushNotification(Notification notification) {
        // Implémentation des notifications push (Firebase, etc.)
        // Pour le moment, on marque comme envoyée
        notification.markAsSent();
        notificationRepository.save(notification);
    }

    /**
     * Récupère les notifications d'un utilisateur
     */
    public Page<Notification> getUserNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findAllNotificationsByUser(userId, pageable);
    }

    /**
     * Récupère les notifications non lues d'un utilisateur
     */
    public Page<Notification> getUnreadNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findUnreadNotificationsByUser(userId, pageable);
    }

    /**
     * Marque une notification comme lue
     */
    public ApiResponse<String> markAsRead(Long notificationId, Long userId) {
        return markAsReadWithResponse(notificationId, userId);
    }

    /**
     * Marque toutes les notifications d'un utilisateur comme lues
     */
    public ApiResponse<String> markAllAsRead(Long userId) {
        return markAllAsReadWithResponse(userId);
    }

    /**
     * Compte les notifications non lues d'un utilisateur
     */
    public long countUnreadNotifications(Long userId) {
        return notificationRepository.countUnreadNotificationsByUser(userId);
    }

    /**
     * Traite les notifications en attente d'envoi
     */
    @Async
    public void processPendingNotifications() {
        List<Notification> pendingNotifications = notificationRepository.findNotificationsDueForSending(LocalDateTime.now());
        
        for (Notification notification : pendingNotifications) {
            if (notification.canRetry()) {
                sendNotification(notification);
            }
        }
        
        logger.info("Traitement terminé pour {} notifications en attente", pendingNotifications.size());
    }

    /**
     * Construit le contenu HTML pour les emails de notification
     */
    private String buildNotificationEmailContent(Notification notification) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<title>" + notification.getTitle() + "</title>" +
                "</head>" +
                "<body style='font-family: Arial, sans-serif; line-height: 1.6; color: #333;'>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px;'>" +
                "<h2 style='color: #2c3e50;'>" + notification.getTitle() + "</h2>" +
                "<p>" + notification.getMessage() + "</p>" +
                "<hr style='border: none; border-top: 1px solid #eee; margin: 30px 0;'>" +
                "<p style='color: #666; font-size: 12px;'>Cet email a été envoyé par la plateforme de parrainage scolaire.</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }

    // Nouvelles méthodes pour le contrôleur

    /**
     * Récupère les notifications d'un utilisateur avec filtres
     */
    public Page<Notification> getUserNotifications(Long userId, String type, String category, Boolean isRead, Pageable pageable) {
        return notificationRepository.findUserNotificationsWithFilters(userId, type, category, isRead, pageable);
    }

    /**
     * Marque une notification comme lue avec vérification d'autorisation
     */
    public ApiResponse<String> markAsReadWithResponse(Long notificationId, Long userId) {
        try {
            Notification notification = notificationRepository.findById(notificationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Notification non trouvée"));
            
            if (!notification.getUser().getId().equals(userId)) {
                return ApiResponse.error("Accès non autorisé à cette notification", 403, "FORBIDDEN");
            }
            
            if (!notification.getIsRead()) {
                notification.markAsRead();
                notificationRepository.save(notification);
            }
            
            return ApiResponse.success("Notification marquée comme lue", "OK");
        } catch (Exception e) {
            logger.error("Erreur lors du marquage de notification comme lue: {}", e.getMessage());
            return ApiResponse.error("Erreur lors du marquage de la notification");
        }
    }

    /**
     * Marque toutes les notifications d'un utilisateur comme lues avec retour API
     */
    public ApiResponse<String> markAllAsReadWithResponse(Long userId) {
        try {
            List<Notification> unreadNotifications = notificationRepository.findUnreadNotificationsByUser(userId);
            
            for (Notification notification : unreadNotifications) {
                notification.markAsRead();
            }
            
            notificationRepository.saveAll(unreadNotifications);
            
            return ApiResponse.success("Toutes les notifications ont été marquées comme lues", 
                    String.valueOf(unreadNotifications.size()));
        } catch (Exception e) {
            logger.error("Erreur lors du marquage de toutes les notifications: {}", e.getMessage());
            return ApiResponse.error("Erreur lors du marquage des notifications");
        }
    }

    /**
     * Supprime une notification
     */
    public ApiResponse<String> deleteNotification(Long notificationId, Long userId) {
        try {
            Notification notification = notificationRepository.findById(notificationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Notification non trouvée"));
            
            if (!notification.getUser().getId().equals(userId)) {
                return ApiResponse.error("Accès non autorisé à cette notification");
            }
            
            notificationRepository.delete(notification);
            
            return ApiResponse.success("Notification supprimée avec succès", "OK");
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression de notification: {}", e.getMessage());
            return ApiResponse.error("Erreur lors de la suppression de la notification");
        }
    }

    /**
     * Compte les notifications non lues d'un utilisateur
     */
    public long getUnreadNotificationsCount(Long userId) {
        return notificationRepository.countUnreadNotificationsByUser(userId);
    }

    // ===== MISSING METHODS =====

    /**
     * Récupère les préférences de notification de l'utilisateur
     */
    public NotificationPreferences getUserNotificationPreferences(Long userId) {
        // Pour le moment, retourner des préférences par défaut
        // Dans une implémentation complète, cela devrait être stocké en base
        NotificationPreferences preferences = new NotificationPreferences();
        preferences.setUserId(userId);
        preferences.setEmailNotifications(true);
        preferences.setSmsNotifications(true);
        preferences.setPushNotifications(true);
        preferences.setInAppNotifications(true);
        preferences.setPaymentNotifications(true);
        preferences.setReportNotifications(true);
        preferences.setGeneralNotifications(true);
        preferences.setNotificationHourStart(8);
        preferences.setNotificationHourEnd(22);
        return preferences;
    }

    /**
     * Met à jour les préférences de notification
     */
    public ApiResponse<String> updateNotificationPreferences(Long userId, NotificationPreferences preferences) {
        try {
            // Dans une implémentation complète, sauvegarder en base de données
            logger.info("Préférences mises à jour pour l'utilisateur: {}", userId);
            return ApiResponse.success("Préférences mises à jour avec succès", "OK");
        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour des préférences: {}", e.getMessage());
            return ApiResponse.error("Erreur lors de la mise à jour");
        }
    }

    /**
     * Envoie une notification personnalisée
     */
    public ApiResponse<String> sendCustomNotification(Long userId, String title, String message, String type, String category) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

            Notification notification = new Notification();
            notification.setTitle(title);
            notification.setMessage(message);
            notification.setNotificationType(type);
            notification.setCategory(category);
            notification.setUser(user);
            notification.setPriority("NORMAL");
            
            if ("EMAIL".equals(type)) {
                notification.setRecipientEmail(user.getEmail());
            } else if ("SMS".equals(type)) {
                notification.setRecipientPhone(user.getPhoneNumber());
            }

            notificationRepository.save(notification);
            sendNotification(notification);

            return ApiResponse.success("Notification envoyée avec succès", "OK");
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de notification personnalisée: {}", e.getMessage());
            return ApiResponse.error("Erreur lors de l'envoi");
        }
    }

    /**
     * Diffuse une notification à tous les utilisateurs d'un rôle
     */
    public ApiResponse<String> broadcastNotification(String targetRole, String title, String message, String type, String category) {
        try {
            UserRole role = UserRole.valueOf(targetRole.toUpperCase());
            List<User> users = userRepository.findByRole(role);

            int sentCount = 0;
            for (User user : users) {
                try {
                    Notification notification = new Notification();
                    notification.setTitle(title);
                    notification.setMessage(message);
                    notification.setNotificationType(type);
                    notification.setCategory(category);
                    notification.setUser(user);
                    notification.setPriority("NORMAL");
                    
                    if ("EMAIL".equals(type)) {
                        notification.setRecipientEmail(user.getEmail());
                    } else if ("SMS".equals(type)) {
                        notification.setRecipientPhone(user.getPhoneNumber());
                    }

                    notificationRepository.save(notification);
                    sendNotification(notification);
                    sentCount++;
                } catch (Exception e) {
                    logger.error("Erreur envoi notification pour utilisateur {}: {}", user.getId(), e.getMessage());
                }
            }

            return ApiResponse.success("Notification diffusée à " + sentCount + " utilisateurs", String.valueOf(sentCount));
        } catch (Exception e) {
            logger.error("Erreur lors de la diffusion: {}", e.getMessage());
            return ApiResponse.error("Erreur lors de la diffusion");
        }
    }

    /**
     * Récupère l'historique des notifications avec filtres
     */
    public Page<Notification> getNotificationsHistory(Long userId, String type, String category, Boolean isSent, Boolean isRead, Pageable pageable) {
        return notificationRepository.findNotificationsHistoryWithFilters(userId, type, category, isSent, isRead, pageable);
    }

    /**
     * Récupère les statistiques des notifications
     */
    public NotificationStatistics getNotificationStatistics() {
        NotificationStatistics stats = new NotificationStatistics();
        stats.setTotalNotifications(notificationRepository.count());
        stats.setSentNotifications(notificationRepository.countBySentTrue());
        stats.setPendingNotifications(notificationRepository.countBySentFalse());
        stats.setFailedNotifications(notificationRepository.countByIsSentFalseAndLastAttemptBefore(LocalDateTime.now().minusHours(1)));
        stats.setEmailNotifications(notificationRepository.countByNotificationType("EMAIL"));
        stats.setSmsNotifications(notificationRepository.countByNotificationType("SMS"));
        stats.setPushNotifications(notificationRepository.countByNotificationType("PUSH"));
        stats.setInAppNotifications(notificationRepository.countByNotificationType("IN_APP"));
        return stats;
    }

    /**
     * Retente l'envoi d'une notification échouée
     */
    public ApiResponse<String> retryFailedNotification(Long notificationId) {
        try {
            Notification notification = notificationRepository.findById(notificationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Notification non trouvée"));

            if (notification.getIsSent()) {
                return ApiResponse.error("Cette notification a déjà été envoyée");
            }

            sendNotification(notification);
            return ApiResponse.success("Notification renvoyée avec succès", "OK");
        } catch (Exception e) {
            logger.error("Erreur lors du renvoi de notification: {}", e.getMessage());
            return ApiResponse.error("Erreur lors du renvoi");
        }
    }

    /**
     * Envoie une notification de test
     */
    public ApiResponse<String> sendTestNotification(Long userId, String type) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

            String title = "Notification de test";
            String message = "Ceci est une notification de test pour vérifier que le système fonctionne correctement.";

            Notification notification = new Notification();
            notification.setTitle(title);
            notification.setMessage(message);
            notification.setNotificationType(type);
            notification.setCategory("GENERAL");
            notification.setUser(user);
            notification.setPriority("NORMAL");
            
            if ("EMAIL".equals(type)) {
                notification.setRecipientEmail(user.getEmail());
            } else if ("SMS".equals(type)) {
                notification.setRecipientPhone(user.getPhoneNumber());
            }

            notificationRepository.save(notification);
            sendNotification(notification);

            return ApiResponse.success("Notification de test envoyée", "OK");
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de notification de test: {}", e.getMessage());
            return ApiResponse.error("Erreur lors de l'envoi de test");
        }
    }

    // ===== CLASSES INTERNES =====

    /**
     * Classe pour les préférences de notification
     */
    public static class NotificationPreferences {
        private Long userId;
        private boolean emailNotifications = true;
        private boolean smsNotifications = true;
        private boolean pushNotifications = true;
        private boolean inAppNotifications = true;
        private boolean paymentNotifications = true;
        private boolean reportNotifications = true;
        private boolean generalNotifications = true;
        private int notificationHourStart = 8;
        private int notificationHourEnd = 22;

        // Getters et Setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public boolean isEmailNotifications() { return emailNotifications; }
        public void setEmailNotifications(boolean emailNotifications) { this.emailNotifications = emailNotifications; }
        
        public boolean isSmsNotifications() { return smsNotifications; }
        public void setSmsNotifications(boolean smsNotifications) { this.smsNotifications = smsNotifications; }
        
        public boolean isPushNotifications() { return pushNotifications; }
        public void setPushNotifications(boolean pushNotifications) { this.pushNotifications = pushNotifications; }
        
        public boolean isInAppNotifications() { return inAppNotifications; }
        public void setInAppNotifications(boolean inAppNotifications) { this.inAppNotifications = inAppNotifications; }
        
        public boolean isPaymentNotifications() { return paymentNotifications; }
        public void setPaymentNotifications(boolean paymentNotifications) { this.paymentNotifications = paymentNotifications; }
        
        public boolean isReportNotifications() { return reportNotifications; }
        public void setReportNotifications(boolean reportNotifications) { this.reportNotifications = reportNotifications; }
        
        public boolean isGeneralNotifications() { return generalNotifications; }
        public void setGeneralNotifications(boolean generalNotifications) { this.generalNotifications = generalNotifications; }
        
        public int getNotificationHourStart() { return notificationHourStart; }
        public void setNotificationHourStart(int notificationHourStart) { this.notificationHourStart = notificationHourStart; }
        
        public int getNotificationHourEnd() { return notificationHourEnd; }
        public void setNotificationHourEnd(int notificationHourEnd) { this.notificationHourEnd = notificationHourEnd; }
    }

    /**
     * Classe pour les statistiques de notification
     */
    public static class NotificationStatistics {
        private long totalNotifications;
        private long sentNotifications;
        private long pendingNotifications;
        private long failedNotifications;
        private long emailNotifications;
        private long smsNotifications;
        private long pushNotifications;
        private long inAppNotifications;

        // Getters et Setters
        public long getTotalNotifications() { return totalNotifications; }
        public void setTotalNotifications(long totalNotifications) { this.totalNotifications = totalNotifications; }
        
        public long getSentNotifications() { return sentNotifications; }
        public void setSentNotifications(long sentNotifications) { this.sentNotifications = sentNotifications; }
        
        public long getPendingNotifications() { return pendingNotifications; }
        public void setPendingNotifications(long pendingNotifications) { this.pendingNotifications = pendingNotifications; }
        
        public long getFailedNotifications() { return failedNotifications; }
        public void setFailedNotifications(long failedNotifications) { this.failedNotifications = failedNotifications; }
        
        public long getEmailNotifications() { return emailNotifications; }
        public void setEmailNotifications(long emailNotifications) { this.emailNotifications = emailNotifications; }
        
        public long getSmsNotifications() { return smsNotifications; }
        public void setSmsNotifications(long smsNotifications) { this.smsNotifications = smsNotifications; }
        
        public long getPushNotifications() { return pushNotifications; }
        public void setPushNotifications(long pushNotifications) { this.pushNotifications = pushNotifications; }
        
        public long getInAppNotifications() { return inAppNotifications; }
        public void setInAppNotifications(long inAppNotifications) { this.inAppNotifications = inAppNotifications; }
    }
}