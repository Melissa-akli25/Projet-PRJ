-- ============================================
-- MIAGE CONNECT - F1 MATCHING INTERUNIVERSITAIRE
-- Base de données : MySQL 8.0
-- ============================================

CREATE DATABASE IF NOT EXISTS miage_connect
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE miage_connect;


-- ============================================
-- 1. TABLE UNIVERSITE
-- ============================================

CREATE TABLE IF NOT EXISTS universite (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    ville VARCHAR(100),
    pays VARCHAR(100) DEFAULT 'France',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;


-- ============================================
-- 2. TABLE FORMATION
-- ============================================

CREATE TABLE IF NOT EXISTS formation (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    universite_id BIGINT UNSIGNED NOT NULL,
    nom VARCHAR(150) NOT NULL,
    niveau VARCHAR(50),
    description VARCHAR(500),

    CONSTRAINT fk_formation_universite
        FOREIGN KEY (universite_id)
        REFERENCES universite(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    UNIQUE (universite_id, nom)
) ENGINE=InnoDB;


-- ============================================
-- 3. TABLE ETUDIANT
-- ============================================

CREATE TABLE IF NOT EXISTS etudiant (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    formation_id BIGINT UNSIGNED NOT NULL,
    prenom VARCHAR(80) NOT NULL,
    nom VARCHAR(80) NOT NULL,
    email VARCHAR(190) NOT NULL,
    presentation TEXT,
    actif BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT uq_etudiant_email UNIQUE (email),

    CONSTRAINT fk_etudiant_formation
        FOREIGN KEY (formation_id)
        REFERENCES formation(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;


-- ============================================
-- 4. TABLE MATIERE
-- ============================================

CREATE TABLE IF NOT EXISTS matiere (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(150) NOT NULL UNIQUE,
    description VARCHAR(500)
) ENGINE=InnoDB;


-- ============================================
-- 5. TABLE ETUDIANT_MATIERE
-- ============================================

CREATE TABLE IF NOT EXISTS etudiant_matiere (
    etudiant_id BIGINT UNSIGNED NOT NULL,
    matiere_id BIGINT UNSIGNED NOT NULL,
    niveau VARCHAR(30),

    PRIMARY KEY (etudiant_id, matiere_id),

    CONSTRAINT fk_em_etudiant
        FOREIGN KEY (etudiant_id)
        REFERENCES etudiant(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_em_matiere
        FOREIGN KEY (matiere_id)
        REFERENCES matiere(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;


-- ============================================
-- 6. TABLE COMPETENCE
-- ============================================

CREATE TABLE IF NOT EXISTS competence (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(150) NOT NULL UNIQUE,
    categorie VARCHAR(80),
    description VARCHAR(500)
) ENGINE=InnoDB;


-- ============================================
-- 7. TABLE ETUDIANT_COMPETENCE
-- ============================================

CREATE TABLE IF NOT EXISTS etudiant_competence (
    etudiant_id BIGINT UNSIGNED NOT NULL,
    competence_id BIGINT UNSIGNED NOT NULL,
    niveau VARCHAR(30),

    PRIMARY KEY (etudiant_id, competence_id),

    CONSTRAINT fk_ec_etudiant
        FOREIGN KEY (etudiant_id)
        REFERENCES etudiant(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_ec_competence
        FOREIGN KEY (competence_id)
        REFERENCES competence(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;


-- ============================================
-- FIN DU SCRIPT
-- ============================================