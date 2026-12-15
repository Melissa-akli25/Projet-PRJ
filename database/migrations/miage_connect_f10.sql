-- ============================================
-- MIAGE CONNECT - F10 SUIVI DES SIGNALEMENTS
-- Base de données : MySQL 8.0
-- Script SQL manuel à exécuter après miage_connect_f1.sql et miage_connect_f7.sql
-- Usage de l'IA : script généré par l'IA (Claude), relu par Hélios LOTT.
-- ============================================

USE miage_connect;


-- ============================================
-- 1. TABLE SIGNALEMENT_SUIVI
--    Statut de traitement courant : une ligne par signalement publié.
-- ============================================

CREATE TABLE IF NOT EXISTS signalement_suivi (
    signalement_id BIGINT UNSIGNED PRIMARY KEY,
    statut VARCHAR(20) NOT NULL,
    date_dernier_changement DATETIME(6) NOT NULL,

    CONSTRAINT fk_signalement_suivi_signalement
        FOREIGN KEY (signalement_id)
        REFERENCES signalement(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT ck_signalement_suivi_statut
        CHECK (statut IN ('SIGNALE', 'PRIS_EN_CHARGE', 'EN_TRAITEMENT', 'RESOLU', 'REJETE')),

    -- Algorithme C : signalements non terminés, du plus ancien au plus récent
    INDEX idx_signalement_suivi_statut_date (statut, date_dernier_changement)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4;


-- ============================================
-- 2. TABLE SIGNALEMENT_HISTORIQUE
--    Journal des changements : les lignes sont ajoutées, jamais modifiées ni supprimées.
-- ============================================

CREATE TABLE IF NOT EXISTS signalement_historique (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    signalement_id BIGINT UNSIGNED NOT NULL,
    ancien_statut VARCHAR(20) NULL,
    nouveau_statut VARCHAR(20) NOT NULL,
    acteur_etudiant_id BIGINT UNSIGNED NOT NULL,
    motif VARCHAR(500) NULL,
    date_changement DATETIME(6) NOT NULL,

    CONSTRAINT fk_signalement_historique_signalement
        FOREIGN KEY (signalement_id)
        REFERENCES signalement(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT fk_signalement_historique_acteur
        FOREIGN KEY (acteur_etudiant_id)
        REFERENCES etudiant(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT ck_signalement_historique_nouveau_statut
        CHECK (nouveau_statut IN ('SIGNALE', 'PRIS_EN_CHARGE', 'EN_TRAITEMENT', 'RESOLU', 'REJETE')),

    CONSTRAINT ck_signalement_historique_ancien_statut
        CHECK (ancien_statut IS NULL
            OR ancien_statut IN ('SIGNALE', 'PRIS_EN_CHARGE', 'EN_TRAITEMENT', 'RESOLU', 'REJETE')),

    -- Seule la première entrée n'a pas d'ancien statut, et elle démarre toujours à SIGNALE
    CONSTRAINT ck_signalement_historique_premiere_entree
        CHECK (ancien_statut IS NOT NULL OR nouveau_statut = 'SIGNALE'),

    -- Un changement change vraiment de statut
    CONSTRAINT ck_signalement_historique_changement_reel
        CHECK (ancien_statut IS NULL OR ancien_statut <> nouveau_statut),

    CONSTRAINT ck_signalement_historique_motif
        CHECK (motif IS NULL OR CHAR_LENGTH(motif) >= 10),

    -- Algorithme B : historique d'un signalement déjà trié par date puis par identifiant
    INDEX idx_signalement_historique_signalement_date (signalement_id, date_changement, id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4;
