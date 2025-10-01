package com.parrainage.schoolsponsorship.service;

import com.parrainage.schoolsponsorship.dto.request.LoginRequest;
import com.parrainage.schoolsponsorship.dto.request.SignupRequest;
import com.parrainage.schoolsponsorship.dto.response.ApiResponse;
import com.parrainage.schoolsponsorship.dto.response.JwtResponse;
import com.parrainage.schoolsponsorship.exception.BadRequestException;
import com.parrainage.schoolsponsorship.exception.ResourceNotFoundException;
import com.parrainage.schoolsponsorship.model.entity.User;
import com.parrainage.schoolsponsorship.model.enums.UserRole;
import com.parrainage.schoolsponsorship.repository.UserRepository;
import com.parrainage.schoolsponsorship.security.JwtUtils;
import com.parrainage.schoolsponsorship.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service pour l'authentification et l'autorisation
 */
@Service
@Transactional
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_TIME_DURATION = 24; // heures

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private EmailService emailService;

    @Autowired
    private NotificationService notificationService;

    /**
     * Authentifie un utilisateur et génère un token JWT
     */
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        try {
            // Vérifier si l'utilisateur existe
            User user = userRepository.findByUsernameOrEmail(
                loginRequest.getUsernameOrEmail(), 
                loginRequest.getUsernameOrEmail()
            ).orElseThrow(() -> new BadCredentialsException("Nom d'utilisateur ou mot de passe invalide"));

            // Vérifier si le compte est verrouillé
            if (user.isAccountLocked()) {
                throw new LockedException("Compte verrouillé. Réessayez plus tard ou contactez l'administrateur.");
            }

            // Vérifier si le compte est actif
            if (!user.getIsActive()) {
                throw new DisabledException("Compte désactivé. Contactez l'administrateur.");
            }

            // Authentifier l'utilisateur
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsernameOrEmail(),
                    loginRequest.getPassword()
                )
            );

            // Réinitialiser les tentatives de connexion échouées
            resetFailedLoginAttempts(user);

            // Mettre à jour la dernière connexion
            userRepository.updateLastLogin(user.getId());

            // Générer les tokens
            String jwt = jwtUtils.generateJwtToken(authentication);
            String refreshToken = jwtUtils.generateRefreshToken(authentication);

            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            List<String> authorities = userPrincipal.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

            logger.info("Utilisateur {} connecté avec succès", user.getUsername());

            return new JwtResponse(jwt, refreshToken, userPrincipal.getId(),
                userPrincipal.getUsername(), userPrincipal.getEmail(),
                userPrincipal.getFirstName(), userPrincipal.getLastName(),
                userPrincipal.getRole(), authorities);

        } catch (BadCredentialsException e) {
            // Incrémenter les tentatives de connexion échouées
            User user = userRepository.findByUsernameOrEmail(
                loginRequest.getUsernameOrEmail(), 
                loginRequest.getUsernameOrEmail()
            ).orElse(null);
            
            if (user != null) {
                handleFailedLogin(user);
            }
            
            logger.warn("Tentative de connexion échouée pour: {}", loginRequest.getUsernameOrEmail());
            throw new BadCredentialsException("Nom d'utilisateur ou mot de passe invalide");
        }
    }

    /**
     * Inscrit un nouvel utilisateur
     */
    public ApiResponse<String> registerUser(SignupRequest signUpRequest) {
        // Vérifier si le nom d'utilisateur existe déjà
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            throw new BadRequestException("Ce nom d'utilisateur est déjà utilisé!");
        }

        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            throw new BadRequestException("Cette adresse email est déjà utilisée!");
        }

        // Créer le nouveau compte utilisateur
        User user = new User(
            signUpRequest.getUsername(),
            signUpRequest.getEmail(),
            passwordEncoder.encode(signUpRequest.getPassword()),
            signUpRequest.getFirstName(),
            signUpRequest.getLastName(),
            signUpRequest.getRole()
        );

        user.setPhoneNumber(signUpRequest.getPhoneNumber());
        user.setAddress(signUpRequest.getAddress());
        user.setEmailVerificationToken(UUID.randomUUID().toString());

        User savedUser = userRepository.save(user);

        // Envoyer un email de vérification
        try {
            emailService.sendVerificationEmail(user);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de l'email de vérification pour {}: {}", 
                user.getEmail(), e.getMessage());
        }

        // Créer une notification de bienvenue
        notificationService.createWelcomeNotification(savedUser);

        logger.info("Nouvel utilisateur inscrit: {} ({})", user.getUsername(), user.getEmail());
        
        return ApiResponse.success("Utilisateur inscrit avec succès! Vérifiez votre email pour activer votre compte.");
    }

    /**
     * Vérifie l'adresse email d'un utilisateur
     */
    public ApiResponse<String> verifyEmail(String token) {
        User user = userRepository.findByEmailVerificationToken(token)
            .orElseThrow(() -> new BadRequestException("Token de vérification invalide"));

        user.setIsEmailVerified(true);
        user.setEmailVerificationToken(null);
        userRepository.save(user);

        logger.info("Email vérifié pour l'utilisateur: {}", user.getUsername());
        
        return ApiResponse.success("Email vérifié avec succès! Vous pouvez maintenant vous connecter.");
    }

    /**
     * Envoie un email de réinitialisation de mot de passe
     */
    public ApiResponse<String> forgotPassword(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Aucun utilisateur trouvé avec cette adresse email"));

        String resetToken = UUID.randomUUID().toString();
        user.setPasswordResetToken(resetToken);
        user.setPasswordResetExpires(LocalDateTime.now().plusHours(24));
        userRepository.save(user);

        try {
            emailService.sendPasswordResetEmail(user, resetToken);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de l'email de réinitialisation pour {}: {}", 
                email, e.getMessage());
            throw new BadRequestException("Erreur lors de l'envoi de l'email de réinitialisation");
        }

        logger.info("Email de réinitialisation envoyé à: {}", email);
        
        return ApiResponse.success("Email de réinitialisation envoyé avec succès!");
    }

    /**
     * Réinitialise le mot de passe avec un token
     */
    public ApiResponse<String> resetPassword(String token, String newPassword) {
        User user = userRepository.findByPasswordResetToken(token)
            .orElseThrow(() -> new BadRequestException("Token de réinitialisation invalide ou expiré"));

        if (user.getPasswordResetExpires().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Token de réinitialisation expiré");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordResetExpires(null);
        user.setFailedLoginAttempts(0);
        user.setAccountLockedUntil(null);
        userRepository.save(user);

        logger.info("Mot de passe réinitialisé pour l'utilisateur: {}", user.getUsername());
        
        return ApiResponse.success("Mot de passe réinitialisé avec succès!");
    }

    /**
     * Rafraîchit le token JWT
     */
    public JwtResponse refreshToken(String refreshToken) {
        if (!jwtUtils.validateJwtToken(refreshToken)) {
            throw new BadRequestException("Token de rafraîchissement invalide");
        }

        if (!jwtUtils.isRefreshToken(refreshToken)) {
            throw new BadRequestException("Token fourni n'est pas un token de rafraîchissement");
        }

        String username = jwtUtils.getUserNameFromJwtToken(refreshToken);
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

        if (!user.getIsActive()) {
            throw new BadRequestException("Compte utilisateur désactivé");
        }

        String newAccessToken = jwtUtils.generateTokenFromUsername(
            user.getUsername(), user.getId(), user.getRole().name(), user.getEmail()
        );

        return new JwtResponse(newAccessToken, refreshToken, user.getId(),
            user.getUsername(), user.getEmail(), user.getFirstName(), 
            user.getLastName(), user.getRole(), 
            List.of("ROLE_" + user.getRole().name()));
    }

    /**
     * Gère les tentatives de connexion échouées
     */
    private void handleFailedLogin(User user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);

        if (attempts >= MAX_FAILED_ATTEMPTS) {
            user.setAccountLockedUntil(LocalDateTime.now().plusHours(LOCK_TIME_DURATION));
            logger.warn("Compte verrouillé pour l'utilisateur: {} après {} tentatives échouées", 
                user.getUsername(), attempts);
        }

        userRepository.save(user);
    }

    /**
     * Remet à zéro les tentatives de connexion échouées
     */
    private void resetFailedLoginAttempts(User user) {
        if (user.getFailedLoginAttempts() > 0) {
            user.setFailedLoginAttempts(0);
            user.setAccountLockedUntil(null);
            userRepository.save(user);
        }
    }

    /**
     * Change le mot de passe d'un utilisateur
     */
    public ApiResponse<String> changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BadRequestException("Mot de passe actuel incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        logger.info("Mot de passe changé pour l'utilisateur: {}", user.getUsername());
        
        return ApiResponse.success("Mot de passe changé avec succès!");
    }

    /**
     * Déconnecte un utilisateur (invalidation côté client)
     */
    public ApiResponse<String> logout() {
        // Dans une implémentation complète, on pourrait maintenir une liste noire des tokens
        // Pour le moment, la déconnexion se fait côté client en supprimant le token
        return ApiResponse.success("Déconnexion réussie!");
    }
}