package com.parrainage.schoolsponsorship.controller;

import com.parrainage.schoolsponsorship.dto.request.LoginRequest;
import com.parrainage.schoolsponsorship.dto.request.SignupRequest;
import com.parrainage.schoolsponsorship.dto.response.ApiResponse;
import com.parrainage.schoolsponsorship.dto.response.JwtResponse;
import com.parrainage.schoolsponsorship.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Contrôleur pour l'authentification et l'autorisation
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "Authentification", description = "Endpoints pour l'authentification et la gestion des comptes utilisateurs")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Operation(
        summary = "Connexion utilisateur",
        description = "Authentifie un utilisateur avec ses identifiants et retourne un token JWT"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Connexion réussie",
            content = @Content(schema = @Schema(implementation = JwtResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Identifiants invalides"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "423", 
            description = "Compte verrouillé"
        )
    })
    @PostMapping("/login")
    public ResponseEntity<JwtResponse> authenticateUser(
            @Parameter(description = "Données de connexion de l'utilisateur", required = true)
            @Valid @RequestBody LoginRequest loginRequest) {
        
        JwtResponse jwtResponse = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(jwtResponse);
    }

    @Operation(
        summary = "Inscription utilisateur",
        description = "Crée un nouveau compte utilisateur dans le système"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201", 
            description = "Compte créé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Données invalides ou utilisateur déjà existant"
        )
    })
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<String>> registerUser(
            @Parameter(description = "Données d'inscription de l'utilisateur", required = true)
            @Valid @RequestBody SignupRequest signUpRequest) {
        
        ApiResponse<String> response = authService.registerUser(signUpRequest);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Vérification email",
        description = "Vérifie l'adresse email d'un utilisateur avec le token reçu par email"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Email vérifié avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Token de vérification invalide ou expiré"
        )
    })
    @GetMapping("/verify-email")
    public ResponseEntity<ApiResponse<String>> verifyEmail(
            @Parameter(description = "Token de vérification email", required = true)
            @RequestParam String token) {
        
        ApiResponse<String> response = authService.verifyEmail(token);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Mot de passe oublié",
        description = "Envoie un email de réinitialisation de mot de passe à l'utilisateur"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Email de réinitialisation envoyé"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Adresse email non trouvée"
        )
    })
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>> forgotPassword(
            @Parameter(description = "Adresse email de l'utilisateur", required = true)
            @RequestParam String email) {
        
        ApiResponse<String> response = authService.forgotPassword(email);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Réinitialisation mot de passe",
        description = "Réinitialise le mot de passe avec le token reçu par email"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Mot de passe réinitialisé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Token invalide ou expiré"
        )
    })
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(
            @Parameter(description = "Token de réinitialisation", required = true)
            @RequestParam String token,
            @Parameter(description = "Nouveau mot de passe", required = true)
            @RequestParam String newPassword) {
        
        ApiResponse<String> response = authService.resetPassword(token, newPassword);
        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Rafraîchir token",
        description = "Génère un nouveau token d'accès à partir du token de rafraîchissement"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Token rafraîchi avec succès",
            content = @Content(schema = @Schema(implementation = JwtResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Token de rafraîchissement invalide"
        )
    })
    @PostMapping("/refresh-token")
    public ResponseEntity<JwtResponse> refreshToken(
            @Parameter(description = "Token de rafraîchissement", required = true)
            @RequestParam String refreshToken) {
        
        JwtResponse jwtResponse = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(jwtResponse);
    }

    @Operation(
        summary = "Déconnexion",
        description = "Déconnecte l'utilisateur actuel (invalidation côté client)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Déconnexion réussie"
        )
    })
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout() {
        ApiResponse<String> response = authService.logout();
        return ResponseEntity.ok(response);
    }
}