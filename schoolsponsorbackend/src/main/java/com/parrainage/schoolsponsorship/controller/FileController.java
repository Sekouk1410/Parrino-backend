package com.parrainage.schoolsponsorship.controller;

import com.parrainage.schoolsponsorship.dto.response.ApiResponse;
import com.parrainage.schoolsponsorship.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Contrôleur pour la gestion des fichiers
 */
@RestController
@RequestMapping("/files")
@Tag(name = "Fichiers", description = "Endpoints pour la gestion des fichiers (upload, download, suppression)")
public class FileController {

    private static final Logger logger = LoggerFactory.getLogger(FileController.class);

    @Autowired
    private FileStorageService fileStorageService;

    @Operation(
        summary = "Upload photo de profil",
        description = "Télécharge une photo de profil utilisateur"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Photo uploadée avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Fichier invalide"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Non authentifié"
        )
    })
    @PostMapping("/upload/profile-picture")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<UploadResponse>> uploadProfilePicture(
            @Parameter(description = "Fichier image de profil", required = true)
            @RequestParam("file") MultipartFile file) {
        
        String fileName = fileStorageService.storeProfilePicture(file);
        String fileUrl = fileStorageService.getFileUrl(fileName);
        
        UploadResponse response = new UploadResponse(fileName, fileUrl, file.getSize());
        return ResponseEntity.ok(ApiResponse.success("Photo de profil uploadée avec succès", response));
    }

    @Operation(
        summary = "Upload photo d'enfant",
        description = "Télécharge une photo d'enfant parrainé"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Photo uploadée avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Fichier invalide"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit"
        )
    })
    @PostMapping("/upload/child-photo")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('SCHOOL') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UploadResponse>> uploadChildPhoto(
            @Parameter(description = "Fichier image de l'enfant", required = true)
            @RequestParam("file") MultipartFile file) {
        
        String fileName = fileStorageService.storeChildPhoto(file);
        String fileUrl = fileStorageService.getFileUrl(fileName);
        
        UploadResponse response = new UploadResponse(fileName, fileUrl, file.getSize());
        return ResponseEntity.ok(ApiResponse.success("Photo d'enfant uploadée avec succès", response));
    }

    @Operation(
        summary = "Upload logo d'école",
        description = "Télécharge le logo d'une école"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Logo uploadé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Fichier invalide"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - École ou Admin requis"
        )
    })
    @PostMapping("/upload/school-logo")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('SCHOOL') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UploadResponse>> uploadSchoolLogo(
            @Parameter(description = "Fichier image du logo", required = true)
            @RequestParam("file") MultipartFile file) {
        
        String fileName = fileStorageService.storeSchoolLogo(file);
        String fileUrl = fileStorageService.getFileUrl(fileName);
        
        UploadResponse response = new UploadResponse(fileName, fileUrl, file.getSize());
        return ResponseEntity.ok(ApiResponse.success("Logo d'école uploadé avec succès", response));
    }

    @Operation(
        summary = "Upload document de dépense",
        description = "Télécharge un justificatif de dépense (reçu, facture, etc.)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Document uploadé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Fichier invalide"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit"
        )
    })
    @PostMapping("/upload/expense-document")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('SCHOOL') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UploadResponse>> uploadExpenseDocument(
            @Parameter(description = "Fichier justificatif de dépense", required = true)
            @RequestParam("file") MultipartFile file) {
        
        String fileName = fileStorageService.storeExpenseDocument(file);
        String fileUrl = fileStorageService.getFileUrl(fileName);
        
        UploadResponse response = new UploadResponse(fileName, fileUrl, file.getSize());
        return ResponseEntity.ok(ApiResponse.success("Document de dépense uploadé avec succès", response));
    }

    @Operation(
        summary = "Upload certificat",
        description = "Télécharge un certificat ou document officiel"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Certificat uploadé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Fichier invalide"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit"
        )
    })
    @PostMapping("/upload/certificate")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('SCHOOL') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UploadResponse>> uploadCertificate(
            @Parameter(description = "Fichier certificat", required = true)
            @RequestParam("file") MultipartFile file) {
        
        String fileName = fileStorageService.storeCertificate(file);
        String fileUrl = fileStorageService.getFileUrl(fileName);
        
        UploadResponse response = new UploadResponse(fileName, fileUrl, file.getSize());
        return ResponseEntity.ok(ApiResponse.success("Certificat uploadé avec succès", response));
    }

    @Operation(
        summary = "Upload rapport PDF",
        description = "Télécharge un rapport au format PDF"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Rapport uploadé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Fichier invalide - PDF requis"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit"
        )
    })
    @PostMapping("/upload/report")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('SCHOOL') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UploadResponse>> uploadReport(
            @Parameter(description = "Fichier rapport PDF", required = true)
            @RequestParam("file") MultipartFile file) {
        
        String fileName = fileStorageService.storeReport(file);
        String fileUrl = fileStorageService.getFileUrl(fileName);
        
        UploadResponse response = new UploadResponse(fileName, fileUrl, file.getSize());
        return ResponseEntity.ok(ApiResponse.success("Rapport uploadé avec succès", response));
    }

    @Operation(
        summary = "Télécharger/Voir un fichier",
        description = "Télécharge ou affiche un fichier uploadé"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Fichier trouvé",
            content = @Content(mediaType = "application/octet-stream")
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Fichier non trouvé"
        )
    })
    @GetMapping("/view/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(
            @Parameter(description = "Nom du fichier", required = true)
            @PathVariable String fileName,
            HttpServletRequest request) {
        
        // Charger le fichier en tant que Resource
        Resource resource = fileStorageService.loadFileAsResource(fileName);

        // Déterminer le type de contenu du fichier
        String contentType = null;
        try {
            contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
        } catch (IOException ex) {
            logger.info("Impossible de déterminer le type de fichier.");
        }

        // Fallback au type de contenu par défaut si le type ne peut pas être déterminé
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @Operation(
        summary = "Supprimer un fichier (Admin)",
        description = "Supprime un fichier du système (accès admin uniquement)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Fichier supprimé avec succès"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Fichier non trouvé"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403", 
            description = "Accès interdit - Admin requis"
        )
    })
    @DeleteMapping("/{fileName:.+}")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteFile(
            @Parameter(description = "Nom du fichier à supprimer", required = true)
            @PathVariable String fileName) {
        
        boolean deleted = fileStorageService.deleteFile(fileName);
        
        if (deleted) {
            return ResponseEntity.ok(ApiResponse.success("Fichier supprimé avec succès"));
        } else {
            return ResponseEntity.ok(ApiResponse.error("Erreur lors de la suppression du fichier"));
        }
    }

    @Operation(
        summary = "Informations d'un fichier",
        description = "Récupère les informations d'un fichier (taille, type, etc.)"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Informations récupérées"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Fichier non trouvé"
        )
    })
    @GetMapping("/info/{fileName:.+}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<FileStorageService.FileInfo>> getFileInfo(
            @Parameter(description = "Nom du fichier", required = true)
            @PathVariable String fileName) {
        
        FileStorageService.FileInfo fileInfo = fileStorageService.getFileInfo(fileName);
        
        if (fileInfo != null) {
            return ResponseEntity.ok(ApiResponse.success("Informations du fichier", fileInfo));
        } else {
            return ResponseEntity.ok(ApiResponse.error("Fichier non trouvé"));
        }
    }

    /**
     * Classe de réponse pour les uploads de fichiers
     */
    public static class UploadResponse {
        private final String fileName;
        private final String fileUrl;
        private final long fileSize;

        public UploadResponse(String fileName, String fileUrl, long fileSize) {
            this.fileName = fileName;
            this.fileUrl = fileUrl;
            this.fileSize = fileSize;
        }

        public String getFileName() { return fileName; }
        public String getFileUrl() { return fileUrl; }
        public long getFileSize() { return fileSize; }
        
        public String getFormattedSize() {
            if (fileSize < 1024) return fileSize + " B";
            if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
            return String.format("%.1f MB", fileSize / (1024.0 * 1024.0));
        }
    }
}