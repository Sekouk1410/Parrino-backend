package com.parrainage.schoolsponsorship.service;

import com.parrainage.schoolsponsorship.dto.response.ApiResponse;
import com.parrainage.schoolsponsorship.exception.BadRequestException;
import com.parrainage.schoolsponsorship.exception.ResourceNotFoundException;
import com.parrainage.schoolsponsorship.model.entity.*;
import com.parrainage.schoolsponsorship.model.enums.PaymentMethod;
import com.parrainage.schoolsponsorship.model.enums.PaymentStatus;
import com.parrainage.schoolsponsorship.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service pour la gestion des paiements
 */
@Service
@Transactional
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private SponsorRepository sponsorRepository;

    @Autowired
    private SchoolRepository schoolRepository;

    @Autowired
    private SponsorshipRepository sponsorshipRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private SmsService smsService;

    @Autowired
    private MobileMoneyService mobileMoneyService;

    /**
     * Crée un nouveau paiement
     */
    public Payment createPayment(CreatePaymentRequest request) {
        // Valider les données de base
        validatePaymentRequest(request);

        // Récupérer les entités nécessaires
        Sponsor sponsor = sponsorRepository.findById(request.getSponsorId())
            .orElseThrow(() -> new ResourceNotFoundException("Parrain non trouvé"));

        School school = schoolRepository.findById(request.getSchoolId())
            .orElseThrow(() -> new ResourceNotFoundException("École non trouvée"));

        Sponsorship sponsorship = null;
        if (request.getSponsorshipId() != null) {
            sponsorship = sponsorshipRepository.findById(request.getSponsorshipId())
                .orElseThrow(() -> new ResourceNotFoundException("Parrainage non trouvé"));
        }

        // Créer le paiement
        Payment payment = new Payment();
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setSponsor(sponsor);
        payment.setSchool(school);
        payment.setSponsorship(sponsorship);
        payment.setDescription(request.getDescription());
        payment.setCurrency(request.getCurrency() != null ? request.getCurrency() : "XOF");
        payment.setPhoneNumber(request.getPhoneNumber());
        payment.setDueDate(request.getDueDate());
        payment.setIsRecurring(request.getIsRecurring());
        payment.setRecurringInterval(request.getRecurringInterval());

        if (request.getIsRecurring() && request.getRecurringInterval() != null) {
            payment.setNextPaymentDate(calculateNextPaymentDate(request.getRecurringInterval()));
        }

        // Générer les IDs de transaction
        payment.setTransactionId(generateTransactionId());
        payment.setReferenceNumber(generateReferenceNumber());

        Payment savedPayment = paymentRepository.save(payment);

        logger.info("Nouveau paiement créé: {} pour le montant de {} FCFA", 
            savedPayment.getTransactionId(), savedPayment.getAmount());

        return savedPayment;
    }

    /**
     * Traite un paiement selon la méthode choisie
     */
    public ApiResponse<Payment> processPayment(Long paymentId) {
        Payment payment = getPaymentById(paymentId);

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new BadRequestException("Ce paiement a déjà été traité");
        }

        try {
            payment.markAsProcessing();
            paymentRepository.save(payment);

            boolean success = false;
            String failureReason = null;

            switch (payment.getPaymentMethod()) {
                case ORANGE_MONEY:
                case MOOV_MONEY:
                    success = processMobileMoneyPayment(payment);
                    break;
                case BANK_CARD:
                    success = processBankCardPayment(payment);
                    break;
                case PAYPAL:
                    success = processPayPalPayment(payment);
                    break;
                case BANK_TRANSFER:
                    success = processBankTransferPayment(payment);
                    break;
                case CASH:
                    success = processCashPayment(payment);
                    break;
                default:
                    failureReason = "Méthode de paiement non supportée";
            }

            if (success) {
                payment.markAsCompleted();
                payment.setPaymentDate(LocalDateTime.now());
                
                // Calculer les frais et le montant net
                calculatePaymentFees(payment);
                
                // Mettre à jour les statistiques du parrainage
                updateSponsorshipStats(payment);
                
                paymentRepository.save(payment);

                // Envoyer les notifications
                sendPaymentNotifications(payment);

                logger.info("Paiement traité avec succès: {}", payment.getTransactionId());
                return ApiResponse.success("Paiement traité avec succès", payment);

            } else {
                payment.markAsFailed(failureReason != null ? failureReason : "Échec du traitement du paiement");
                paymentRepository.save(payment);

                logger.warn("Échec du paiement: {}", payment.getTransactionId());
                return ApiResponse.error("Échec du traitement du paiement");
            }

        } catch (Exception e) {
            payment.markAsFailed("Erreur système: " + e.getMessage());
            paymentRepository.save(payment);

            logger.error("Erreur lors du traitement du paiement {}: {}", 
                paymentId, e.getMessage());
            return ApiResponse.error("Erreur lors du traitement du paiement");
        }
    }

    /**
     * Récupère un paiement par ID
     */
    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Paiement non trouvé avec l'ID: " + id));
    }

    /**
     * Récupère les paiements d'un parrain
     */
    public Page<Payment> getPaymentsBySponsor(Long sponsorId, Pageable pageable) {
        return paymentRepository.findBySponsorId(sponsorId, pageable);
    }

    /**
     * Récupère les paiements d'une école
     */
    public Page<Payment> getPaymentsBySchool(Long schoolId, Pageable pageable) {
        return paymentRepository.findBySchoolId(schoolId, pageable);
    }

    /**
     * Récupère les paiements avec filtres
     */
    public Page<Payment> getPaymentsWithFilters(Long sponsorId, Long schoolId, PaymentStatus status,
                                              PaymentMethod paymentMethod, LocalDateTime startDate,
                                              LocalDateTime endDate, BigDecimal minAmount,
                                              BigDecimal maxAmount, Pageable pageable) {
        return paymentRepository.findPaymentsWithFilters(sponsorId, schoolId, status, paymentMethod,
            startDate, endDate, minAmount, maxAmount, pageable);
    }

    /**
     * Annule un paiement
     */
    public ApiResponse<String> cancelPayment(Long paymentId, String reason) {
        Payment payment = getPaymentById(paymentId);

        if (payment.getStatus() == PaymentStatus.COMPLETED) {
            throw new BadRequestException("Impossible d'annuler un paiement déjà complété");
        }

        payment.setStatus(PaymentStatus.CANCELLED);
        payment.setFailureReason(reason);
        paymentRepository.save(payment);

        logger.info("Paiement annulé: {} - Raison: {}", payment.getTransactionId(), reason);
        return ApiResponse.success("Paiement annulé avec succès");
    }

    /**
     * Rembourse un paiement
     */
    public ApiResponse<String> refundPayment(Long paymentId, String reason) {
        Payment payment = getPaymentById(paymentId);

        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new BadRequestException("Seuls les paiements complétés peuvent être remboursés");
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setFailureReason(reason);
        
        // Ajuster les statistiques du parrainage
        if (payment.getSponsorship() != null) {
            Sponsorship sponsorship = payment.getSponsorship();
            sponsorship.setTotalPaid(sponsorship.getTotalPaid().subtract(payment.getAmount()));
            sponsorshipRepository.save(sponsorship);
        }

        paymentRepository.save(payment);

        logger.info("Paiement remboursé: {} - Raison: {}", payment.getTransactionId(), reason);
        return ApiResponse.success("Paiement remboursé avec succès");
    }

    /**
     * Récupère les statistiques de paiement
     */
    public PaymentStatistics getPaymentStatistics() {
        long totalPayments = paymentRepository.count();
        long completedPayments = paymentRepository.countCompletedPayments();
        BigDecimal totalAmount = paymentRepository.getTotalCompletedPaymentsAmount();
        BigDecimal averageAmount = paymentRepository.getAveragePaymentAmount();

        return new PaymentStatistics(totalPayments, completedPayments, 
            totalAmount != null ? totalAmount : BigDecimal.ZERO,
            averageAmount != null ? averageAmount : BigDecimal.ZERO);
    }

    /**
     * Traite les paiements récurrents dus
     */
    @Transactional
    public void processRecurringPayments() {
        List<Payment> recurringPayments = paymentRepository.findRecurringPaymentsDue(LocalDateTime.now());
        
        for (Payment originalPayment : recurringPayments) {
            try {
                // Créer un nouveau paiement basé sur le paiement récurrent
                CreatePaymentRequest newPaymentRequest = new CreatePaymentRequest();
                newPaymentRequest.setSponsorId(originalPayment.getSponsor().getId());
                newPaymentRequest.setSchoolId(originalPayment.getSchool().getId());
                newPaymentRequest.setSponsorshipId(originalPayment.getSponsorship() != null ? 
                    originalPayment.getSponsorship().getId() : null);
                newPaymentRequest.setAmount(originalPayment.getAmount());
                newPaymentRequest.setPaymentMethod(originalPayment.getPaymentMethod());
                newPaymentRequest.setDescription("Paiement récurrent automatique");
                newPaymentRequest.setPhoneNumber(originalPayment.getPhoneNumber());
                newPaymentRequest.setIsRecurring(true);
                newPaymentRequest.setRecurringInterval(originalPayment.getRecurringInterval());

                Payment newPayment = createPayment(newPaymentRequest);
                processPayment(newPayment.getId());

                // Mettre à jour la date du prochain paiement
                originalPayment.setNextPaymentDate(
                    calculateNextPaymentDate(originalPayment.getRecurringInterval())
                );
                paymentRepository.save(originalPayment);

                logger.info("Paiement récurrent traité automatiquement: {}", newPayment.getTransactionId());

            } catch (Exception e) {
                logger.error("Erreur lors du traitement du paiement récurrent pour {}: {}", 
                    originalPayment.getTransactionId(), e.getMessage());
            }
        }
    }

    // Méthodes privées

    private void validatePaymentRequest(CreatePaymentRequest request) {
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Le montant doit être positif");
        }

        if (request.getPaymentMethod() == null) {
            throw new BadRequestException("La méthode de paiement est obligatoire");
        }

        if (request.getSponsorId() == null) {
            throw new BadRequestException("L'ID du parrain est obligatoire");
        }

        if (request.getSchoolId() == null) {
            throw new BadRequestException("L'ID de l'école est obligatoire");
        }

        // Validation spécifique pour Mobile Money
        if ((request.getPaymentMethod() == PaymentMethod.ORANGE_MONEY || 
             request.getPaymentMethod() == PaymentMethod.MOOV_MONEY) &&
            (request.getPhoneNumber() == null || request.getPhoneNumber().trim().isEmpty())) {
            throw new BadRequestException("Le numéro de téléphone est obligatoire pour " + 
                request.getPaymentMethod().getDescription());
        }
    }

    private boolean processMobileMoneyPayment(Payment payment) {
        try {
            return mobileMoneyService.processPayment(payment);
        } catch (Exception e) {
            logger.error("Erreur Mobile Money pour le paiement {}: {}", 
                payment.getTransactionId(), e.getMessage());
            return false;
        }
    }

    private boolean processBankCardPayment(Payment payment) {
        // Implémentation du traitement par carte bancaire
        // Pour le moment, simulation d'un succès
        logger.info("Traitement par carte bancaire simulé pour: {}", payment.getTransactionId());
        return true;
    }

    private boolean processPayPalPayment(Payment payment) {
        // Implémentation du traitement PayPal
        // Pour le moment, simulation d'un succès
        logger.info("Traitement PayPal simulé pour: {}", payment.getTransactionId());
        return true;
    }

    private boolean processBankTransferPayment(Payment payment) {
        // Pour les virements bancaires, le paiement doit être confirmé manuellement
        logger.info("Virement bancaire en attente de confirmation pour: {}", payment.getTransactionId());
        return true;
    }

    private boolean processCashPayment(Payment payment) {
        // Pour les paiements en espèces, marquer comme réussi
        logger.info("Paiement en espèces confirmé pour: {}", payment.getTransactionId());
        return true;
    }

    private void calculatePaymentFees(Payment payment) {
        BigDecimal fees = BigDecimal.ZERO;
        
        switch (payment.getPaymentMethod()) {
            case ORANGE_MONEY:
            case MOOV_MONEY:
                fees = payment.getAmount().multiply(new BigDecimal("0.01")); // 1% de frais
                break;
            case BANK_CARD:
                fees = payment.getAmount().multiply(new BigDecimal("0.025")); // 2.5% de frais
                break;
            case PAYPAL:
                fees = payment.getAmount().multiply(new BigDecimal("0.035")); // 3.5% de frais
                break;
            default:
                fees = BigDecimal.ZERO;
        }
        
        payment.setFees(fees);
        payment.setNetAmount(payment.getAmount().subtract(fees));
    }

    private void updateSponsorshipStats(Payment payment) {
        if (payment.getSponsorship() != null) {
            Sponsorship sponsorship = payment.getSponsorship();
            sponsorship.setTotalPaid(sponsorship.getTotalPaid().add(payment.getAmount()));
            sponsorshipRepository.save(sponsorship);

            // Mettre à jour les statistiques du parrain
            Sponsor sponsor = sponsorship.getSponsor();
            sponsor.setTotalContributed(sponsor.getTotalContributed().add(payment.getAmount()));
            sponsorRepository.save(sponsor);
        }
    }

    private void sendPaymentNotifications(Payment payment) {
        try {
            User sponsorUser = payment.getSponsor().getUser();
            
            // Créer une notification de paiement
            notificationService.createPaymentNotification(
                sponsorUser,
                "Paiement confirmé",
                "Votre paiement de " + payment.getAmount() + " FCFA a été traité avec succès.",
                payment.getTransactionId()
            );

            // Envoyer un SMS si disponible
            if (sponsorUser.getPhoneNumber() != null && !sponsorUser.getPhoneNumber().isEmpty()) {
                String childName = payment.getSponsorship() != null ? 
                    payment.getSponsorship().getChild().getFullName() : "l'école";
                smsService.sendPaymentNotificationSms(
                    sponsorUser.getPhoneNumber(),
                    sponsorUser.getFirstName(),
                    childName,
                    payment.getAmount().toString()
                );
            }

        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi des notifications pour le paiement {}: {}", 
                payment.getTransactionId(), e.getMessage());
        }
    }

    private String generateTransactionId() {
        return "TXN_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String generateReferenceNumber() {
        return "REF_" + System.currentTimeMillis();
    }

    private LocalDateTime calculateNextPaymentDate(String interval) {
        LocalDateTime now = LocalDateTime.now();
        switch (interval.toUpperCase()) {
            case "MONTHLY":
                return now.plusMonths(1);
            case "QUARTERLY":
                return now.plusMonths(3);
            case "YEARLY":
                return now.plusYears(1);
            default:
                return now.plusMonths(1); // Par défaut mensuel
        }
    }

    // Classes internes

    public static class CreatePaymentRequest {
        private Long sponsorId;
        private Long schoolId;
        private Long sponsorshipId;
        private BigDecimal amount;
        private PaymentMethod paymentMethod;
        private String description;
        private String phoneNumber;
        private String currency;
        private LocalDateTime dueDate;
        private Boolean isRecurring = false;
        private String recurringInterval;

        // Getters and Setters
        public Long getSponsorId() { return sponsorId; }
        public void setSponsorId(Long sponsorId) { this.sponsorId = sponsorId; }
        
        public Long getSchoolId() { return schoolId; }
        public void setSchoolId(Long schoolId) { this.schoolId = schoolId; }
        
        public Long getSponsorshipId() { return sponsorshipId; }
        public void setSponsorshipId(Long sponsorshipId) { this.sponsorshipId = sponsorshipId; }
        
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        
        public PaymentMethod getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
        
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
        
        public LocalDateTime getDueDate() { return dueDate; }
        public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
        
        public Boolean getIsRecurring() { return isRecurring; }
        public void setIsRecurring(Boolean isRecurring) { this.isRecurring = isRecurring; }
        
        public String getRecurringInterval() { return recurringInterval; }
        public void setRecurringInterval(String recurringInterval) { this.recurringInterval = recurringInterval; }
    }

    public static class PaymentStatistics {
        private final long totalPayments;
        private final long completedPayments;
        private final BigDecimal totalAmount;
        private final BigDecimal averageAmount;

        public PaymentStatistics(long totalPayments, long completedPayments, 
                               BigDecimal totalAmount, BigDecimal averageAmount) {
            this.totalPayments = totalPayments;
            this.completedPayments = completedPayments;
            this.totalAmount = totalAmount;
            this.averageAmount = averageAmount;
        }

        public long getTotalPayments() { return totalPayments; }
        public long getCompletedPayments() { return completedPayments; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public BigDecimal getAverageAmount() { return averageAmount; }
    }

    /**
     * Récupère l'historique des paiements Mobile Money
     */
    public Page<Payment> getMobileMoneyPaymentHistory(Long userId, String status, String method, Pageable pageable) {
        PaymentStatus paymentStatus = null;
        if (status != null) {
            try {
                paymentStatus = PaymentStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Ignorer les statuts invalides
            }
        }
        
        PaymentMethod paymentMethod = null;
        if (method != null) {
            try {
                paymentMethod = PaymentMethod.valueOf(method.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Ignorer les méthodes invalides
            }
        }
        
        // Récupérer uniquement les paiements Mobile Money de cet utilisateur
        return paymentRepository.findMobileMoneyPaymentsByUser(userId, paymentStatus, paymentMethod, pageable);
    }
}