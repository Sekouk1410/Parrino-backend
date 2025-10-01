-- =============================================================================
-- DONNÉES D'INITIALISATION POUR LE SYSTÈME DE PARRAINAGE SCOLAIRE
-- =============================================================================

-- Insertion conditionelle - ne pas dupliquer si les données existent déjà
SET @disable_fk_checks = 0;
SELECT @disable_fk_checks := 1 FROM DUAL WHERE EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users');

SET FOREIGN_KEY_CHECKS = 0;

-- =============================================================================
-- UTILISATEURS SYSTÈME DE BASE
-- =============================================================================

-- Administrateur système principal
INSERT IGNORE INTO users (id, username, email, password, first_name, last_name, role, is_active, is_email_verified, created_at, updated_at) 
VALUES (
    1,
    'admin',
    'admin@schoolsponsorship.com',
    '$2a$10$xYzW5kJhKj7yN8mS9aL2rO8vT3bE6qR4hN1dX2cF9gP5wQ6zV7uA8s', -- password: admin123
    'System',
    'Administrator',
    'ADMIN',
    TRUE,
    TRUE,
    NOW(),
    NOW()
);

-- Utilisateur de démonstration pour les écoles
INSERT IGNORE INTO users (id, username, email, password, first_name, last_name, phone_number, role, is_active, is_email_verified, created_at, updated_at) 
VALUES (
    2,
    'ecole_demo',
    'ecole.demo@schoolsponsorship.com',
    '$2a$10$xYzW5kJhKj7yN8mS9aL2rO8vT3bE6qR4hN1dX2cF9gP5wQ6zV7uA8s', -- password: demo123
    'École',
    'Démonstration',
    '+22375123456',
    'SCHOOL',
    TRUE,
    TRUE,
    NOW(),
    NOW()
);

-- Utilisateur de démonstration pour les parrains
INSERT IGNORE INTO users (id, username, email, password, first_name, last_name, phone_number, role, is_active, is_email_verified, created_at, updated_at) 
VALUES (
    3,
    'parrain_demo',
    'parrain.demo@schoolsponsorship.com',
    '$2a$10$xYzW5kJhKj7yN8mS9aL2rO8vT3bE6qR4hN1dX2cF9gP5wQ6zV7uA8s', -- password: demo123
    'Jean',
    'Dupont',
    '+22365789012',
    'SPONSOR',
    TRUE,
    TRUE,
    NOW(),
    NOW()
);

-- Utilisateur parent de démonstration
INSERT IGNORE INTO users (id, username, email, password, first_name, last_name, phone_number, role, is_active, is_email_verified, created_at, updated_at) 
VALUES (
    4,
    'parent_demo',
    'parent.demo@schoolsponsorship.com',
    '$2a$10$xYzW5kJhKj7yN8mS9aL2rO8vT3bE6qR4hN1dX2cF9gP5wQ6zV7uA8s', -- password: demo123
    'Aminata',
    'Traoré',
    '+22376543210',
    'PARENT',
    TRUE,
    TRUE,
    NOW(),
    NOW()
);

-- =============================================================================
-- ÉCOLES DE DÉMONSTRATION
-- =============================================================================

INSERT IGNORE INTO schools (id, name, location, address, contact_email, contact_phone, principal_name, registration_number, capacity, user_id, created_at, updated_at) 
VALUES 
(
    1,
    'École Primaire Liberté',
    'Bamako',
    'Quartier Hippodrome, Rue 245, Bamako',
    'direction@ecoleliberte.ml',
    '+22320123456',
    'Madame Fatoumata KEITA',
    'REG001/EDU/2024',
    500,
    2,
    NOW(),
    NOW()
),
(
    2,
    'Complexe Scolaire Excellence',
    'Sikasso',
    'Avenue de l''Indépendance, Sikasso',
    'info@excellence-sikasso.ml',
    '+22321654987',
    'Monsieur Ibrahim SANOGO',
    'REG002/EDU/2024',
    800,
    2,
    NOW(),
    NOW()
);

-- =============================================================================
-- PARRAINS DE DÉMONSTRATION
-- =============================================================================

INSERT IGNORE INTO sponsors (id, user_id, sponsorship_capacity, total_contributed, preferred_age_group, preferred_gender, is_local, created_at, updated_at) 
VALUES 
(
    1,
    3,
    3,
    0.00,
    'PRIMAIRE',
    'TOUS',
    FALSE,
    NOW(),
    NOW()
);

-- =============================================================================
-- ENFANTS DE DÉMONSTRATION
-- =============================================================================

INSERT IGNORE INTO children (id, first_name, last_name, date_of_birth, gender, school_level, school_id, parent_name, parent_phone, parent_email, needs_description, health_info, academic_level, is_active, created_at, updated_at) 
VALUES 
(
    1,
    'Aissata',
    'DIALLO',
    '2015-03-15',
    'FEMALE',
    'CE1',
    1,
    'Mariama DIALLO',
    '+22376543210',
    'mariama.diallo@email.com',
    'Frais de scolarité, uniforme scolaire, fournitures',
    'Bonne santé générale',
    'Moyenne',
    TRUE,
    NOW(),
    NOW()
),
(
    2,
    'Moussa',
    'COULIBALY',
    '2014-07-22',
    'MALE',
    'CE2',
    1,
    'Sekou COULIBALY',
    '+22365987412',
    'sekou.coulibaly@email.com',
    'Frais de scolarité, cantine scolaire',
    'Légers problèmes de vue - nécessite des lunettes',
    'Bonne',
    TRUE,
    NOW(),
    NOW()
),
(
    3,
    'Fatou',
    'TRAORE',
    '2013-11-08',
    'FEMALE',
    'CM1',
    2,
    'Aminata TRAORE',
    '+22374125896',
    'aminata.traore@email.com',
    'Frais de scolarité, transport, matériel scolaire',
    'Excellente santé',
    'Excellente',
    TRUE,
    NOW(),
    NOW()
);

-- =============================================================================
-- PARRAINAGES DE DÉMONSTRATION
-- =============================================================================

INSERT IGNORE INTO sponsorships (id, sponsor_id, child_id, start_date, monthly_amount, total_paid, status, notes, is_renewable, created_at, updated_at) 
VALUES 
(
    1,
    1,
    1,
    '2024-01-01',
    25000.00,
    0.00,
    'ACTIVE',
    'Premier parrainage - enfant très motivée',
    TRUE,
    NOW(),
    NOW()
),
(
    2,
    1,
    2,
    '2024-02-01',
    30000.00,
    0.00,
    'ACTIVE',
    'Deuxième parrainage - attention aux problèmes de vue',
    TRUE,
    NOW(),
    NOW()
);

-- =============================================================================
-- NOTIFICATIONS DE BIENVENUE
-- =============================================================================

INSERT IGNORE INTO notifications (id, title, message, notification_type, category, user_id, recipient_email, is_sent, sent_at, is_read, priority, created_at, updated_at) 
VALUES 
(
    1,
    'Bienvenue sur la plateforme!',
    'Votre compte administrateur a été créé avec succès. Vous pouvez maintenant accéder à toutes les fonctionnalités de la plateforme.',
    'IN_APP',
    'GENERAL',
    1,
    'admin@schoolsponsorship.com',
    TRUE,
    NOW(),
    FALSE,
    'HIGH',
    NOW(),
    NOW()
),
(
    2,
    'Compte école activé',
    'Votre compte école a été créé et activé. Vous pouvez maintenant enregistrer vos élèves et gérer les parrainages.',
    'EMAIL',
    'GENERAL',
    2,
    'ecole.demo@schoolsponsorship.com',
    TRUE,
    NOW(),
    FALSE,
    'NORMAL',
    NOW(),
    NOW()
),
(
    3,
    'Bienvenue, parrain!',
    'Merci de rejoindre notre communauté de parrains. Vous contribuez à l''éducation des enfants du Mali.',
    'EMAIL',
    'GENERAL',
    3,
    'parrain.demo@schoolsponsorship.com',
    TRUE,
    NOW(),
    FALSE,
    'NORMAL',
    NOW(),
    NOW()
);

-- =============================================================================
-- CONFIGURATION SYSTÈME
-- =============================================================================

-- Table de configuration (si elle existe)
CREATE TABLE IF NOT EXISTS system_config (
    id INT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) UNIQUE NOT NULL,
    config_value TEXT,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Paramètres de configuration de base
INSERT IGNORE INTO system_config (config_key, config_value, description) VALUES
('app.name', 'Système de Parrainage Scolaire', 'Nom de l''application'),
('app.version', '1.0.0', 'Version de l''application'),
('payment.currency', 'XOF', 'Devise par défaut pour les paiements'),
('payment.min_amount', '1000', 'Montant minimum pour un paiement'),
('payment.max_amount', '2000000', 'Montant maximum pour un paiement'),
('notification.email_enabled', 'true', 'Activer les notifications par email'),
('notification.sms_enabled', 'true', 'Activer les notifications par SMS'),
('mobile_money.orange_enabled', 'true', 'Activer Orange Money'),
('mobile_money.moov_enabled', 'true', 'Activer Moov Money'),
('file_upload.max_size', '10485760', 'Taille maximale des fichiers en bytes (10MB)'),
('security.password_min_length', '8', 'Longueur minimale du mot de passe'),
('security.session_timeout', '3600', 'Timeout de session en secondes'),
('reports.auto_generate', 'true', 'Génération automatique des rapports mensuels'),
('maintenance.cleanup_enabled', 'true', 'Activer le nettoyage automatique des données'),
('api.rate_limit', '1000', 'Limite de requêtes par heure par utilisateur');

-- =============================================================================
-- DONNÉES DE TEST SUPPLÉMENTAIRES (OPTIONNEL)
-- =============================================================================

-- Vous pouvez décommenter cette section pour avoir plus de données de test

/*
-- Plus d'utilisateurs de test
INSERT IGNORE INTO users (username, email, password, first_name, last_name, phone_number, role, is_active, is_email_verified, created_at, updated_at) VALUES
('parrain2', 'parrain2@test.com', '$2a$10$xYzW5kJhKj7yN8mS9aL2rO8vT3bE6qR4hN1dX2cF9gP5wQ6zV7uA8s', 'Marie', 'Martin', '+33612345678', 'SPONSOR', TRUE, TRUE, NOW(), NOW()),
('parrain3', 'parrain3@test.com', '$2a$10$xYzW5kJhKj7yN8mS9aL2rO8vT3bE6qR4hN1dX2cF9gP5wQ6zV7uA8s', 'Pierre', 'Dubois', '+33687654321', 'SPONSOR', TRUE, TRUE, NOW(), NOW()),
('ecole2', 'ecole2@test.com', '$2a$10$xYzW5kJhKj7yN8mS9aL2rO8vT3bE6qR4hN1dX2cF9gP5wQ6zV7uA8s', 'École', 'Secondaire', '+22321111111', 'SCHOOL', TRUE, TRUE, NOW(), NOW());

-- Plus d'enfants
INSERT IGNORE INTO children (first_name, last_name, date_of_birth, gender, school_level, school_id, parent_name, parent_phone, needs_description, is_active, created_at, updated_at) VALUES
('Adama', 'KEITA', '2015-05-20', 'MALE', 'CP', 1, 'Salimata KEITA', '+22377777777', 'Frais de scolarité', TRUE, NOW(), NOW()),
('Rokia', 'SANGARE', '2014-08-12', 'FEMALE', 'CE1', 2, 'Aboubacrine SANGARE', '+22388888888', 'Frais de scolarité, cantine', TRUE, NOW(), NOW());
*/

-- =============================================================================
-- OPTIMISATION FINALE
-- =============================================================================

-- Réactiver les contraintes de clés étrangères
SET FOREIGN_KEY_CHECKS = 1;

-- Analyser et optimiser les tables
ANALYZE TABLE users, schools, sponsors, children, sponsorships, payments, notifications;

-- Message de confirmation
SELECT 'Données d''initialisation insérées avec succès!' as message,
       (SELECT COUNT(*) FROM users) as total_users,
       (SELECT COUNT(*) FROM schools) as total_schools,
       (SELECT COUNT(*) FROM children) as total_children,
       (SELECT COUNT(*) FROM sponsors) as total_sponsors,
       (SELECT COUNT(*) FROM sponsorships) as total_sponsorships;

-- =============================================================================
-- FIN DU SCRIPT D'INITIALISATION DES DONNÉES
-- =============================================================================