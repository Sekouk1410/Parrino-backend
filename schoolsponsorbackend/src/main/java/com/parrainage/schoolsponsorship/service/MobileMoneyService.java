package com.parrainage.schoolsponsorship.service;

import com.parrainage.schoolsponsorship.dto.request.MobileMoneyPaymentRequest;
import com.parrainage.schoolsponsorship.dto.response.ApiResponse;
import com.parrainage.schoolsponsorship.dto.response.MobileMoneyResponse;
import com.parrainage.schoolsponsorship.exception.PaymentException;
import com.parrainage.schoolsponsorship.exception.ResourceNotFoundException;
import com.parrainage.schoolsponsorship.model.entity.Payment;
import com.parrainage.schoolsponsorship.model.entity.Sponsor;
import com.parrainage.schoolsponsorship.model.entity.School;
import com.parrainage.schoolsponsorship.model.entity.Sponsorship;
import com.parrainage.schoolsponsorship.model.enums.PaymentMethod;
import com.parrainage.schoolsponsorship.model.enums.PaymentStatus;
import com.parrainage.schoolsponsorship.repository.PaymentRepository;
import com.parrainage.schoolsponsorship.repository.SponsorRepository;
import com.parrainage.schoolsponsorship.repository.SchoolRepository;
import com.parrainage.schoolsponsorship.repository.SponsorshipRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Service pour l'intégration avec les APIs Mobile Money
 */
@Service
public class MobileMoneyService {

    private static final Logger logger = LoggerFactory.getLogger(MobileMoneyService.class);

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SponsorRepository sponsorRepository;

    @Autowired
    private SchoolRepository schoolRepository;

    @Autowired
    private SponsorshipRepository sponsorshipRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${mobile-money.orange.api-url}")
    private String orangeApiUrl;

    @Value("${mobile-money.orange.client-id}")
    private String orangeClientId;

    @Value("${mobile-money.orange.client-secret}")
    private String orangeClientSecret;

    @Value("${mobile-money.orange.api-key:}")
    private String orangeMoneyApiKey;

    @Value("${mobile-money.moov.api-url}")
    private String moovApiUrl;

    @Value("${mobile-money.moov.api-key}")
    private String moovMoneyApiKey;

    @Value("${mobile-money.moov.api-url}")
    private String moovMoneyApiUrl;

    @Value("${mobile-money.orange.api-url}")
    private String orangeMoneyApiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Calcule les frais Orange Money
     */
    private BigDecimal calculateOrangeMoneyFees(BigDecimal amount) {
        // Structure de frais Orange Money Mali (exemple)
        if (amount.compareTo(BigDecimal.valueOf(1000)) <= 0) {
            return BigDecimal.valueOf(25);
        } else if (amount.compareTo(BigDecimal.valueOf(5000)) <= 0) {
            return BigDecimal.valueOf(50);
        } else if (amount.compareTo(BigDecimal.valueOf(15000)) <= 0) {
            return BigDecimal.valueOf(100);
        } else if (amount.compareTo(BigDecimal.valueOf(50000)) <= 0) {
            return BigDecimal.valueOf(200);
        } else {
            return amount.multiply(BigDecimal.valueOf(0.005)); // 0.5%
        }
    }

    /**
     * Calcule les frais Moov Money
     */
    private BigDecimal calculateMoovMoneyFees(BigDecimal amount) {
        // Structure de frais Moov Money Mali (exemple)
        if (amount.compareTo(BigDecimal.valueOf(1000)) <= 0) {
            return BigDecimal.valueOf(20);
        } else if (amount.compareTo(BigDecimal.valueOf(5000)) <= 0) {
            return BigDecimal.valueOf(45);
        } else if (amount.compareTo(BigDecimal.valueOf(15000)) <= 0) {
            return BigDecimal.valueOf(90);
        } else if (amount.compareTo(BigDecimal.valueOf(50000)) <= 0) {
            return BigDecimal.valueOf(180);
        } else {
            return amount.multiply(BigDecimal.valueOf(0.004)); // 0.4%
        }
    }

    /**
     * Traite un paiement Mobile Money
     */
    public boolean processPayment(Payment payment) {
        try {
            switch (payment.getPaymentMethod()) {
                case ORANGE_MONEY:
                    return processOrangeMoneyPayment(payment);
                case MOOV_MONEY:
                    return processMoovMoneyPayment(payment);
                default:
                    logger.error("Méthode de paiement non supportée: {}", payment.getPaymentMethod());
                    return false;
            }
        } catch (Exception e) {
            logger.error("Erreur lors du traitement du paiement Mobile Money {}: {}", 
                payment.getTransactionId(), e.getMessage());
            return false;
        }
    }

    /**
     * Traite un paiement Orange Money
     */
    private boolean processOrangeMoneyPayment(Payment payment) {
        try {
            logger.info("Traitement du paiement Orange Money: {}", payment.getTransactionId());

            // Vérifier la configuration
            if (orangeApiUrl == null || orangeApiUrl.startsWith("your-") ||
                orangeClientId == null || orangeClientId.startsWith("your-")) {
                logger.warn("Configuration Orange Money manquante - simulation du paiement");
                return simulatePaymentSuccess(payment);
            }

            // Obtenir le token d'accès
            String accessToken = getOrangeAccessToken();
            if (accessToken == null) {
                logger.error("Impossible d'obtenir le token d'accès Orange Money");
                return false;
            }

            // Préparer la requête de paiement
            Map<String, Object> paymentRequest = new HashMap<>();
            paymentRequest.put("customer", createOrangeCustomer(payment));
            paymentRequest.put("partner", createOrangePartner());
            paymentRequest.put("transaction", createOrangeTransaction(payment));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(accessToken);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(paymentRequest, headers);

            // Envoyer la requête
            ResponseEntity<Map> response = restTemplate.postForEntity(
                orangeApiUrl + "/payments", entity, Map.class);

            return handleOrangePaymentResponse(response, payment);

        } catch (Exception e) {
            logger.error("Erreur Orange Money pour {}: {}", payment.getTransactionId(), e.getMessage());
            return false;
        }
    }

    /**
     * Traite un paiement Moov Money
     */
    private boolean processMoovMoneyPayment(Payment payment) {
        try {
            logger.info("Traitement du paiement Moov Money: {}", payment.getTransactionId());

            // Vérifier la configuration
            if (moovApiUrl == null || moovApiUrl.startsWith("your-") ||
                moovMoneyApiKey == null || moovMoneyApiKey.startsWith("your-")) {
                logger.warn("Configuration Moov Money manquante - simulation du paiement");
                return simulatePaymentSuccess(payment);
            }

            // Préparer la requête de paiement
            Map<String, Object> paymentRequest = new HashMap<>();
            paymentRequest.put("amount", payment.getAmount().toString());
            paymentRequest.put("currency", payment.getCurrency());
            paymentRequest.put("phone", payment.getPhoneNumber());
            paymentRequest.put("reference", payment.getReferenceNumber());
            paymentRequest.put("description", payment.getDescription());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-API-Key", moovMoneyApiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(paymentRequest, headers);

            // Envoyer la requête
            ResponseEntity<Map> response = restTemplate.postForEntity(
                moovApiUrl + "/payments", entity, Map.class);

            return handleMoovPaymentResponse(response, payment);

        } catch (Exception e) {
            logger.error("Erreur Moov Money pour {}: {}", payment.getTransactionId(), e.getMessage());
            return false;
        }
    }

    /**
     * Obtient un token d'accès Orange Money
     */
    private String getOrangeAccessToken() {
        try {
            Map<String, String> tokenRequest = new HashMap<>();
            tokenRequest.put("grant_type", "client_credentials");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBasicAuth(orangeClientId, orangeClientSecret);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(tokenRequest, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                orangeApiUrl + "/oauth/token", entity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return (String) response.getBody().get("access_token");
            }

            return null;
        } catch (Exception e) {
            logger.error("Erreur lors de l'obtention du token Orange Money: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Crée l'objet customer pour Orange Money
     */
    private Map<String, Object> createOrangeCustomer(Payment payment) {
        Map<String, Object> customer = new HashMap<>();
        customer.put("msisdn", payment.getPhoneNumber());
        customer.put("firstName", payment.getSponsor().getUser().getFirstName());
        customer.put("lastName", payment.getSponsor().getUser().getLastName());
        return customer;
    }

    /**
     * Crée l'objet partner pour Orange Money
     */
    private Map<String, Object> createOrangePartner() {
        Map<String, Object> partner = new HashMap<>();
        partner.put("idTransaction", System.currentTimeMillis());
        partner.put("additionalInformations", "Paiement parrainage scolaire");
        return partner;
    }

    /**
     * Crée l'objet transaction pour Orange Money
     */
    private Map<String, Object> createOrangeTransaction(Payment payment) {
        Map<String, Object> transaction = new HashMap<>();
        transaction.put("amount", payment.getAmount().toString());
        transaction.put("currency", payment.getCurrency());
        transaction.put("reference", payment.getReferenceNumber());
        return transaction;
    }

    /**
     * Traite la réponse de paiement Orange Money
     */
    private boolean handleOrangePaymentResponse(ResponseEntity<Map> response, Payment payment) {
        if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
            Map<String, Object> responseBody = response.getBody();
            if (responseBody != null) {
                String status = (String) responseBody.get("status");
                String externalTransactionId = (String) responseBody.get("transactionId");
                
                payment.setExternalTransactionId(externalTransactionId);
                payment.setProviderResponse(responseBody.toString());

                if ("SUCCESS".equalsIgnoreCase(status) || "COMPLETED".equalsIgnoreCase(status)) {
                    logger.info("Paiement Orange Money réussi: {}", payment.getTransactionId());
                    return true;
                } else if ("PENDING".equalsIgnoreCase(status)) {
                    logger.info("Paiement Orange Money en attente: {}", payment.getTransactionId());
                    // On peut décider de considérer comme succès ou attendre une confirmation
                    return true;
                }
            }
        }

        logger.warn("Paiement Orange Money échoué: {} - Status: {}", 
            payment.getTransactionId(), response.getStatusCode());
        return false;
    }

    /**
     * Traite la réponse de paiement Moov Money
     */
    private boolean handleMoovPaymentResponse(ResponseEntity<Map> response, Payment payment) {
        if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
            Map<String, Object> responseBody = response.getBody();
            if (responseBody != null) {
                String status = (String) responseBody.get("status");
                String externalTransactionId = (String) responseBody.get("transactionId");
                
                payment.setExternalTransactionId(externalTransactionId);
                payment.setProviderResponse(responseBody.toString());

                if ("SUCCESS".equalsIgnoreCase(status) || "COMPLETED".equalsIgnoreCase(status)) {
                    logger.info("Paiement Moov Money réussi: {}", payment.getTransactionId());
                    return true;
                } else if ("PENDING".equalsIgnoreCase(status)) {
                    logger.info("Paiement Moov Money en attente: {}", payment.getTransactionId());
                    return true;
                }
            }
        }

        logger.warn("Paiement Moov Money échoué: {} - Status: {}", 
            payment.getTransactionId(), response.getStatusCode());
        return false;
    }

    /**
     * Simule un paiement réussi (pour les tests et quand les APIs ne sont pas configurées)
     */
    private boolean simulatePaymentSuccess(Payment payment) {
        logger.info("Simulation d'un paiement réussi pour: {}", payment.getTransactionId());
        
        // Générer un faux ID de transaction externe
        payment.setExternalTransactionId("SIM_" + System.currentTimeMillis());
        payment.setProviderResponse("Paiement simulé - Configuration API manquante");
        
        // Simuler un délai de traitement
        try {
            Thread.sleep(1000); // 1 seconde
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        return true; // Toujours réussi en mode simulation
    }

    /**
     * Vérifie le statut d'un paiement
     */
    public PaymentStatusResponse checkPaymentStatus(String externalTransactionId, PaymentMethod method) {
        try {
            switch (method) {
                case ORANGE_MONEY:
                    return checkOrangePaymentStatus(externalTransactionId);
                case MOOV_MONEY:
                    return checkMoovPaymentStatus(externalTransactionId);
                default:
                    return new PaymentStatusResponse("UNKNOWN", "Méthode non supportée");
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la vérification du statut du paiement {}: {}", 
                externalTransactionId, e.getMessage());
            return new PaymentStatusResponse("ERROR", e.getMessage());
        }
    }

    /**
     * Vérifie le statut d'un paiement Orange Money
     */
    private PaymentStatusResponse checkOrangePaymentStatus(String externalTransactionId) {
        // Implémentation de la vérification du statut Orange Money
        // Pour le moment, retourner COMPLETED
        return new PaymentStatusResponse("COMPLETED", "Paiement confirmé");
    }

    /**
     * Vérifie le statut d'un paiement Moov Money
     */
    private PaymentStatusResponse checkMoovPaymentStatus(String externalTransactionId) {
        // Implémentation de la vérification du statut Moov Money
        // Pour le moment, retourner COMPLETED
        return new PaymentStatusResponse("COMPLETED", "Paiement confirmé");
    }

    /**
     * Valide un numéro de téléphone pour Mobile Money
     */
    public boolean isValidMobileMoneyNumber(String phoneNumber, PaymentMethod method) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }

        String cleanNumber = phoneNumber.replaceAll("[^\\d]", "");

        switch (method) {
            case ORANGE_MONEY:
                // Orange Mali: commence par 07, 08, ou 09
                return cleanNumber.matches("^(\\+?223)?[789]\\d{7}$");
            case MOOV_MONEY:
                // Moov Mali: commence par 06 ou 65-69
                return cleanNumber.matches("^(\\+?223)?[6]\\d{7}$");
            default:
                return false;
        }
    }

    /**
     * Classe pour la réponse de statut de paiement
     */
    public static class PaymentStatusResponse {
        private final String status;
        private final String message;

        public PaymentStatusResponse(String status, String message) {
            this.status = status;
            this.message = message;
        }

        public String getStatus() { return status; }
        public String getMessage() { return message; }
    }

    /**
     * Initie un paiement Orange Money
     */
    @Transactional
    public MobileMoneyResponse initiateOrangeMoneyPayment(MobileMoneyPaymentRequest request, Long sponsorId) {
        try {
            // Valider les données
            validatePaymentRequest(request, sponsorId);
            
            // Créer le paiement
            Payment payment = createPaymentFromRequest(request, sponsorId, PaymentMethod.ORANGE_MONEY);
            payment = paymentRepository.save(payment);
            
            // Appeler l'API Orange Money
            if (isOrangeMoneyConfigured()) {
                return callOrangeMoneyAPI(payment, request);
            } else {
                // Mode simulation
                return simulateOrangeMoneyPayment(payment, request);
            }
            
        } catch (Exception e) {
            logger.error("Erreur lors de l'initiation du paiement Orange Money: {}", e.getMessage());
            throw new PaymentException("Erreur lors du paiement Orange Money: " + e.getMessage());
        }
    }

    /**
     * Initie un paiement Moov Money
     */
    @Transactional
    public MobileMoneyResponse initiateMoovMoneyPayment(MobileMoneyPaymentRequest request, Long sponsorId) {
        try {
            // Valider les données
            validatePaymentRequest(request, sponsorId);
            
            // Créer le paiement
            Payment payment = createPaymentFromRequest(request, sponsorId, PaymentMethod.MOOV_MONEY);
            payment = paymentRepository.save(payment);
            
            // Appeler l'API Moov Money
            if (isMoovMoneyConfigured()) {
                return callMoovMoneyAPI(payment, request);
            } else {
                // Mode simulation
                return simulateMoovMoneyPayment(payment, request);
            }
            
        } catch (Exception e) {
            logger.error("Erreur lors de l'initiation du paiement Moov Money: {}", e.getMessage());
            throw new PaymentException("Erreur lors du paiement Moov Money: " + e.getMessage());
        }
    }

    /**
     * Vérifie le statut d'un paiement
     */
    public MobileMoneyResponse checkPaymentStatus(String transactionId) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
            .orElseThrow(() -> new ResourceNotFoundException("Transaction non trouvée: " + transactionId));
        
        MobileMoneyResponse response = new MobileMoneyResponse();
        response.setTransactionId(payment.getTransactionId());
        response.setExternalTransactionId(payment.getExternalTransactionId());
        response.setStatus(payment.getStatus().name());
        response.setAmount(payment.getAmount());
        response.setFees(payment.getFees());
        response.setNetAmount(payment.getNetAmount());
        response.setCurrency(payment.getCurrency());
        response.setProvider(payment.getPaymentMethod().name().toLowerCase());
        response.setPhoneNumber(payment.getPhoneNumber());
        response.setTransactionDate(payment.getPaymentDate());
        response.setReceiptNumber(payment.getReceiptNumber());
        
        return response;
    }

    /**
     * Gère les webhooks Orange Money
     */
    @Transactional
    public void handleOrangeMoneyWebhook(String notificationData, String signature) {
        try {
            // Vérifier la signature si configurée
            if (orangeMoneyWebhookSecret != null && !verifyWebhookSignature(notificationData, signature, orangeMoneyWebhookSecret)) {
                logger.warn("Signature webhook Orange Money invalide");
                return;
            }
            
            // Parser les données
            Map<String, Object> data = objectMapper.readValue(notificationData, Map.class);
            String transactionId = (String) data.get("transaction_id");
            String status = (String) data.get("status");
            String externalId = (String) data.get("external_transaction_id");
            
            // Mettre à jour le paiement
            updatePaymentFromWebhook(transactionId, status, externalId, data);
            
        } catch (Exception e) {
            logger.error("Erreur lors du traitement du webhook Orange Money: {}", e.getMessage());
        }
    }

    /**
     * Gère les webhooks Moov Money
     */
    @Transactional
    public void handleMoovMoneyWebhook(String notificationData, String signature) {
        try {
            // Vérifier la signature si configurée
            if (moovMoneyWebhookSecret != null && !verifyWebhookSignature(notificationData, signature, moovMoneyWebhookSecret)) {
                logger.warn("Signature webhook Moov Money invalide");
                return;
            }
            
            // Parser les données
            Map<String, Object> data = objectMapper.readValue(notificationData, Map.class);
            String transactionId = (String) data.get("transaction_id");
            String status = (String) data.get("status");
            String externalId = (String) data.get("external_transaction_id");
            
            // Mettre à jour le paiement
            updatePaymentFromWebhook(transactionId, status, externalId, data);
            
        } catch (Exception e) {
            logger.error("Erreur lors du traitement du webhook Moov Money: {}", e.getMessage());
        }
    }

    /**
     * Annule un paiement
     */
    @Transactional
    public ApiResponse<String> cancelPayment(String transactionId, Long userId) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
            .orElseThrow(() -> new ResourceNotFoundException("Transaction non trouvée: " + transactionId));
        
        // Vérifier que l'utilisateur peut annuler ce paiement
        if (!payment.getSponsor().getUser().getId().equals(userId)) {
            throw new PaymentException("Vous n'êtes pas autorisé à annuler ce paiement");
        }
        
        // Vérifier que le paiement peut être annulé
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentException("Ce paiement ne peut plus être annulé");
        }
        
        // Annuler le paiement
        payment.setStatus(PaymentStatus.CANCELLED);
        payment.setProcessedDate(LocalDateTime.now());
        paymentRepository.save(payment);
        
        return ApiResponse.success("Paiement annulé avec succès", "Cancelled");
    }

    /**
     * Initie un remboursement
     */
    @Transactional
    public MobileMoneyResponse initiateRefund(Long paymentId, Double amount, String reason) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new ResourceNotFoundException("Paiement non trouvé: " + paymentId));
        
        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new PaymentException("Seuls les paiements complétés peuvent être remboursés");
        }
        
        BigDecimal refundAmount = amount != null ? BigDecimal.valueOf(amount) : payment.getAmount();
        
        if (refundAmount.compareTo(payment.getAmount()) > 0) {
            throw new PaymentException("Le montant du remboursement ne peut pas dépasser le montant original");
        }
        
        // Créer une transaction de remboursement
        String refundTransactionId = "REFUND_" + System.currentTimeMillis();
        
        // Simuler le remboursement (en production, appeler les APIs réelles)
        MobileMoneyResponse response = new MobileMoneyResponse();
        response.setTransactionId(refundTransactionId);
        response.setStatus("PROCESSING");
        response.setAmount(refundAmount);
        response.setProvider(payment.getPaymentMethod().name().toLowerCase());
        response.setMessage("Remboursement initié: " + reason);
        response.setTransactionDate(LocalDateTime.now());
        
        // Envoyer notification
        notificationService.createPaymentNotification(
            payment.getSponsor().getUser(),
            "Remboursement initié",
            "Un remboursement de " + refundAmount + " FCFA a été initié pour votre paiement.",
            payment.getTransactionId()
        );
        
        return response;
    }

    /**
     * Vérifie le solde d'un compte Mobile Money
     */
    public Double checkBalance(String phoneNumber, String provider) {
        // En mode simulation, retourner un solde aléatoire
        if (!isProviderConfigured(provider)) {
            return Math.random() * 100000; // Solde simulé entre 0 et 100,000 FCFA
        }
        
        // En production, appeler l'API du provider
        // TODO: Implémenter les appels API réels
        throw new PaymentException("Vérification de solde non disponible");
    }

    /**
     * Calcule les frais de transaction
     */
    public Double calculateTransactionFees(Double amount, String provider) {
        BigDecimal transactionAmount = BigDecimal.valueOf(amount);
        
        if ("orange_money".equals(provider)) {
            return calculateOrangeMoneyFees(transactionAmount).doubleValue();
        } else if ("moov_money".equals(provider)) {
            return calculateMoovMoneyFees(transactionAmount).doubleValue();
        }
        
        return 0.0;
    }

    // Méthodes privées
    
    private void validatePaymentRequest(MobileMoneyPaymentRequest request, Long sponsorId) {
        Sponsor sponsor = sponsorRepository.findById(sponsorId)
            .orElseThrow(() -> new ResourceNotFoundException("Parrain non trouvé: " + sponsorId));
        
        School school = schoolRepository.findById(request.getSchoolId())
            .orElseThrow(() -> new ResourceNotFoundException("École non trouvée: " + request.getSchoolId()));
        
        if (request.getSponsorshipId() != null) {
            Sponsorship sponsorship = sponsorshipRepository.findById(request.getSponsorshipId())
                .orElseThrow(() -> new ResourceNotFoundException("Parrainage non trouvé: " + request.getSponsorshipId()));
            
            if (!sponsorship.getSponsor().getId().equals(sponsorId)) {
                throw new PaymentException("Ce parrainage n'appartient pas à ce parrain");
            }
        }
    }
    
    private Payment createPaymentFromRequest(MobileMoneyPaymentRequest request, Long sponsorId, PaymentMethod method) {
        Sponsor sponsor = sponsorRepository.findById(sponsorId)
            .orElseThrow(() -> new ResourceNotFoundException("Parrain non trouvé: " + sponsorId));
        
        School school = schoolRepository.findById(request.getSchoolId())
            .orElseThrow(() -> new ResourceNotFoundException("École non trouvée: " + request.getSchoolId()));
        
        Payment payment = new Payment();
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(method);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setSponsor(sponsor);
        payment.setSchool(school);
        payment.setPhoneNumber(request.getFormattedPhoneNumber());
        payment.setDescription(request.getDescription());
        payment.setCurrency(request.getCurrency());
        payment.setIsRecurring(request.getIsRecurring());
        payment.setRecurringInterval(request.getRecurringInterval());
        
        if (request.getSponsorshipId() != null) {
            Sponsorship sponsorship = sponsorshipRepository.findById(request.getSponsorshipId())
                .orElseThrow(() -> new ResourceNotFoundException("Parrainage non trouvé: " + request.getSponsorshipId()));
            payment.setSponsorship(sponsorship);
        }
        
        // Calculer les frais
        BigDecimal fees = method == PaymentMethod.ORANGE_MONEY ? 
            calculateOrangeMoneyFees(request.getAmount()) : 
            calculateMoovMoneyFees(request.getAmount());
        payment.setFees(fees);
        payment.setNetAmount(request.getAmount().subtract(fees));
        
        return payment;
    }
    
    private MobileMoneyResponse callOrangeMoneyAPI(Payment payment, MobileMoneyPaymentRequest request) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(orangeMoneyApiKey);
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("amount", payment.getAmount());
            requestBody.put("currency", payment.getCurrency());
            requestBody.put("phone_number", payment.getPhoneNumber());
            requestBody.put("transaction_id", payment.getTransactionId());
            requestBody.put("description", payment.getDescription());
            requestBody.put("callback_url", request.getCallbackUrl());
            requestBody.put("return_url", request.getReturnUrl());
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(
                orangeMoneyApiUrl + "/payments", entity, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = response.getBody();
                String externalId = (String) responseBody.get("transaction_id");
                String status = (String) responseBody.get("status");
                String paymentUrl = (String) responseBody.get("payment_url");
                
                payment.setExternalTransactionId(externalId);
                payment.setStatus(PaymentStatus.valueOf(status.toUpperCase()));
                paymentRepository.save(payment);
                
                MobileMoneyResponse mobileResponse = new MobileMoneyResponse();
                mobileResponse.setTransactionId(payment.getTransactionId());
                mobileResponse.setExternalTransactionId(externalId);
                mobileResponse.setStatus(status);
                mobileResponse.setAmount(payment.getAmount());
                mobileResponse.setFees(payment.getFees());
                mobileResponse.setNetAmount(payment.getNetAmount());
                mobileResponse.setCurrency(payment.getCurrency());
                mobileResponse.setProvider("orange_money");
                mobileResponse.setPhoneNumber(payment.getPhoneNumber());
                mobileResponse.setPaymentUrl(paymentUrl);
                mobileResponse.setMessage("Paiement Orange Money initié avec succès");
                mobileResponse.setTransactionDate(LocalDateTime.now());
                
                return mobileResponse;
            } else {
                throw new PaymentException("Erreur API Orange Money: " + response.getStatusCode());
            }
            
        } catch (Exception e) {
            payment.markAsFailed("Erreur API Orange Money: " + e.getMessage());
            paymentRepository.save(payment);
            throw new PaymentException("Erreur lors de l'appel à l'API Orange Money: " + e.getMessage());
        }
    }
    
    private MobileMoneyResponse callMoovMoneyAPI(Payment payment, MobileMoneyPaymentRequest request) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + moovMoneyApiKey);
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("amount", payment.getAmount());
            requestBody.put("currency", payment.getCurrency());
            requestBody.put("phone_number", payment.getPhoneNumber());
            requestBody.put("transaction_id", payment.getTransactionId());
            requestBody.put("description", payment.getDescription());
            requestBody.put("callback_url", request.getCallbackUrl());
            requestBody.put("return_url", request.getReturnUrl());
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(
                moovMoneyApiUrl + "/payments", entity, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = response.getBody();
                String externalId = (String) responseBody.get("transaction_id");
                String status = (String) responseBody.get("status");
                String paymentUrl = (String) responseBody.get("payment_url");
                
                payment.setExternalTransactionId(externalId);
                payment.setStatus(PaymentStatus.valueOf(status.toUpperCase()));
                paymentRepository.save(payment);
                
                MobileMoneyResponse mobileResponse = new MobileMoneyResponse();
                mobileResponse.setTransactionId(payment.getTransactionId());
                mobileResponse.setExternalTransactionId(externalId);
                mobileResponse.setStatus(status);
                mobileResponse.setAmount(payment.getAmount());
                mobileResponse.setFees(payment.getFees());
                mobileResponse.setNetAmount(payment.getNetAmount());
                mobileResponse.setCurrency(payment.getCurrency());
                mobileResponse.setProvider("moov_money");
                mobileResponse.setPhoneNumber(payment.getPhoneNumber());
                mobileResponse.setPaymentUrl(paymentUrl);
                mobileResponse.setMessage("Paiement Moov Money initié avec succès");
                mobileResponse.setTransactionDate(LocalDateTime.now());
                
                return mobileResponse;
            } else {
                throw new PaymentException("Erreur API Moov Money: " + response.getStatusCode());
            }
            
        } catch (Exception e) {
            payment.markAsFailed("Erreur API Moov Money: " + e.getMessage());
            paymentRepository.save(payment);
            throw new PaymentException("Erreur lors de l'appel à l'API Moov Money: " + e.getMessage());
        }
    }
    
    private MobileMoneyResponse simulateOrangeMoneyPayment(Payment payment, MobileMoneyPaymentRequest request) {
        // Simulation d'un paiement Orange Money
        String externalId = "OM_" + System.currentTimeMillis();
        payment.setExternalTransactionId(externalId);
        payment.setStatus(PaymentStatus.PENDING);
        paymentRepository.save(payment);
        
        MobileMoneyResponse response = new MobileMoneyResponse();
        response.setTransactionId(payment.getTransactionId());
        response.setExternalTransactionId(externalId);
        response.setStatus("PENDING");
        response.setAmount(payment.getAmount());
        response.setFees(payment.getFees());
        response.setNetAmount(payment.getNetAmount());
        response.setCurrency(payment.getCurrency());
        response.setProvider("orange_money");
        response.setPhoneNumber(payment.getPhoneNumber());
        response.setMessage("Paiement Orange Money initié (mode simulation)");
        response.setTransactionDate(LocalDateTime.now());
        response.setRequiresUserAction(true);
        response.setActionMessage("Composez *144# pour confirmer le paiement");
        
        return response;
    }
    
    private MobileMoneyResponse simulateMoovMoneyPayment(Payment payment, MobileMoneyPaymentRequest request) {
        // Simulation d'un paiement Moov Money
        String externalId = "MM_" + System.currentTimeMillis();
        payment.setExternalTransactionId(externalId);
        payment.setStatus(PaymentStatus.PENDING);
        paymentRepository.save(payment);
        
        MobileMoneyResponse response = new MobileMoneyResponse();
        response.setTransactionId(payment.getTransactionId());
        response.setExternalTransactionId(externalId);
        response.setStatus("PENDING");
        response.setAmount(payment.getAmount());
        response.setFees(payment.getFees());
        response.setNetAmount(payment.getNetAmount());
        response.setCurrency(payment.getCurrency());
        response.setProvider("moov_money");
        response.setPhoneNumber(payment.getPhoneNumber());
        response.setMessage("Paiement Moov Money initié (mode simulation)");
        response.setTransactionDate(LocalDateTime.now());
        response.setRequiresUserAction(true);
        response.setActionMessage("Composez *555# pour confirmer le paiement");
        
        return response;
    }
    
    private void updatePaymentFromWebhook(String transactionId, String status, String externalId, Map<String, Object> data) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
            .orElse(null);
        
        if (payment == null) {
            logger.warn("Paiement non trouvé pour la transaction: {}", transactionId);
            return;
        }
        
        PaymentStatus oldStatus = payment.getStatus();
        PaymentStatus newStatus = PaymentStatus.valueOf(status.toUpperCase());
        
        payment.setStatus(newStatus);
        payment.setExternalTransactionId(externalId);
        payment.setProviderResponse(data.toString());
        
        if (newStatus == PaymentStatus.COMPLETED) {
            payment.markAsCompleted();
            String receiptNumber = (String) data.get("receipt_number");
            if (receiptNumber != null) {
                payment.setReceiptNumber(receiptNumber);
            }
        } else if (newStatus == PaymentStatus.FAILED) {
            String errorMessage = (String) data.get("error_message");
            payment.markAsFailed(errorMessage != null ? errorMessage : "Paiement échoué");
        }
        
        paymentRepository.save(payment);
        
        // Envoyer notification si le statut a changé
        if (oldStatus != newStatus) {
            String message = newStatus == PaymentStatus.COMPLETED ? 
                "Votre paiement de " + payment.getAmount() + " FCFA a été complété avec succès." :
                "Votre paiement de " + payment.getAmount() + " FCFA a échoué.";
            
            notificationService.createPaymentNotification(
                payment.getSponsor().getUser(),
                "Mise à jour de paiement",
                message,
                payment.getTransactionId()
            );
        }
    }
    
    private boolean verifyWebhookSignature(String payload, String signature, String secret) {
        if (signature == null || secret == null) {
            return false;
        }
        
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
            mac.init(secretKeySpec);
            
            byte[] hash = mac.doFinal(payload.getBytes());
            String expectedSignature = Base64.getEncoder().encodeToString(hash);
            
            return signature.equals(expectedSignature);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            logger.error("Erreur lors de la vérification de signature: {}", e.getMessage());
            return false;
        }
    }
    
    private boolean isOrangeMoneyConfigured() {
        return orangeMoneyApiKey != null && !orangeMoneyApiKey.isEmpty() &&
               orangeMoneyApiUrl != null && !orangeMoneyApiUrl.isEmpty();
    }
    
    private boolean isMoovMoneyConfigured() {
        return moovMoneyApiKey != null && !moovMoneyApiKey.isEmpty() &&
               moovMoneyApiUrl != null && !moovMoneyApiUrl.isEmpty();
    }
    
    private boolean isProviderConfigured(String provider) {
        return "orange_money".equals(provider) ? isOrangeMoneyConfigured() : isMoovMoneyConfigured();
    }
    
    @Value("${mobile-money.orange.webhook-secret:}")
    private String orangeMoneyWebhookSecret;
    
    @Value("${mobile-money.moov.webhook-secret:}")
    private String moovMoneyWebhookSecret;
}