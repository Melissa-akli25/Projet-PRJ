USE miage_connect;

CREATE TABLE IF NOT EXISTS professeur (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    CONSTRAINT uk_professeur_email UNIQUE (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS ressource (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    titre VARCHAR(200) NOT NULL,
    description TEXT,
    lien VARCHAR(500) NOT NULL,
    type_origine VARCHAR(30) NOT NULL,
    statut VARCHAR(30) NOT NULL,
    visibilite VARCHAR(20) NOT NULL,
    auteur_id BIGINT UNSIGNED NOT NULL,
    professeur_validateur_id BIGINT UNSIGNED NULL,
    date_creation DATETIME(6) NOT NULL,
    CONSTRAINT fk_ressource_auteur FOREIGN KEY (auteur_id) REFERENCES etudiant (id),
    CONSTRAINT fk_ressource_validateur FOREIGN KEY (professeur_validateur_id) REFERENCES professeur (id),
    CONSTRAINT ck_ressource_type_origine CHECK (type_origine IN ('ORIGINAL', 'DOMAINE_PUBLIC', 'COURS_PROFESSEUR')),
    CONSTRAINT ck_ressource_statut CHECK (statut IN ('PUBLIEE', 'EN_ATTENTE_VALIDATION', 'REFUSEE')),
    CONSTRAINT ck_ressource_visibilite CHECK (visibilite IN ('PUBLIC', 'PRIVE', 'RESTREINT')),
    CONSTRAINT ck_ressource_validateur_cours CHECK (type_origine <> 'COURS_PROFESSEUR' OR professeur_validateur_id IS NOT NULL)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS ressource_acces (
    ressource_id BIGINT UNSIGNED NOT NULL,
    etudiant_id BIGINT UNSIGNED NOT NULL,
    approuve_par_prof BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (ressource_id, etudiant_id),
    CONSTRAINT fk_acces_ressource FOREIGN KEY (ressource_id) REFERENCES ressource (id) ON DELETE CASCADE,
    CONSTRAINT fk_acces_etudiant FOREIGN KEY (etudiant_id) REFERENCES etudiant (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT IGNORE INTO professeur (nom, prenom, email)
VALUES
('Durand', 'Sophie', 'sophie.durand@miageconnect.test'),
('Lemoine', 'Pierre', 'pierre.lemoine@miageconnect.test'),
('Faure', 'Claire', 'claire.faure@miageconnect.test');