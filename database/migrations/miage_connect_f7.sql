-- ============================================
-- MIAGE CONNECT - F7 CONFIRMATION DES BLOCAGES
-- Base de données : MySQL 8.0
-- Script SQL manuel à exécuter après le script d'initialisation F1
-- ============================================

USE miage_connect;


-- ============================================
-- 1. TABLE SIGNALEMENT
-- ============================================

CREATE TABLE IF NOT EXISTS signalement (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    auteur_etudiant_id BIGINT UNSIGNED NOT NULL,
    titre VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    statut VARCHAR(255) NOT NULL,
    date_creation DATETIME(6) NOT NULL,
    date_publication DATETIME(6) NULL,

    CONSTRAINT fk_signalement_auteur_etudiant
        FOREIGN KEY (auteur_etudiant_id)
        REFERENCES etudiant(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    INDEX idx_signalement_statut (statut),
    INDEX idx_signalement_auteur_statut (auteur_etudiant_id, statut)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4;


-- ============================================
-- 2. TABLE SIGNALEMENT_CONFIRMATION
-- ============================================

CREATE TABLE IF NOT EXISTS signalement_confirmation (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    signalement_id BIGINT UNSIGNED NOT NULL,
    etudiant_id BIGINT UNSIGNED NOT NULL,
    date_confirmation DATETIME(6) NOT NULL,
    date_retrait DATETIME(6) NULL,
    active_etudiant_id BIGINT UNSIGNED
        GENERATED ALWAYS AS (
            CASE
                WHEN date_retrait IS NULL THEN etudiant_id
                ELSE NULL
            END
        ) VIRTUAL,

    CONSTRAINT fk_signalement_confirmation_signalement
        FOREIGN KEY (signalement_id)
        REFERENCES signalement(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT fk_signalement_confirmation_etudiant
        FOREIGN KEY (etudiant_id)
        REFERENCES etudiant(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT uq_signalement_confirmation_active
        UNIQUE (signalement_id, active_etudiant_id),

    INDEX idx_signalement_confirmation_signalement_retrait
        (signalement_id, date_retrait),
    INDEX idx_signalement_confirmation_etudiant_signalement
        (etudiant_id, signalement_id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4;
