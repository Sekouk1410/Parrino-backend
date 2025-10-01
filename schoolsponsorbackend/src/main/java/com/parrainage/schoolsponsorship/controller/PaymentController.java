package com.parrainage.schoolsponsorship.controller;

import com.parrainage.schoolsponsorship.dto.response.ApiResponse;
import com.parrainage.schoolsponsorship.model.entity.Payment;
import com.parrainage.schoolsponsorship.model.enums.PaymentMethod;
import com.parrainage.schoolsponsorship.model.enums.PaymentStatus;
import com.parrainage.schoolsponsorship.security.UserPrincipal;
import com.parrainage.schoolsponsorship.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Contrôleur pour la gestion des paiements
 */
@RestController
@RequestMapping("/payments")
@Tag(name = "Paiements", description = "Endpoints pour la gestion des paiements et transactions")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Operation(
        summary = "Créer un paiement",
        description = "Crée un nouveau paiement dans le système"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201", 
            description = "Paiement créé avec succès",
            content = @Content(schema = @Schema(implementation = Payment.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Données de paiement invalides"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit"
        )
    })
    @PostMapping
    @PreAuthorize("hasRole('SPONSOR') or hasRole('ADMIN')")
    public ResponseEntity<Payment> createPayment(
            @Parameter(description = "Données du paiement à créer", required = true)
            @Valid @RequestBody PaymentService.CreatePaymentRequest request) {
        
        Payment payment = paymentService.createPayment(request);
        return ResponseEntity.ok(payment);
    }

    @Operation(
        summary = "Traiter un paiement",
        description = "Lance le traitement d'un paiement selon la méthode choisie"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Paiement traité avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Erreur lors du traitement"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Paiement non trouvé"
        )
    })
    @PostMapping("/{id}/process")
    @PreAuthorize("hasRole('SPONSOR') or hasRole('ADMIN') or hasRole('SCHOOL')")
    public ResponseEntity<ApiResponse<Payment>> processPayment(
            @Parameter(description = "ID du paiement", required = true)
            @PathVariable Long id) {
        
        ApiResponse<Payment> response = paymentService.processPayment(id);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Détails d'un paiement",
        description = "Récupère les détails d'un paiement spécifique"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Paiement trouvé",
            content = @Content(schema = @Schema(implementation = Payment.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Paiement non trouvé"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit"
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(
            @Parameter(description = "ID du paiement", required = true)
            @PathVariable Long id) {
        
        Payment payment = paymentService.getPaymentById(id);
        return ResponseEntity.ok(payment);
    }

    @Operation(
        summary = "Mes paiements (Parrain)",
        description = "Récupère la liste des paiements du parrain connecté"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Liste des paiements récupérée"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Parrain requis"
        )
    })
    @GetMapping("/my-payments")
    @PreAuthorize("hasRole('SPONSOR')")
    public ResponseEntity<Page<Payment>> getMyPayments(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser,
            @PageableDefault(size = 20) Pageable pageable) {
        
        // Récupérer l'ID du sponsor depuis l'utilisateur connecté
        // Note: Il faudrait ajouter une méthode dans UserService pour récupérer le sponsor par userId
        Page<Payment> payments = paymentService.getPaymentsBySponsor(currentUser.getId(), pageable);
        return ResponseEntity.ok(payments);
    }

    @Operation(
        summary = "Paiements d'une école",
        description = "Récupère la liste des paiements d'une école spécifique"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Liste des paiements récupérée"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit"
        )
    })
    @GetMapping("/school/{schoolId}")
    @PreAuthorize("hasRole('SCHOOL') or hasRole('ADMIN')")
    public ResponseEntity<Page<Payment>> getPaymentsBySchool(
            @Parameter(description = "ID de l'école", required = true)
            @PathVariable Long schoolId,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<Payment> payments = paymentService.getPaymentsBySchool(schoolId, pageable);
        return ResponseEntity.ok(payments);
    }

    @Operation(
        summary = "Rechercher paiements avec filtres",
        description = "Recherche des paiements avec différents critères de filtrage"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Résultats de recherche"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<Payment>> searchPayments(
            @Parameter(description = "ID du parrain")
            @RequestParam(required = false) Long sponsorId,
            @Parameter(description = "ID de l'école")
            @RequestParam(required = false) Long schoolId,
            @Parameter(description = "Statut du paiement")
            @RequestParam(required = false) PaymentStatus status,
            @Parameter(description = "Méthode de paiement")
            @RequestParam(required = false) PaymentMethod paymentMethod,
            @Parameter(description = "Date de début (format: yyyy-MM-dd'T'HH:mm:ss)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @Parameter(description = "Date de fin (format: yyyy-MM-dd'T'HH:mm:ss)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @Parameter(description = "Montant minimum")
            @RequestParam(required = false) BigDecimal minAmount,
            @Parameter(description = "Montant maximum")
            @RequestParam(required = false) BigDecimal maxAmount,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<Payment> payments = paymentService.getPaymentsWithFilters(
            sponsorId, schoolId, status, paymentMethod, 
            startDate, endDate, minAmount, maxAmount, pageable);
        return ResponseEntity.ok(payments);
    }

    @Operation(
        summary = "Annuler un paiement",
        description = "Annule un paiement en attente ou en cours de traitement"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Paiement annulé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Impossible d'annuler ce paiement"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Paiement non trouvé"
        )
    })
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('SPONSOR') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> cancelPayment(
            @Parameter(description = "ID du paiement", required = true)
            @PathVariable Long id,
            @Parameter(description = "Raison de l'annulation", required = true)
            @RequestParam String reason) {
        
        ApiResponse<String> response = paymentService.cancelPayment(id, reason);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Rembourser un paiement (Admin)",
        description = "Rembourse un paiement complété (accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Paiement remboursé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Impossible de rembourser ce paiement"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Paiement non trouvé"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> refundPayment(
            @Parameter(description = "ID du paiement", required = true)
            @PathVariable Long id,
            @Parameter(description = "Raison du remboursement", required = true)
            @RequestParam String reason) {
        
        ApiResponse<String> response = paymentService.refundPayment(id, reason);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Statistiques de paiements (Admin)",
        description = "Récupère les statistiques globales des paiements (accès admin uniquement)"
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
    public ResponseEntity<PaymentService.PaymentStatistics> getPaymentStatistics() {
        PaymentService.PaymentStatistics stats = paymentService.getPaymentStatistics();
        return ResponseEntity.ok(stats);
    }

    @Operation(
        summary = "Traiter paiements récurrents (Admin)",
        description = "Lance le traitement automatique des paiements récurrents dus (accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Traitement des paiements récurrents lancé"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @PostMapping("/process-recurring")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> processRecurringPayments() {
        paymentService.processRecurringPayments();
        ApiResponse<String> response = ApiResponse.success("Traitement des paiements récurrents lancé");
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Webhook Mobile Money",
        description = "Endpoint pour recevoir les notifications de callback des fournisseurs Mobile Money"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Notification traitée"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Données de notification invalides"
        )
    })
    @PostMapping("/webhook/mobile-money")
    public ResponseEntity<ApiResponse<String>> handleMobileMoneyWebhook(
            @Parameter(description = "Données de notification du fournisseur", required = true)
            @RequestBody String webhookData,
            @Parameter(description = "Signature de sécurité")
            @RequestHeader(value = "X-Signature", required = false) String signature) {
        
        // Ici on traiterait les webhooks des fournisseurs Mobile Money
        // Pour confirmer ou annuler les paiements en fonction des réponses
        
        ApiResponse<String> response = ApiResponse.success("Webhook traité avec succès");
        return ResponseEntity.ok(response);
    }
}