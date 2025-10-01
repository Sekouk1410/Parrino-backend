package com.parrainage.schoolsponsorship.service;

import com.parrainage.schoolsponsorship.model.entity.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Map;

/**
 * Service pour l'envoi d'emails
 */
@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Autowired(required = false)
    private TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.name}")
    private String appName;

    /**
     * Envoie un email de vérification
     */
    @Async
    public void sendVerificationEmail(User user) {
        try {
            String subject = "Vérification de votre adresse email - " + appName;
            String verificationUrl = "http://localhost:8080/api/v1/auth/verify-email?token=" + user.getEmailVerificationToken();
            
            String htmlContent = buildVerificationEmailContent(user.getFirstName(), verificationUrl);
            
            sendHtmlEmailInternal(user.getEmail(), subject, htmlContent);
            
            logger.info("Email de vérification envoyé à: {}", user.getEmail());
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de l'email de vérification à {}: {}", user.getEmail(), e.getMessage());
            throw new RuntimeException("Erreur lors de l'envoi de l'email de vérification", e);
        }
    }

    /**
     * Envoie un email de réinitialisation de mot de passe
     */
    @Async
    public void sendPasswordResetEmail(User user, String resetToken) {
        try {
            String subject = "Réinitialisation de votre mot de passe - " + appName;
            String resetUrl = "http://localhost:4200/reset-password?token=" + resetToken;
            
            String htmlContent = buildPasswordResetEmailContent(user.getFirstName(), resetUrl);
            
            sendHtmlEmailInternal(user.getEmail(), subject, htmlContent);
            
            logger.info("Email de réinitialisation envoyé à: {}", user.getEmail());
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de l'email de réinitialisation à {}: {}", user.getEmail(), e.getMessage());
            throw new RuntimeException("Erreur lors de l'envoi de l'email de réinitialisation", e);
        }
    }

    /**
     * Envoie un email de bienvenue
     */
    @Async
    public void sendWelcomeEmail(User user) {
        try {
            String subject = "Bienvenue sur " + appName + "!";
            String htmlContent = buildWelcomeEmailContent(user.getFirstName());
            
            sendHtmlEmailInternal(user.getEmail(), subject, htmlContent);
            
            logger.info("Email de bienvenue envoyé à: {}", user.getEmail());
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de l'email de bienvenue à {}: {}", user.getEmail(), e.getMessage());
        }
    }

    /**
     * Envoie un email de notification de paiement
     */
    @Async
    public void sendPaymentNotificationEmail(String toEmail, String sponsorName, String childName, 
                                           String amount, String paymentMethod) {
        try {
            String subject = "Confirmation de paiement - " + appName;
            String htmlContent = buildPaymentNotificationContent(sponsorName, childName, amount, paymentMethod);
            
            sendHtmlEmail(toEmail, subject, htmlContent);
            
            logger.info("Email de notification de paiement envoyé à: {}", toEmail);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de l'email de notification de paiement à {}: {}", toEmail, e.getMessage());
        }
    }

    /**
     * Envoie un email de rapport mensuel
     */
    @Async
    public void sendMonthlyReportEmail(String toEmail, String sponsorName, String childName, 
                                     String reportUrl) {
        try {
            String subject = "Rapport mensuel de " + childName + " - " + appName;
            String htmlContent = buildMonthlyReportContent(sponsorName, childName, reportUrl);
            
            sendHtmlEmail(toEmail, subject, htmlContent);
            
            logger.info("Email de rapport mensuel envoyé à: {}", toEmail);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de l'email de rapport mensuel à {}: {}", toEmail, e.getMessage());
        }
    }

    /**
     * Envoie un email HTML (méthode publique)
     */
    @Async
    public void sendHtmlEmail(String to, String subject, String htmlContent) throws MessagingException {
        sendHtmlEmailInternal(to, subject, htmlContent);
    }

    /**
     * Envoie un email HTML (méthode interne)
     */
    private void sendHtmlEmailInternal(String to, String subject, String htmlContent) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);
        
        mailSender.send(message);
    }

    /**
     * Construit le contenu HTML de l'email de vérification
     */
    private String buildVerificationEmailContent(String firstName, String verificationUrl) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<title>Vérification email</title>" +
                "</head>" +
                "<body style='font-family: Arial, sans-serif; line-height: 1.6; color: #333;'>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px;'>" +
                "<h2 style='color: #2c3e50;'>Vérification de votre adresse email</h2>" +
                "<p>Bonjour " + firstName + ",</p>" +
                "<p>Merci de vous être inscrit sur " + appName + ". Pour activer votre compte, veuillez cliquer sur le lien ci-dessous :</p>" +
                "<div style='text-align: center; margin: 30px 0;'>" +
                "<a href='" + verificationUrl + "' style='background-color: #3498db; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; display: inline-block;'>Vérifier mon email</a>" +
                "</div>" +
                "<p>Si le bouton ne fonctionne pas, copiez et collez ce lien dans votre navigateur :</p>" +
                "<p style='word-break: break-all; color: #3498db;'>" + verificationUrl + "</p>" +
                "<p>Ce lien expire dans 24 heures.</p>" +
                "<p>Si vous n'avez pas créé de compte, ignorez cet email.</p>" +
                "<hr style='border: none; border-top: 1px solid #eee; margin: 30px 0;'>" +
                "<p style='color: #666; font-size: 12px;'>Cet email a été envoyé par " + appName + ".</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }

    /**
     * Construit le contenu HTML de l'email de réinitialisation de mot de passe
     */
    private String buildPasswordResetEmailContent(String firstName, String resetUrl) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<title>Réinitialisation mot de passe</title>" +
                "</head>" +
                "<body style='font-family: Arial, sans-serif; line-height: 1.6; color: #333;'>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px;'>" +
                "<h2 style='color: #e74c3c;'>Réinitialisation de votre mot de passe</h2>" +
                "<p>Bonjour " + firstName + ",</p>" +
                "<p>Vous avez demandé la réinitialisation de votre mot de passe. Cliquez sur le lien ci-dessous pour créer un nouveau mot de passe :</p>" +
                "<div style='text-align: center; margin: 30px 0;'>" +
                "<a href='" + resetUrl + "' style='background-color: #e74c3c; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; display: inline-block;'>Réinitialiser mon mot de passe</a>" +
                "</div>" +
                "<p>Si le bouton ne fonctionne pas, copiez et collez ce lien dans votre navigateur :</p>" +
                "<p style='word-break: break-all; color: #e74c3c;'>" + resetUrl + "</p>" +
                "<p>Ce lien expire dans 24 heures.</p>" +
                "<p>Si vous n'avez pas demandé cette réinitialisation, ignorez cet email. Votre mot de passe restera inchangé.</p>" +
                "<hr style='border: none; border-top: 1px solid #eee; margin: 30px 0;'>" +
                "<p style='color: #666; font-size: 12px;'>Cet email a été envoyé par " + appName + ".</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }

    /**
     * Construit le contenu HTML de l'email de bienvenue
     */
    private String buildWelcomeEmailContent(String firstName) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<title>Bienvenue</title>" +
                "</head>" +
                "<body style='font-family: Arial, sans-serif; line-height: 1.6; color: #333;'>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px;'>" +
                "<h2 style='color: #27ae60;'>Bienvenue sur " + appName + "!</h2>" +
                "<p>Bonjour " + firstName + ",</p>" +
                "<p>Votre compte a été créé avec succès! Vous pouvez maintenant accéder à toutes les fonctionnalités de notre plateforme de parrainage scolaire.</p>" +
                "<p>Avec " + appName + ", vous pouvez :</p>" +
                "<ul>" +
                "<li>Parrainer des enfants en difficulté scolaire</li>" +
                "<li>Suivre l'utilisation de vos contributions</li>" +
                "<li>Recevoir des rapports réguliers sur les progrès</li>" +
                "<li>Communiquer avec les écoles partenaires</li>" +
                "</ul>" +
                "<p>Si vous avez des questions, n'hésitez pas à nous contacter.</p>" +
                "<p>Merci de faire partie de notre communauté!</p>" +
                "<hr style='border: none; border-top: 1px solid #eee; margin: 30px 0;'>" +
                "<p style='color: #666; font-size: 12px;'>Cet email a été envoyé par " + appName + ".</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }

    /**
     * Construit le contenu HTML de l'email de notification de paiement
     */
    private String buildPaymentNotificationContent(String sponsorName, String childName, 
                                                 String amount, String paymentMethod) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<title>Confirmation de paiement</title>" +
                "</head>" +
                "<body style='font-family: Arial, sans-serif; line-height: 1.6; color: #333;'>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px;'>" +
                "<h2 style='color: #27ae60;'>Paiement confirmé</h2>" +
                "<p>Bonjour " + sponsorName + ",</p>" +
                "<p>Votre paiement a été traité avec succès !</p>" +
                "<div style='background-color: #f8f9fa; padding: 20px; border-radius: 5px; margin: 20px 0;'>" +
                "<h3 style='margin-top: 0; color: #2c3e50;'>Détails du paiement</h3>" +
                "<p><strong>Enfant parrainé :</strong> " + childName + "</p>" +
                "<p><strong>Montant :</strong> " + amount + " FCFA</p>" +
                "<p><strong>Méthode de paiement :</strong> " + paymentMethod + "</p>" +
                "<p><strong>Date :</strong> " + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + "</p>" +
                "</div>" +
                "<p>Merci pour votre générosité et votre engagement envers l'éducation!</p>" +
                "<hr style='border: none; border-top: 1px solid #eee; margin: 30px 0;'>" +
                "<p style='color: #666; font-size: 12px;'>Cet email a été envoyé par " + appName + ".</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }

    /**
     * Construit le contenu HTML de l'email de rapport mensuel
     */
    private String buildMonthlyReportContent(String sponsorName, String childName, String reportUrl) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<title>Rapport mensuel</title>" +
                "</head>" +
                "<body style='font-family: Arial, sans-serif; line-height: 1.6; color: #333;'>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px;'>" +
                "<h2 style='color: #3498db;'>Rapport mensuel de " + childName + "</h2>" +
                "<p>Bonjour " + sponsorName + ",</p>" +
                "<p>Le rapport mensuel de " + childName + " es la disponible.</p>" +
                "<p>Ce rapport contient des informations sur :</p>" +
                "<ul>" +
                "<li>Les résultats scolaires</li>" +
                "<li>La présence en classe</li>" +
                "<li>L'utilisation des fonds</li>" +
                "<li>Les activités et projets</li>" +
                "</ul>" +
                "<div style='text-align: center; margin: 30px 0;'>" +
                "<a href='" + reportUrl + "' style='background-color: #3498db; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; display: inline-block;'>Voir le rapport</a>" +
                "</div>" +
                "<p>Merci pour votre soutien continu!</p>" +
                "<hr style='border: none; border-top: 1px solid #eee; margin: 30px 0;'>" +
                "<p style='color: #666; font-size: 12px;'>Cet email a été envoyé par " + appName + ".</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }
}