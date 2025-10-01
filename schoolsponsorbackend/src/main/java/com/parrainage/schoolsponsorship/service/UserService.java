package com.parrainage.schoolsponsorship.service;

import com.parrainage.schoolsponsorship.dto.response.ApiResponse;
import com.parrainage.schoolsponsorship.exception.BadRequestException;
import com.parrainage.schoolsponsorship.exception.ResourceNotFoundException;
import com.parrainage.schoolsponsorship.model.entity.User;
import com.parrainage.schoolsponsorship.model.enums.UserRole;
import com.parrainage.schoolsponsorship.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des utilisateurs
 */
@Service
@Transactional
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Autowired
    private NotificationService notificationService;

    /**
     * Récupère un utilisateur par son ID
     */
    public User getUserById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID: " + id));
    }

    /**
     * Récupère un utilisateur par son nom d'utilisateur
     */
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec le nom: " + username));
    }

    /**
     * Récupère un utilisateur par son email
     */
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'email: " + email));
    }

    /**
     * Récupère tous les utilisateurs avec pagination et filtres
     */
    public Page<User> getAllUsers(UserRole role, Boolean isActive, Boolean isEmailVerified, 
                                 String search, Pageable pageable) {
        return userRepository.findUsersWithFilters(role, isActive, isEmailVerified, search, pageable);
    }

    /**
     * Récupère les utilisateurs par rôle
     */
    public List<User> getUsersByRole(UserRole role) {
        return userRepository.findByRole(role);
    }

    /**
     * Récupère les utilisateurs actifs par rôle
     */
    public List<User> getActiveUsersByRole(UserRole role) {
        return userRepository.findActiveUsersByRole(role);
    }

    /**
     * Met à jour le profil d'un utilisateur
     */
    public User updateUserProfile(Long userId, User updatedUserData) {
        User existingUser = getUserById(userId);

        // Vérifier si l'email est déjà utilisé par un autre utilisateur
        if (!existingUser.getEmail().equals(updatedUserData.getEmail())) {
            Optional<User> emailExists = userRepository.findByEmail(updatedUserData.getEmail());
            if (emailExists.isPresent() && !emailExists.get().getId().equals(userId)) {
                throw new BadRequestException("Cette adresse email est déjà utilisée par un autre utilisateur");
            }
            // Si l'email change, marquer comme non vérifié
            existingUser.setIsEmailVerified(false);
            existingUser.setEmailVerificationToken(java.util.UUID.randomUUID().toString());
        }

        // Vérifier si le nom d'utilisateur est déjà utilisé par un autre utilisateur
        if (!existingUser.getUsername().equals(updatedUserData.getUsername())) {
            Optional<User> usernameExists = userRepository.findByUsername(updatedUserData.getUsername());
            if (usernameExists.isPresent() && !usernameExists.get().getId().equals(userId)) {
                throw new BadRequestException("Ce nom d'utilisateur est déjà utilisé par un autre utilisateur");
            }
        }

        // Mettre à jour les champs autorisés
        existingUser.setFirstName(updatedUserData.getFirstName());
        existingUser.setLastName(updatedUserData.getLastName());
        existingUser.setEmail(updatedUserData.getEmail());
        existingUser.setUsername(updatedUserData.getUsername());
        existingUser.setPhoneNumber(updatedUserData.getPhoneNumber());
        existingUser.setAddress(updatedUserData.getAddress());
        existingUser.setProfilePictureUrl(updatedUserData.getProfilePictureUrl());

        User savedUser = userRepository.save(existingUser);

        // Si l'email a changé, envoyer un nouvel email de vérification
        if (!existingUser.getIsEmailVerified()) {
            try {
                emailService.sendVerificationEmail(savedUser);
            } catch (Exception e) {
                logger.error("Erreur lors de l'envoi de l'email de vérification: {}", e.getMessage());
            }
        }

        logger.info("Profil mis à jour pour l'utilisateur: {}", existingUser.getUsername());
        return savedUser;
    }

    /**
     * Active ou désactive un utilisateur (admin uniquement)
     */
    public ApiResponse<String> toggleUserStatus(Long userId, Boolean isActive) {
        User user = getUserById(userId);
        user.setIsActive(isActive);
        userRepository.save(user);

        String status = isActive ? "activé" : "désactivé";
        logger.info("Utilisateur {} {}", user.getUsername(), status);
        
        return ApiResponse.success("Utilisateur " + status + " avec succès");
    }

    /**
     * Supprime un utilisateur (soft delete)
     */
    public ApiResponse<String> deleteUser(Long userId) {
        User user = getUserById(userId);
        user.setIsDeleted(true);
        user.setIsActive(false);
        userRepository.save(user);

        logger.info("Utilisateur supprimé (soft delete): {}", user.getUsername());
        return ApiResponse.success("Utilisateur supprimé avec succès");
    }

    /**
     * Réinitialise le mot de passe d'un utilisateur (admin uniquement)
     */
    public ApiResponse<String> resetUserPassword(Long userId, String newPassword) {
        User user = getUserById(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setFailedLoginAttempts(0);
        user.setAccountLockedUntil(null);
        userRepository.save(user);

        // Notifier l'utilisateur du changement
        try {
            notificationService.createPasswordResetNotification(user);
        } catch (Exception e) {
            logger.error("Erreur lors de la création de la notification de réinitialisation: {}", e.getMessage());
        }

        logger.info("Mot de passe réinitialisé pour l'utilisateur: {}", user.getUsername());
        return ApiResponse.success("Mot de passe réinitialisé avec succès");
    }

    /**
     * Verrouille un compte utilisateur
     */
    public ApiResponse<String> lockUserAccount(Long userId, int hours) {
        User user = getUserById(userId);
        user.setAccountLockedUntil(LocalDateTime.now().plusHours(hours));
        userRepository.save(user);

        logger.info("Compte verrouillé pour {} heures pour l'utilisateur: {}", hours, user.getUsername());
        return ApiResponse.success("Compte verrouillé pour " + hours + " heures");
    }

    /**
     * Déverrouille un compte utilisateur
     */
    public ApiResponse<String> unlockUserAccount(Long userId) {
        User user = getUserById(userId);
        user.setAccountLockedUntil(null);
        user.setFailedLoginAttempts(0);
        userRepository.save(user);

        logger.info("Compte déverrouillé pour l'utilisateur: {}", user.getUsername());
        return ApiResponse.success("Compte déverrouillé avec succès");
    }

    /**
     * Vérifie si un nom d'utilisateur est disponible
     */
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    /**
     * Vérifie si un email est disponible
     */
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }

    /**
     * Obtient les statistiques des utilisateurs
     */
    public UserStatistics getUserStatistics() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countActiveUsersByRole(null);
        long sponsors = userRepository.countActiveUsersByRole(UserRole.SPONSOR);
        long schools = userRepository.countActiveUsersByRole(UserRole.SCHOOL);
        long parents = userRepository.countActiveUsersByRole(UserRole.PARENT);
        long admins = userRepository.countActiveUsersByRole(UserRole.ADMIN);

        return new UserStatistics(totalUsers, activeUsers, sponsors, schools, parents, admins);
    }

    /**
     * Recherche des utilisateurs par terme de recherche
     */
    public Page<User> searchUsers(String searchTerm, Pageable pageable) {
        return userRepository.findUsersWithFilters(null, null, null, searchTerm, pageable);
    }

    /**
     * Obtient les utilisateurs inactifs depuis une certaine date
     */
    public List<User> getInactiveUsersSince(LocalDateTime date) {
        return userRepository.findUsersInactiveSince(date);
    }

    /**
     * Obtient les utilisateurs avec des comptes verrouillés
     */
    public List<User> getLockedUsers() {
        return userRepository.findLockedUsers();
    }

    /**
     * Obtient les utilisateurs non vérifiés depuis plus de X jours
     */
    public List<User> getUnverifiedUsersOlderThan(int days) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
        return userRepository.findUnverifiedUsersOlderThan(cutoffDate);
    }

    /**
     * Met à jour l'URL de la photo de profil
     */
    public User updateProfilePicture(Long userId, String profilePictureUrl) {
        User user = getUserById(userId);
        user.setProfilePictureUrl(profilePictureUrl);
        return userRepository.save(user);
    }

    /**
     * Classe interne pour les statistiques des utilisateurs
     */
    public static class UserStatistics {
        private final long totalUsers;
        private final long activeUsers;
        private final long sponsors;
        private final long schools;
        private final long parents;
        private final long admins;

        public UserStatistics(long totalUsers, long activeUsers, long sponsors, 
                            long schools, long parents, long admins) {
            this.totalUsers = totalUsers;
            this.activeUsers = activeUsers;
            this.sponsors = sponsors;
            this.schools = schools;
            this.parents = parents;
            this.admins = admins;
        }

        // Getters
        public long getTotalUsers() { return totalUsers; }
        public long getActiveUsers() { return activeUsers; }
        public long getSponsors() { return sponsors; }
        public long getSchools() { return schools; }
        public long getParents() { return parents; }
        public long getAdmins() { return admins; }
    }
}