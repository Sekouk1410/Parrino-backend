package com.parrainage.schoolsponsorship.controller;

import com.parrainage.schoolsponsorship.dto.request.MobileMoneyPaymentRequest;
import com.parrainage.schoolsponsorship.dto.response.ApiResponse;
import com.parrainage.schoolsponsorship.dto.response.MobileMoneyResponse;
import com.parrainage.schoolsponsorship.model.entity.Payment;
import com.parrainage.schoolsponsorship.security.UserPrincipal;
import com.parrainage.schoolsponsorship.service.MobileMoneyService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Contrôleur pour les paiements Mobile Money
 */
@RestController
@RequestMapping("/mobile-money")
@Tag(name = "Mobile Money", description = "Endpoints pour les paiements Mobile Money (Orange Money, Moov Money)")
@SecurityRequirement(name = "bearerAuth")
public class MobileMoneyController {

    @Autowired
    private MobileMoneyService mobileMoneyService;

    @Autowired
    private PaymentService paymentService;

    @Operation(
        summary = "Initier paiement Orange Money",
        description = "Initie un paiement via Orange Money API"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Paiement initié avec succès",
            content = @Content(schema = @Schema(implementation = MobileMoneyResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Données de paiement invalides"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Non authentifié"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "402", 
            description = "Erreur de paiement Mobile Money"
        )
    })
    @PostMapping("/orange-money/pay")
    @PreAuthorize("hasRole('SPONSOR') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MobileMoneyResponse>> initiateOrangeMoneyPayment(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser,
            @Parameter(description = "Détails du paiement Orange Money", required = true)
            @Valid @RequestBody MobileMoneyPaymentRequest paymentRequest) {
        
        MobileMoneyResponse response = mobileMoneyService.initiateOrangeMoneyPayment(
            paymentRequest, currentUser.getId());
        
        ApiResponse<MobileMoneyResponse> apiResponse = ApiResponse.success(
            "Paiement Orange Money initié avec succès", response);
        return ResponseEntity.ok(apiResponse);
    }

    @Operation(
        summary = "Initier paiement Moov Money",
        description = "Initie un paiement via Moov Money API"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Paiement initié avec succès",
            content = @Content(schema = @Schema(implementation = MobileMoneyResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Données de paiement invalides"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Non authentifié"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "402", 
            description = "Erreur de paiement Mobile Money"
        )
    })
    @PostMapping("/moov-money/pay")
    @PreAuthorize("hasRole('SPONSOR') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MobileMoneyResponse>> initiateMoovMoneyPayment(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser,
            @Parameter(description = "Détails du paiement Moov Money", required = true)
            @Valid @RequestBody MobileMoneyPaymentRequest paymentRequest) {
        
        MobileMoneyResponse response = mobileMoneyService.initiateMoovMoneyPayment(
            paymentRequest, currentUser.getId());
        
        ApiResponse<MobileMoneyResponse> apiResponse = ApiResponse.success(
            "Paiement Moov Money initié avec succès", response);
        return ResponseEntity.ok(apiResponse);
    }

    @Operation(
        summary = "Vérifier statut paiement",
        description = "Vérifie le statut d'un paiement Mobile Money"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Statut récupéré avec succès",
            content = @Content(schema = @Schema(implementation = MobileMoneyResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Transaction non trouvée"
        )
    })
    @GetMapping("/status/{transactionId}")
    public ResponseEntity<ApiResponse<MobileMoneyResponse>> checkPaymentStatus(
            @Parameter(description = "ID de transaction", required = true)
            @PathVariable String transactionId) {
        
        MobileMoneyResponse response = mobileMoneyService.checkPaymentStatus(transactionId);
        
        ApiResponse<MobileMoneyResponse> apiResponse = ApiResponse.success(
            "Statut de paiement récupéré", response);
        return ResponseEntity.ok(apiResponse);
    }

    @Operation(
        summary = "Webhook Orange Money",
        description = "Endpoint de callback pour les notifications Orange Money"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Notification traitée avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Données de notification invalides"
        )
    })
    @PostMapping("/orange-money/webhook")
    public ResponseEntity<ApiResponse<String>> handleOrangeMoneyWebhook(
            @Parameter(description = "Données de notification Orange Money", required = true)
            @RequestBody String notificationData,
            @RequestHeader(value = "X-Orange-Signature", required = false) String signature) {
        
        mobileMoneyService.handleOrangeMoneyWebhook(notificationData, signature);
        
        ApiResponse<String> response = ApiResponse.success(
            "Notification Orange Money traitée avec succès", "OK");
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Webhook Moov Money",
        description = "Endpoint de callback pour les notifications Moov Money"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Notification traitée avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Données de notification invalides"
        )
    })
    @PostMapping("/moov-money/webhook")
    public ResponseEntity<ApiResponse<String>> handleMoovMoneyWebhook(
            @Parameter(description = "Données de notification Moov Money", required = true)
            @RequestBody String notificationData,
            @RequestHeader(value = "X-Moov-Signature", required = false) String signature) {
        
        mobileMoneyService.handleMoovMoneyWebhook(notificationData, signature);
        
        ApiResponse<String> response = ApiResponse.success(
            "Notification Moov Money traitée avec succès", "OK");
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Annuler paiement",
        description = "Annule un paiement Mobile Money en cours"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Paiement annulé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Impossible d'annuler le paiement"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Transaction non trouvée"
        )
    })
    @PostMapping("/cancel/{transactionId}")
    public ResponseEntity<ApiResponse<String>> cancelPayment(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser,
            @Parameter(description = "ID de transaction", required = true)
            @PathVariable String transactionId) {
        
        ApiResponse<String> response = mobileMoneyService.cancelPayment(transactionId, currentUser.getId());
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Historique paiements Mobile Money",
        description = "Récupère l'historique des paiements Mobile Money de l'utilisateur"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Historique récupéré avec succès"
        )
    })
    @GetMapping("/history")
    public ResponseEntity<Page<Payment>> getMobileMoneyPaymentHistory(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser,
            @Parameter(description = "Filtrer par statut")
            @RequestParam(required = false) String status,
            @Parameter(description = "Filtrer par méthode (ORANGE_MONEY, MOOV_MONEY)")
            @RequestParam(required = false) String method,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<Payment> payments = paymentService.getMobileMoneyPaymentHistory(
            currentUser.getId(), status, method, pageable);
        return ResponseEntity.ok(payments);
    }

    @Operation(
        summary = "Remboursement",
        description = "Initie un remboursement Mobile Money (Admin seulement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Remboursement initié avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Paiement non trouvé"
        )
    })
    @PostMapping("/refund/{paymentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MobileMoneyResponse>> initiateRefund(
            @Parameter(description = "ID du paiement à rembourser", required = true)
            @PathVariable Long paymentId,
            @Parameter(description = "Montant du remboursement", required = false)
            @RequestParam(required = false) Double amount,
            @Parameter(description = "Raison du remboursement", required = true)
            @RequestParam String reason) {
        
        MobileMoneyResponse response = mobileMoneyService.initiateRefund(paymentId, amount, reason);
        
        ApiResponse<MobileMoneyResponse> apiResponse = ApiResponse.success(
            "Remboursement initié avec succès", response);
        return ResponseEntity.ok(apiResponse);
    }

    @Operation(
        summary = "Solde compte Mobile Money",
        description = "Récupère le solde du compte Mobile Money (si disponible via API)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Solde récupéré avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "503", 
            description = "Service indisponible"
        )
    })
    @GetMapping("/balance")
    public ResponseEntity<ApiResponse<Double>> checkBalance(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser,
            @Parameter(description = "Numéro de téléphone", required = true)
            @RequestParam String phoneNumber,
            @Parameter(description = "Provider (orange_money, moov_money)", required = true)
            @RequestParam String provider) {
        
        Double balance = mobileMoneyService.checkBalance(phoneNumber, provider);
        
        ApiResponse<Double> response = ApiResponse.success(
            "Solde récupéré avec succès", balance);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Frais de transaction",
        description = "Calcule les frais de transaction pour un montant donné"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Frais calculés avec succès"
        )
    })
    @GetMapping("/fees")
    public ResponseEntity<ApiResponse<Double>> calculateTransactionFees(
            @Parameter(description = "Montant de la transaction", required = true)
            @RequestParam Double amount,
            @Parameter(description = "Provider (orange_money, moov_money)", required = true)
            @RequestParam String provider) {
        
        Double fees = mobileMoneyService.calculateTransactionFees(amount, provider);
        
        ApiResponse<Double> response = ApiResponse.success(
            "Frais calculés avec succès", fees);
        return ResponseEntity.ok(response);
    }
}