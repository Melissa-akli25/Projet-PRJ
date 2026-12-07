-- ============================================
-- MIAGE CONNECT - F5 GESTION DES DEMANDES D'ENTRAIDE
-- Base de données : MySQL 8.0
-- Prérequis : miage_connect_f1.sql (tables etudiant, matiere, competence)
-- ============================================

USE miage_connect;

-- ============================================
-- 1. TABLE DEMANDE_ENTRAIDE
-- ============================================

CREATE TABLE IF NOT EXISTS demande_entraide (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    auteur_id BIGINT UNSIGNED NOT NULL,
    matiere_id BIGINT UNSIGNED NOT NULL,
    titre VARCHAR(120) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'OUVERTE',
    date_creation DATETIME(6) NOT NULL,
    date_mise_a_jour DATETIME(6) NOT NULL,

    CONSTRAINT fk_demande_auteur FOREIGN KEY (auteur_id) REFERENCES etudiant (id),
    CONSTRAINT fk_demande_matiere FOREIGN KEY (matiere_id) REFERENCES matiere (id),
    CONSTRAINT ck_demande_statut CHECK (statut IN ('OUVERTE', 'EN_COURS', 'RESOLUE', 'FERMEE')),
    CONSTRAINT ck_demande_titre CHECK (CHAR_LENGTH(titre) >= 5),
    CONSTRAINT ck_demande_description CHECK (CHAR_LENGTH(description) >= 20),

    -- Algorithme B : recherche des demandes ouvertes d'une matière
    INDEX idx_demande_matiere_statut (matiere_id, statut)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ============================================
-- 2. TABLE DEMANDE_COMPETENCE
-- ============================================

CREATE TABLE IF NOT EXISTS demande_competence (
    demande_id BIGINT UNSIGNED NOT NULL,
    competence_id BIGINT UNSIGNED NOT NULL,

    PRIMARY KEY (demande_id, competence_id),
    CONSTRAINT fk_demcomp_demande FOREIGN KEY (demande_id) REFERENCES demande_entraide (id) ON DELETE CASCADE,
    CONSTRAINT fk_demcomp_competence FOREIGN KEY (competence_id) REFERENCES competence (id),

    -- Filtre « demandes qui recherchent telle compétence »
    INDEX idx_demcomp_competence (competence_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
