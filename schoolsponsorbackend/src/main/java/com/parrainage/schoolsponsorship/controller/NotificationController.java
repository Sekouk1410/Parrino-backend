package com.parrainage.schoolsponsorship.controller;

import com.parrainage.schoolsponsorship.dto.response.ApiResponse;
import com.parrainage.schoolsponsorship.model.entity.Notification;
import com.parrainage.schoolsponsorship.security.UserPrincipal;
import com.parrainage.schoolsponsorship.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur pour la gestion des notifications
 */
@RestController
@RequestMapping("/notifications")
@Tag(name = "Notifications", description = "Endpoints pour la gestion des notifications")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Operation(
        summary = "Mes notifications",
        description = "Récupère les notifications de l'utilisateur connecté"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Notifications récupérées avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Non authentifié"
        )
    })
    @GetMapping("/my-notifications")
    public ResponseEntity<Page<Notification>> getMyNotifications(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser,
            @Parameter(description = "Filtrer par type de notification")
            @RequestParam(required = false) String type,
            @Parameter(description = "Filtrer par catégorie (PAYMENT, REPORT, EXPENSE, GENERAL)")
            @RequestParam(required = false) String category,
            @Parameter(description = "Filtrer par statut de lecture (true/false)")
            @RequestParam(required = false) Boolean isRead,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<Notification> notifications = notificationService.getUserNotifications(
            currentUser.getId(), type, category, isRead, pageable);
        return ResponseEntity.ok(notifications);
    }

    @Operation(
        summary = "Marquer comme lu",
        description = "Marque une notification comme lue"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Notification marquée comme lue"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Notification non trouvée"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit"
        )
    })
    @PostMapping("/{id}/mark-read")
    public ResponseEntity<ApiResponse<String>> markAsRead(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser,
            @Parameter(description = "ID de la notification", required = true)
            @PathVariable Long id) {
        
        ApiResponse<String> response = notificationService.markAsRead(id, currentUser.getId());
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Marquer toutes comme lues",
        description = "Marque toutes les notifications de l'utilisateur comme lues"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Toutes les notifications marquées comme lues"
        )
    })
    @PostMapping("/mark-all-read")
    public ResponseEntity<ApiResponse<String>> markAllAsRead(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser) {
        
        ApiResponse<String> response = notificationService.markAllAsRead(currentUser.getId());
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Supprimer notification",
        description = "Supprime une notification"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Notification supprimée avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Notification non trouvée"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit"
        )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteNotification(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser,
            @Parameter(description = "ID de la notification", required = true)
            @PathVariable Long id) {
        
        ApiResponse<String> response = notificationService.deleteNotification(id, currentUser.getId());
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Compter notifications non lues",
        description = "Compte le nombre de notifications non lues de l'utilisateur"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Nombre de notifications non lues"
        )
    })
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadNotificationsCount(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser) {
        
        long count = notificationService.getUnreadNotificationsCount(currentUser.getId());
        ApiResponse<Long> response = ApiResponse.success("Nombre de notifications non lues", count);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Préférences de notification",
        description = "Récupère les préférences de notification de l'utilisateur"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Préférences récupérées avec succès"
        )
    })
    @GetMapping("/preferences")
    public ResponseEntity<NotificationService.NotificationPreferences> getNotificationPreferences(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser) {
        
        NotificationService.NotificationPreferences preferences = 
            notificationService.getUserNotificationPreferences(currentUser.getId());
        return ResponseEntity.ok(preferences);
    }

    @Operation(
        summary = "Mettre à jour préférences",
        description = "Met à jour les préférences de notification de l'utilisateur"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Préférences mises à jour avec succès"
        )
    })
    @PutMapping("/preferences")
    public ResponseEntity<ApiResponse<String>> updateNotificationPreferences(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser,
            @Parameter(description = "Nouvelles préférences de notification", required = true)
            @RequestBody NotificationService.NotificationPreferences preferences) {
        
        ApiResponse<String> response = notificationService.updateNotificationPreferences(
            currentUser.getId(), preferences);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Envoyer notification personnalisée (Admin)",
        description = "Envoie une notification personnalisée à un utilisateur spécifique (accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Notification envoyée avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Utilisateur non trouvé"
        )
    })
    @PostMapping("/send-custom")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> sendCustomNotification(
            @Parameter(description = "ID de l'utilisateur destinataire", required = true)
            @RequestParam Long userId,
            @Parameter(description = "Titre de la notification", required = true)
            @RequestParam String title,
            @Parameter(description = "Message de la notification", required = true)
            @RequestParam String message,
            @Parameter(description = "Type de notification (EMAIL, SMS, IN_APP)", required = true)
            @RequestParam String type,
            @Parameter(description = "Catégorie de notification")
            @RequestParam(required = false, defaultValue = "GENERAL") String category) {
        
        ApiResponse<String> response = notificationService.sendCustomNotification(
            userId, title, message, type, category);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Diffusion de notification (Admin)",
        description = "Envoie une notification à tous les utilisateurs d'un rôle spécifique (accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Notification diffusée avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @PostMapping("/broadcast")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> broadcastNotification(
            @Parameter(description = "Rôle des destinataires (SPONSOR, SCHOOL, PARENT)", required = true)
            @RequestParam String targetRole,
            @Parameter(description = "Titre de la notification", required = true)
            @RequestParam String title,
            @Parameter(description = "Message de la notification", required = true)
            @RequestParam String message,
            @Parameter(description = "Type de notification (EMAIL, SMS, IN_APP)", required = true)
            @RequestParam String type,
            @Parameter(description = "Catégorie de notification")
            @RequestParam(required = false, defaultValue = "GENERAL") String category) {
        
        ApiResponse<String> response = notificationService.broadcastNotification(
            targetRole, title, message, type, category);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Historique des notifications (Admin)",
        description = "Récupère l'historique de toutes les notifications avec filtres (accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Historique récupéré avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @GetMapping("/history")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<Notification>> getNotificationsHistory(
            @Parameter(description = "Filtrer par ID utilisateur")
            @RequestParam(required = false) Long userId,
            @Parameter(description = "Filtrer par type de notification")
            @RequestParam(required = false) String type,
            @Parameter(description = "Filtrer par catégorie")
            @RequestParam(required = false) String category,
            @Parameter(description = "Filtrer par statut d'envoi")
            @RequestParam(required = false) Boolean isSent,
            @Parameter(description = "Filtrer par statut de lecture")
            @RequestParam(required = false) Boolean isRead,
            @PageableDefault(size = 50) Pageable pageable) {
        
        Page<Notification> notifications = notificationService.getNotificationsHistory(
            userId, type, category, isSent, isRead, pageable);
        return ResponseEntity.ok(notifications);
    }

    @Operation(
        summary = "Statistiques des notifications (Admin)",
        description = "Récupère les statistiques globales des notifications (accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Statistiques récupérées avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<NotificationService.NotificationStatistics> getNotificationStatistics() {
        NotificationService.NotificationStatistics stats = notificationService.getNotificationStatistics();
        return ResponseEntity.ok(stats);
    }

    @Operation(
        summary = "Renvoyer notification échouée (Admin)",
        description = "Retente l'envoi d'une notification échouée (accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Notification renvoyée avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Notification non trouvée"
        )
    })
    @PostMapping("/{id}/retry")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> retryFailedNotification(
            @Parameter(description = "ID de la notification", required = true)
            @PathVariable Long id) {
        
        ApiResponse<String> response = notificationService.retryFailedNotification(id);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Test notification",
        description = "Envoie une notification de test (Admin seulement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Notification de test envoyée"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @PostMapping("/test")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> sendTestNotification(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser,
            @Parameter(description = "Type de notification (EMAIL, SMS)", required = true)
            @RequestParam String type) {
        
        ApiResponse<String> response = notificationService.sendTestNotification(currentUser.getId(), type);
        return ResponseEntity.ok(response);
    }
}