-- =============================================================================
-- SCRIPT DE CRÉATION DE LA BASE DE DONNÉES MYSQL
-- Système de Parrainage Scolaire
-- =============================================================================

-- Création de la base de données si elle n'existe pas
CREATE DATABASE IF NOT EXISTS school_sponsorship 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- Utiliser la base de données
USE school_sponsorship;

-- Configuration utilisateur root (déjà existant)
-- L'utilisateur root est utilisé avec mot de passe vide
-- Pas besoin de créer un nouvel utilisateur pour le développement local

-- Accorder tous les privilèges à root sur la base de données
GRANT ALL PRIVILEGES ON school_sponsorship.* TO 'root'@'localhost';
FLUSH PRIVILEGES;

-- =============================================================================
-- CONFIGURATION DES VARIABLES SYSTÈME
-- =============================================================================

-- Optimisations pour les performances
SET GLOBAL innodb_buffer_pool_size = 268435456; -- 256MB
SET GLOBAL innodb_log_file_size = 67108864; -- 64MB
SET GLOBAL innodb_flush_log_at_trx_commit = 2;
SET GLOBAL innodb_file_per_table = 1;
SET GLOBAL max_connections = 200;
SET GLOBAL query_cache_size = 33554432; -- 32MB
SET GLOBAL query_cache_type = 1;

-- Configuration des timeouts
SET GLOBAL interactive_timeout = 28800;
SET GLOBAL wait_timeout = 28800;

-- =============================================================================
-- INDEXES PERSONNALISÉS POUR LES PERFORMANCES
-- =============================================================================

-- Indexes sur la table users pour les recherches fréquentes
-- Ces indexes seront créés après que Hibernate ait généré les tables

-- INDEX sur users
-- CREATE INDEX idx_users_email ON users(email);
-- CREATE INDEX idx_users_username ON users(username);
-- CREATE INDEX idx_users_role ON users(role);
-- CREATE INDEX idx_users_active ON users(is_active);
-- CREATE INDEX idx_users_created ON users(created_at);

-- INDEX sur payments
-- CREATE INDEX idx_payments_status ON payments(status);
-- CREATE INDEX idx_payments_method ON payments(payment_method);
-- CREATE INDEX idx_payments_date ON payments(payment_date);
-- CREATE INDEX idx_payments_sponsor ON payments(sponsor_id);
-- CREATE INDEX idx_payments_school ON payments(school_id);
-- CREATE INDEX idx_payments_amount ON payments(amount);
-- CREATE INDEX idx_payments_transaction ON payments(transaction_id);

-- INDEX sur notifications
-- CREATE INDEX idx_notifications_user ON notifications(user_id);
-- CREATE INDEX idx_notifications_type ON notifications(notification_type);
-- CREATE INDEX idx_notifications_sent ON notifications(is_sent);
-- CREATE INDEX idx_notifications_read ON notifications(is_read);
-- CREATE INDEX idx_notifications_created ON notifications(created_at);

-- INDEX sur sponsorships
-- CREATE INDEX idx_sponsorships_sponsor ON sponsorships(sponsor_id);
-- CREATE INDEX idx_sponsorships_child ON sponsorships(child_id);
-- CREATE INDEX idx_sponsorships_status ON sponsorships(status);
-- CREATE INDEX idx_sponsorships_start ON sponsorships(start_date);

-- INDEX composites pour les requêtes complexes
-- CREATE INDEX idx_payments_sponsor_status ON payments(sponsor_id, status);
-- CREATE INDEX idx_payments_school_date ON payments(school_id, payment_date);
-- CREATE INDEX idx_notifications_user_read ON notifications(user_id, is_read);

-- =============================================================================
-- PROCÉDURES STOCKÉES UTILES
-- =============================================================================

DELIMITER //

-- Procédure pour nettoyer les anciennes notifications
CREATE PROCEDURE CleanOldNotifications()
BEGIN
    DELETE FROM notifications 
    WHERE created_at < DATE_SUB(NOW(), INTERVAL 6 MONTH) 
    AND is_read = TRUE;
END //

-- Procédure pour générer un rapport de performance
CREATE PROCEDURE GetPerformanceStats()
BEGIN
    SELECT 
        'Total Users' as metric, COUNT(*) as value FROM users
    UNION ALL
    SELECT 
        'Active Sponsorships' as metric, COUNT(*) as value FROM sponsorships WHERE status = 'ACTIVE'
    UNION ALL
    SELECT 
        'Total Payments' as metric, COUNT(*) as value FROM payments WHERE status = 'COMPLETED'
    UNION ALL
    SELECT 
        'Total Amount' as metric, CAST(SUM(amount) AS UNSIGNED) as value FROM payments WHERE status = 'COMPLETED'
    UNION ALL
    SELECT 
        'Pending Notifications' as metric, COUNT(*) as value FROM notifications WHERE is_sent = FALSE;
END //

-- Procédure pour les statistiques mensuelles
CREATE PROCEDURE GetMonthlyStats(IN target_month INT, IN target_year INT)
BEGIN
    SELECT 
        DATE(payment_date) as date,
        COUNT(*) as payment_count,
        SUM(amount) as total_amount,
        AVG(amount) as average_amount
    FROM payments 
    WHERE MONTH(payment_date) = target_month 
    AND YEAR(payment_date) = target_year
    AND status = 'COMPLETED'
    GROUP BY DATE(payment_date)
    ORDER BY date;
END //

DELIMITER ;

-- =============================================================================
-- VUES UTILES POUR LES RAPPORTS
-- =============================================================================

-- Vue pour les statistiques des parrains
CREATE OR REPLACE VIEW sponsor_stats AS
SELECT 
    s.id,
    u.first_name,
    u.last_name,
    u.email,
    COUNT(sp.id) as active_sponsorships,
    COALESCE(SUM(p.amount), 0) as total_contributed,
    COUNT(p.id) as total_payments,
    MAX(p.payment_date) as last_payment_date
FROM sponsors s
JOIN users u ON s.user_id = u.id
LEFT JOIN sponsorships sp ON s.id = sp.sponsor_id AND sp.status = 'ACTIVE'
LEFT JOIN payments p ON s.id = p.sponsor_id AND p.status = 'COMPLETED'
GROUP BY s.id, u.first_name, u.last_name, u.email;

-- Vue pour les statistiques des écoles
CREATE OR REPLACE VIEW school_stats AS
SELECT 
    sch.id,
    sch.name,
    sch.location,
    COUNT(DISTINCT c.id) as total_children,
    COUNT(DISTINCT sp.id) as active_sponsorships,
    COALESCE(SUM(p.amount), 0) as total_received,
    COUNT(p.id) as total_payments
FROM schools sch
LEFT JOIN children c ON sch.id = c.school_id
LEFT JOIN sponsorships sp ON c.id = sp.child_id AND sp.status = 'ACTIVE'
LEFT JOIN payments p ON sch.id = p.school_id AND p.status = 'COMPLETED'
GROUP BY sch.id, sch.name, sch.location;

-- Vue pour le tableau de bord des paiements
CREATE OR REPLACE VIEW payment_dashboard AS
SELECT 
    DATE(payment_date) as payment_date,
    payment_method,
    COUNT(*) as transaction_count,
    SUM(amount) as total_amount,
    SUM(fees) as total_fees,
    AVG(amount) as average_amount,
    COUNT(CASE WHEN status = 'COMPLETED' THEN 1 END) as completed_count,
    COUNT(CASE WHEN status = 'FAILED' THEN 1 END) as failed_count
FROM payments
WHERE payment_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
GROUP BY DATE(payment_date), payment_method
ORDER BY payment_date DESC, payment_method;

-- =============================================================================
-- TRIGGERS POUR L'AUDIT ET LA COHÉRENCE DES DONNÉES
-- =============================================================================

-- Trigger pour mettre à jour les statistiques de parrainage
DELIMITER //

CREATE TRIGGER update_sponsorship_stats 
AFTER INSERT ON payments
FOR EACH ROW
BEGIN
    IF NEW.status = 'COMPLETED' AND NEW.sponsorship_id IS NOT NULL THEN
        UPDATE sponsorships 
        SET total_paid = total_paid + NEW.amount,
            last_payment_date = NEW.payment_date
        WHERE id = NEW.sponsorship_id;
        
        UPDATE sponsors 
        SET total_contributed = total_contributed + NEW.amount
        WHERE id = NEW.sponsor_id;
    END IF;
END //

-- Trigger pour l'audit des modifications de paiement
CREATE TRIGGER payment_audit_trigger
AFTER UPDATE ON payments
FOR EACH ROW
BEGIN
    IF OLD.status != NEW.status THEN
        INSERT INTO audit_log (table_name, record_id, action_type, old_value, new_value, changed_at)
        VALUES ('payments', NEW.id, 'STATUS_CHANGE', OLD.status, NEW.status, NOW());
    END IF;
END //

DELIMITER ;

-- =============================================================================
-- TABLE D'AUDIT POUR LE SUIVI DES MODIFICATIONS
-- =============================================================================

CREATE TABLE IF NOT EXISTS audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    table_name VARCHAR(100) NOT NULL,
    record_id BIGINT NOT NULL,
    action_type VARCHAR(50) NOT NULL,
    old_value TEXT,
    new_value TEXT,
    changed_by VARCHAR(100),
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_table (table_name),
    INDEX idx_audit_record (record_id),
    INDEX idx_audit_date (changed_at)
);

-- =============================================================================
-- ÉVÉNEMENTS PROGRAMMÉS POUR LA MAINTENANCE
-- =============================================================================

-- Nettoyage automatique des anciennes données
SET GLOBAL event_scheduler = ON;

DELIMITER //

CREATE EVENT IF NOT EXISTS cleanup_old_notifications
ON SCHEDULE EVERY 1 DAY
STARTS CURRENT_TIMESTAMP
DO
BEGIN
    -- Supprimer les notifications lues de plus de 6 mois
    DELETE FROM notifications 
    WHERE created_at < DATE_SUB(NOW(), INTERVAL 6 MONTH) 
    AND is_read = TRUE;
    
    -- Supprimer les logs d'audit de plus d'un an
    DELETE FROM audit_log 
    WHERE changed_at < DATE_SUB(NOW(), INTERVAL 1 YEAR);
END //

-- Événement pour optimiser les tables
CREATE EVENT IF NOT EXISTS optimize_tables
ON SCHEDULE EVERY 1 WEEK
STARTS CURRENT_TIMESTAMP
DO
BEGIN
    OPTIMIZE TABLE users, payments, notifications, sponsorships, children, schools, sponsors;
END //

DELIMITER ;

-- =============================================================================
-- DONNÉES DE CONFIGURATION INITIALES
-- =============================================================================

-- Cette section sera complétée par le fichier data.sql

-- Création d'un utilisateur admin par défaut (sera fait via l'API)
-- Les données d'exemple seront insérées via Spring Boot

-- =============================================================================
-- FIN DU SCRIPT DE CONFIGURATION DE BASE DE DONNÉES
-- =============================================================================

SELECT 'Base de données school_sponsorship configurée avec succès!' as message;