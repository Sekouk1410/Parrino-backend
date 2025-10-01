package com.parrainage.schoolsponsorship.controller;

import com.parrainage.schoolsponsorship.dto.response.ApiResponse;
import com.parrainage.schoolsponsorship.model.entity.User;
import com.parrainage.schoolsponsorship.model.enums.UserRole;
import com.parrainage.schoolsponsorship.security.UserPrincipal;
import com.parrainage.schoolsponsorship.service.AuthService;
import com.parrainage.schoolsponsorship.service.UserService;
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

import java.util.List;

/**
 * Contrôleur pour la gestion des utilisateurs
 */
@RestController
@RequestMapping("/users")
@Tag(name = "Utilisateurs", description = "Endpoints pour la gestion des utilisateurs")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    @Operation(
        summary = "Profil utilisateur actuel",
        description = "Récupère les informations du profil de l'utilisateur connecté"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Profil récupéré avec succès",
            content = @Content(schema = @Schema(implementation = User.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Non authentifié"
        )
    })
    @GetMapping("/profile")
    public ResponseEntity<User> getCurrentUserProfile(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser) {
        
        User user = userService.getUserById(currentUser.getId());
        return ResponseEntity.ok(user);
    }

    @Operation(
        summary = "Mettre à jour le profil",
        description = "Met à jour les informations du profil de l'utilisateur connecté"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Profil mis à jour avec succès",
            content = @Content(schema = @Schema(implementation = User.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Données invalides"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Non authentifié"
        )
    })
    @PutMapping("/profile")
    public ResponseEntity<User> updateCurrentUserProfile(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser,
            @Parameter(description = "Nouvelles données du profil", required = true)
            @Valid @RequestBody User updatedUser) {
        
        User user = userService.updateUserProfile(currentUser.getId(), updatedUser);
        return ResponseEntity.ok(user);
    }

    @Operation(
        summary = "Changer le mot de passe",
        description = "Permet à l'utilisateur de changer son mot de passe"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Mot de passe changé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Mot de passe actuel incorrect"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Non authentifié"
        )
    })
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal currentUser,
            @Parameter(description = "Mot de passe actuel", required = true)
            @RequestParam String currentPassword,
            @Parameter(description = "Nouveau mot de passe", required = true)
            @RequestParam String newPassword) {
        
        ApiResponse<String> response = authService.changePassword(
            currentUser.getId(), currentPassword, newPassword);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Liste des utilisateurs (Admin)",
        description = "Récupère la liste paginée des utilisateurs avec filtres (accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Liste récupérée avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<User>> getAllUsers(
            @Parameter(description = "Filtrer par rôle")
            @RequestParam(required = false) UserRole role,
            @Parameter(description = "Filtrer par statut actif")
            @RequestParam(required = false) Boolean isActive,
            @Parameter(description = "Filtrer par email vérifié")
            @RequestParam(required = false) Boolean isEmailVerified,
            @Parameter(description = "Terme de recherche")
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<User> users = userService.getAllUsers(role, isActive, isEmailVerified, search, pageable);
        return ResponseEntity.ok(users);
    }

    @Operation(
        summary = "Détails d'un utilisateur (Admin)",
        description = "Récupère les détails d'un utilisateur spécifique (accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Utilisateur trouvé",
            content = @Content(schema = @Schema(implementation = User.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Utilisateur non trouvé"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> getUserById(
            @Parameter(description = "ID de l'utilisateur", required = true)
            @PathVariable Long id) {
        
        User user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @Operation(
        summary = "Activer/Désactiver utilisateur (Admin)",
        description = "Active ou désactive un compte utilisateur (accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Statut modifié avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Utilisateur non trouvé"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> toggleUserStatus(
            @Parameter(description = "ID de l'utilisateur", required = true)
            @PathVariable Long id,
            @Parameter(description = "Nouveau statut (true = actif, false = inactif)", required = true)
            @RequestParam Boolean isActive) {
        
        ApiResponse<String> response = userService.toggleUserStatus(id, isActive);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Supprimer utilisateur (Admin)",
        description = "Supprime un utilisateur du système (soft delete - accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Utilisateur supprimé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Utilisateur non trouvé"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteUser(
            @Parameter(description = "ID de l'utilisateur", required = true)
            @PathVariable Long id) {
        
        ApiResponse<String> response = userService.deleteUser(id);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Réinitialiser mot de passe (Admin)",
        description = "Réinitialise le mot de passe d'un utilisateur (accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Mot de passe réinitialisé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Utilisateur non trouvé"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @PostMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> resetUserPassword(
            @Parameter(description = "ID de l'utilisateur", required = true)
            @PathVariable Long id,
            @Parameter(description = "Nouveau mot de passe", required = true)
            @RequestParam String newPassword) {
        
        ApiResponse<String> response = userService.resetUserPassword(id, newPassword);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Verrouiller compte (Admin)",
        description = "Verrouille temporairement un compte utilisateur (accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Compte verrouillé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Utilisateur non trouvé"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @PostMapping("/{id}/lock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> lockUserAccount(
            @Parameter(description = "ID de l'utilisateur", required = true)
            @PathVariable Long id,
            @Parameter(description = "Durée de verrouillage en heures", required = true)
            @RequestParam(defaultValue = "24") int hours) {
        
        ApiResponse<String> response = userService.lockUserAccount(id, hours);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Déverrouiller compte (Admin)",
        description = "Déverrouille un compte utilisateur (accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Compte déverrouillé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Utilisateur non trouvé"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @PostMapping("/{id}/unlock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> unlockUserAccount(
            @Parameter(description = "ID de l'utilisateur", required = true)
            @PathVariable Long id) {
        
        ApiResponse<String> response = userService.unlockUserAccount(id);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Statistiques utilisateurs (Admin)",
        description = "Récupère les statistiques globales des utilisateurs (accès admin uniquement)"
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
    public ResponseEntity<UserService.UserStatistics> getUserStatistics() {
        UserService.UserStatistics stats = userService.getUserStatistics();
        return ResponseEntity.ok(stats);
    }

    @Operation(
        summary = "Rechercher utilisateurs",
        description = "Recherche des utilisateurs par terme de recherche"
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
    public ResponseEntity<Page<User>> searchUsers(
            @Parameter(description = "Terme de recherche", required = true)
            @RequestParam String searchTerm,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<User> users = userService.searchUsers(searchTerm, pageable);
        return ResponseEntity.ok(users);
    }

    @Operation(
        summary = "Vérifier disponibilité nom d'utilisateur",
        description = "Vérifie si un nom d'utilisateur est disponible"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Disponibilité vérifiée"
        )
    })
    @GetMapping("/check-username")
    public ResponseEntity<ApiResponse<Boolean>> checkUsernameAvailability(
            @Parameter(description = "Nom d'utilisateur à vérifier", required = true)
            @RequestParam String username) {
        
        boolean available = userService.isUsernameAvailable(username);
        ApiResponse<Boolean> response = ApiResponse.success(
            available ? "Nom d'utilisateur disponible" : "Nom d'utilisateur déjà utilisé", 
            available
        );
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Vérifier disponibilité email",
        description = "Vérifie si une adresse email est disponible"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Disponibilité vérifiée"
        )
    })
    @GetMapping("/check-email")
    public ResponseEntity<ApiResponse<Boolean>> checkEmailAvailability(
            @Parameter(description = "Adresse email à vérifier", required = true)
            @RequestParam String email) {
        
        boolean available = userService.isEmailAvailable(email);
        ApiResponse<Boolean> response = ApiResponse.success(
            available ? "Adresse email disponible" : "Adresse email déjà utilisée", 
            available
        );
        return ResponseEntity.ok(response);
    }
}