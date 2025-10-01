package com.parrainage.schoolsponsorship.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

/**
 * Service pour l'envoi de SMS via Twilio
 */
@Service
public class SmsService {

    private static final Logger logger = LoggerFactory.getLogger(SmsService.class);

    @Value("${twilio.account-sid}")
    private String accountSid;

    @Value("${twilio.auth-token}")
    private String authToken;

    @Value("${twilio.phone-number}")
    private String fromPhoneNumber;

    @PostConstruct
    public void initTwilio() {
        try {
            if (accountSid != null && !accountSid.startsWith("your-") && 
                authToken != null && !authToken.startsWith("your-")) {
                Twilio.init(accountSid, authToken);
                logger.info("Twilio initialisé avec succès");
            } else {
                logger.warn("Configuration Twilio manquante - les SMS ne seront pas envoyés");
            }
        } catch (Exception e) {
            logger.error("Erreur lors de l'initialisation de Twilio: {}", e.getMessage());
        }
    }

    /**
     * Envoie un SMS
     */
    @Async
    public void sendSms(String toPhoneNumber, String messageText) {
        try {
            if (accountSid == null || accountSid.startsWith("your-")) {
                logger.warn("SMS non envoyé - Configuration Twilio manquante. Message: {} vers {}", 
                    messageText, toPhoneNumber);
                return;
            }

            // Formatage du numéro de téléphone
            String formattedToNumber = formatPhoneNumber(toPhoneNumber);
            String formattedFromNumber = formatPhoneNumber(fromPhoneNumber);

            Message message = Message.creator(
                new PhoneNumber(formattedToNumber),
                new PhoneNumber(formattedFromNumber),
                messageText
            ).create();

            logger.info("SMS envoyé avec succès. SID: {} vers {}", message.getSid(), toPhoneNumber);
            
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi du SMS vers {}: {}", toPhoneNumber, e.getMessage());
            throw new RuntimeException("Erreur lors de l'envoi du SMS", e);
        }
    }

    /**
     * Envoie un SMS de vérification
     */
    @Async
    public void sendVerificationSms(String toPhoneNumber, String verificationCode) {
        String message = "Votre code de vérification pour la plateforme de parrainage scolaire est: " + verificationCode;
        sendSms(toPhoneNumber, message);
    }

    /**
     * Envoie un SMS de notification de paiement
     */
    @Async
    public void sendPaymentNotificationSms(String toPhoneNumber, String sponsorName, 
                                         String childName, String amount) {
        String message = String.format(
            "Bonjour %s, votre paiement de %s FCFA pour %s a été confirmé. Merci pour votre générosité!",
            sponsorName, amount, childName
        );
        sendSms(toPhoneNumber, message);
    }

    /**
     * Envoie un SMS de rappel de paiement
     */
    @Async
    public void sendPaymentReminderSms(String toPhoneNumber, String sponsorName, 
                                     String childName, String dueAmount) {
        String message = String.format(
            "Rappel: Bonjour %s, votre contribution mensuelle de %s FCFA pour %s est due. Merci de procéder au paiement.",
            sponsorName, dueAmount, childName
        );
        sendSms(toPhoneNumber, message);
    }

    /**
     * Envoie un SMS de notification de rapport
     */
    @Async
    public void sendReportNotificationSms(String toPhoneNumber, String sponsorName, String childName) {
        String message = String.format(
            "Bonjour %s, le rapport mensuel de %s est disponible sur votre tableau de bord.",
            sponsorName, childName
        );
        sendSms(toPhoneNumber, message);
    }

    /**
     * Formate un numéro de téléphone au format international
     */
    private String formatPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            throw new IllegalArgumentException("Numéro de téléphone vide");
        }

        // Supprimer tous les espaces et caractères spéciaux
        String cleaned = phoneNumber.replaceAll("[^\\d+]", "");

        // Si le numéro commence par +, le garder tel quel
        if (cleaned.startsWith("+")) {
            return cleaned;
        }

        // Si le numéro commence par 00, remplacer par +
        if (cleaned.startsWith("00")) {
            return "+" + cleaned.substring(2);
        }

        // Pour les numéros maliens, ajouter le code pays +223
        if (cleaned.length() == 8 && cleaned.matches("^[67]\\d{7}$")) {
            return "+223" + cleaned;
        }

        // Si le numéro commence déjà par 223, ajouter juste le +
        if (cleaned.startsWith("223") && cleaned.length() == 11) {
            return "+" + cleaned;
        }

        // Par défaut, ajouter le code pays malien
        if (cleaned.length() == 8) {
            return "+223" + cleaned;
        }

        // Si aucun format reconnu, essayer de renvoyer tel quel avec +
        if (!cleaned.startsWith("+")) {
            return "+" + cleaned;
        }

        return cleaned;
    }

    /**
     * Valide un numéro de téléphone
     */
    public boolean isValidPhoneNumber(String phoneNumber) {
        try {
            String formatted = formatPhoneNumber(phoneNumber);
            return formatted.matches("^\\+\\d{10,15}$");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Génère un code de vérification aléatoire
     */
    public String generateVerificationCode() {
        return String.format("%06d", (int) (Math.random() * 1000000));
    }
}