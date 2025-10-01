package com.parrainage.schoolsponsorship.service;

import com.parrainage.schoolsponsorship.exception.BadRequestException;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Service pour la gestion des fichiers (upload, download, suppression)
 */
@Service
public class FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);

    @Value("${app.upload.dir}")
    private String uploadDir;

    private Path fileStorageLocation;

    // Types de fichiers autorisés
    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = Arrays.asList(
        "jpg", "jpeg", "png", "gif", "bmp", "webp"
    );

    private static final List<String> ALLOWED_DOCUMENT_EXTENSIONS = Arrays.asList(
        "pdf", "doc", "docx", "xls", "xlsx", "txt"
    );

    // Taille maximum des fichiers (10MB)
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    @PostConstruct
    public void init() {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
            logger.info("Répertoire de stockage des fichiers créé: {}", this.fileStorageLocation);
        } catch (Exception ex) {
            logger.error("Impossible de créer le répertoire de stockage des fichiers", ex);
            throw new RuntimeException("Impossible de créer le répertoire de stockage des fichiers", ex);
        }
    }

    /**
     * Sauvegarde un fichier et retourne le nom du fichier généré
     */
    public String storeFile(MultipartFile file, String category) {
        validateFile(file);

        // Nettoyer le nom du fichier
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        
        try {
            // Vérifier si le nom de fichier contient des caractères invalides
            if (originalFileName.contains("..")) {
                throw new BadRequestException("Le nom de fichier contient une séquence de chemin invalide: " + originalFileName);
            }

            // Générer un nom de fichier unique
            String fileName = generateUniqueFileName(originalFileName, category);

            // Créer le répertoire de catégorie s'il n'existe pas
            Path categoryPath = this.fileStorageLocation.resolve(category);
            Files.createDirectories(categoryPath);

            // Copier le fichier vers la destination
            Path targetLocation = categoryPath.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            logger.info("Fichier sauvegardé: {} dans la catégorie: {}", fileName, category);
            return category + "/" + fileName;

        } catch (IOException ex) {
            logger.error("Impossible de sauvegarder le fichier {} - {}", originalFileName, ex.getMessage(), ex);
            throw new RuntimeException("Impossible de sauvegarder le fichier " + originalFileName + ". Veuillez réessayer!", ex);
        }
    }

    /**
     * Charge un fichier en tant que Resource
     */
    public Resource loadFileAsResource(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                return resource;
            } else {
                throw new RuntimeException("Fichier non trouvé: " + fileName);
            }
        } catch (MalformedURLException ex) {
            logger.error("Erreur lors du chargement du fichier: {} - {}", fileName, ex.getMessage(), ex);
            throw new RuntimeException("Fichier non trouvé: " + fileName, ex);
        }
    }

    /**
     * Supprime un fichier
     */
    public boolean deleteFile(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            Files.deleteIfExists(filePath);
            logger.info("Fichier supprimé: {}", fileName);
            return true;
        } catch (IOException ex) {
            logger.error("Erreur lors de la suppression du fichier: {} - {}", fileName, ex.getMessage(), ex);
            return false;
        }
    }

    /**
     * Sauvegarde une photo de profil
     */
    public String storeProfilePicture(MultipartFile file) {
        validateImageFile(file);
        return storeFile(file, "profiles");
    }

    /**
     * Sauvegarde une photo d'enfant
     */
    public String storeChildPhoto(MultipartFile file) {
        validateImageFile(file);
        return storeFile(file, "children");
    }

    /**
     * Sauvegarde un logo d'école
     */
    public String storeSchoolLogo(MultipartFile file) {
        validateImageFile(file);
        return storeFile(file, "schools");
    }

    /**
     * Sauvegarde un reçu ou justificatif de dépense
     */
    public String storeExpenseDocument(MultipartFile file) {
        validateDocumentFile(file);
        return storeFile(file, "expenses");
    }

    /**
     * Sauvegarde un certificat ou document officiel
     */
    public String storeCertificate(MultipartFile file) {
        validateDocumentFile(file);
        return storeFile(file, "certificates");
    }

    /**
     * Sauvegarde un rapport au format PDF
     */
    public String storeReport(MultipartFile file) {
        validatePdfFile(file);
        return storeFile(file, "reports");
    }

    // Méthodes privées de validation

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("Impossible de sauvegarder un fichier vide");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("Le fichier est trop volumineux. Taille maximum autorisée: " + 
                (MAX_FILE_SIZE / 1024 / 1024) + "MB");
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new BadRequestException("Le nom de fichier est invalide");
        }
    }

    private void validateImageFile(MultipartFile file) {
        validateFile(file);

        String extension = FilenameUtils.getExtension(file.getOriginalFilename()).toLowerCase();
        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Type de fichier image non autorisé. Types autorisés: " + 
                String.join(", ", ALLOWED_IMAGE_EXTENSIONS));
        }

        // Vérifier le type MIME
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BadRequestException("Le fichier doit être une image");
        }
    }

    private void validateDocumentFile(MultipartFile file) {
        validateFile(file);

        String extension = FilenameUtils.getExtension(file.getOriginalFilename()).toLowerCase();
        List<String> allowedExtensions = Arrays.asList();
        allowedExtensions.addAll(ALLOWED_DOCUMENT_EXTENSIONS);
        allowedExtensions.addAll(ALLOWED_IMAGE_EXTENSIONS);

        if (!allowedExtensions.contains(extension)) {
            throw new BadRequestException("Type de fichier non autorisé. Types autorisés: " + 
                String.join(", ", allowedExtensions));
        }
    }

    private void validatePdfFile(MultipartFile file) {
        validateFile(file);

        String extension = FilenameUtils.getExtension(file.getOriginalFilename()).toLowerCase();
        if (!"pdf".equals(extension)) {
            throw new BadRequestException("Seuls les fichiers PDF sont autorisés pour les rapports");
        }

        String contentType = file.getContentType();
        if (contentType == null || !"application/pdf".equals(contentType)) {
            throw new BadRequestException("Le fichier doit être au format PDF");
        }
    }

    private String generateUniqueFileName(String originalFileName, String category) {
        String extension = FilenameUtils.getExtension(originalFileName);
        String baseName = FilenameUtils.getBaseName(originalFileName);
        
        // Nettoyer le nom de base
        baseName = baseName.replaceAll("[^a-zA-Z0-9.-]", "_");
        
        // Générer un identifiant unique avec timestamp
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        
        return String.format("%s_%s_%s_%s.%s", category, timestamp, uniqueId, baseName, extension);
    }

    /**
     * Obtient les informations d'un fichier
     */
    public FileInfo getFileInfo(String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            
            if (!Files.exists(filePath)) {
                return null;
            }

            long size = Files.size(filePath);
            String contentType = Files.probeContentType(filePath);
            
            return new FileInfo(fileName, size, contentType);
            
        } catch (IOException ex) {
            logger.error("Erreur lors de la récupération des informations du fichier: {} - {}", fileName, ex.getMessage(), ex);
            return null;
        }
    }

    /**
     * Vérifie si un fichier existe
     */
    public boolean fileExists(String fileName) {
        Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
        return Files.exists(filePath);
    }

    /**
     * Obtient l'URL d'accès d'un fichier
     */
    public String getFileUrl(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return null;
        }
        
        // Dans un environnement de production, ceci serait l'URL complète du serveur
        return "/api/v1/files/view/" + fileName;
    }

    /**
     * Classe pour les informations de fichier
     */
    public static class FileInfo {
        private final String fileName;
        private final long size;
        private final String contentType;

        public FileInfo(String fileName, long size, String contentType) {
            this.fileName = fileName;
            this.size = size;
            this.contentType = contentType;
        }

        public String getFileName() { return fileName; }
        public long getSize() { return size; }
        public String getContentType() { return contentType; }
        
        public String getFormattedSize() {
            if (size < 1024) return size + " B";
            if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
            return String.format("%.1f MB", size / (1024.0 * 1024.0));
        }
    }
}