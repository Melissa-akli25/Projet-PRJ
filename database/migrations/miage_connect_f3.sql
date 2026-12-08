
-- =========================================
-- F3 : Recherche d'espaces de travail
-- Table principale
-- =========================================

USE miage_connect;

CREATE TABLE IF NOT EXISTS espace_travail (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    type_espace VARCHAR(50) NOT NULL,
    adresse VARCHAR(255) NOT NULL,
    ville VARCHAR(100) NOT NULL,
    code_postal VARCHAR(10),
    pays VARCHAR(100) NOT NULL DEFAULT 'France',
    latitude DECIMAL(10, 7),
    longitude DECIMAL(10, 7),
    capacite INT UNSIGNED,
    niveau_calme TINYINT UNSIGNED,
    description TEXT,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_espace_calme
        CHECK (niveau_calme IS NULL OR niveau_calme BETWEEN 1 AND 5),

    INDEX idx_espace_ville (ville),
    INDEX idx_espace_type (type_espace),
    INDEX idx_espace_actif (actif),
    INDEX idx_espace_coordonnees (latitude, longitude)
);



-- =====================================================
-- F3 : Tables complémentaires
-- =====================================================

-- 2. Equipements
CREATE TABLE IF NOT EXISTS equipement (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;


-- 3. Association entre espaces et équipements
CREATE TABLE IF NOT EXISTS espace_equipement (
    espace_id BIGINT UNSIGNED NOT NULL,
    equipement_id BIGINT UNSIGNED NOT NULL,
    quantite INT UNSIGNED NOT NULL DEFAULT 1,

    PRIMARY KEY (espace_id, equipement_id),

    CONSTRAINT fk_ee_espace
        FOREIGN KEY (espace_id)
        REFERENCES espace_travail(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_ee_equipement
        FOREIGN KEY (equipement_id)
        REFERENCES equipement(id)
        ON DELETE CASCADE,

    INDEX idx_ee_equipement (equipement_id)
) ENGINE=InnoDB;


-- 4. Horaires d'ouverture
CREATE TABLE IF NOT EXISTS horaire_ouverture (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    espace_id BIGINT UNSIGNED NOT NULL,
    jour_semaine TINYINT UNSIGNED NOT NULL,
    heure_ouverture TIME,
    heure_fermeture TIME,
    ferme BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT fk_horaire_espace
        FOREIGN KEY (espace_id)
        REFERENCES espace_travail(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_jour_semaine
        CHECK (jour_semaine BETWEEN 1 AND 7),

    CONSTRAINT chk_horaire_coherent
        CHECK (
            (ferme = TRUE
                AND heure_ouverture IS NULL
                AND heure_fermeture IS NULL)
            OR
            (ferme = FALSE
                AND heure_ouverture IS NOT NULL
                AND heure_fermeture IS NOT NULL
                AND heure_ouverture <> heure_fermeture)
        ),

    INDEX idx_horaire_espace_jour (espace_id, jour_semaine)
) ENGINE=InnoDB;


-- =====================================================
-- F3 : Données initiales des espaces de travail
-- 10 lieux réels en Île-de-France
-- =====================================================

INSERT INTO espace_travail
(nom, type_espace, adresse, ville, code_postal, pays, description)
VALUES

('BU Paris Nanterre',
 'bibliotheque_universitaire',
 '2 Allée de l''Université',
 'Nanterre', '92000', 'France',
 'Bibliothèque universitaire de l''Université Paris Nanterre.'),

('Bibliothèque Sainte-Geneviève',
 'bibliotheque_universitaire',
 '10 Place du Panthéon',
 'Paris', '75005', 'France',
 'Bibliothèque de recherche et de lecture située face au Panthéon.'),

('Bibliothèque Sainte-Barbe',
 'bibliotheque_universitaire',
 '4 Rue Valette',
 'Paris', '75005', 'France',
 'Bibliothèque interuniversitaire du Quartier Latin.'),

('Bibliothèque Mazarine',
 'bibliotheque_recherche',
 '23 Quai de Conti',
 'Paris', '75006', 'France',
 'Bibliothèque historique et de recherche de l''Institut de France.'),

('BnF François-Mitterrand',
 'bibliotheque_nationale',
 'Quai François Mauriac',
 'Paris', '75706', 'France',
 'Bibliothèque nationale proposant des salles de lecture ouvertes au public.'),

('BULAC',
 'bibliotheque_universitaire',
 '65 Rue des Grands Moulins',
 'Paris', '75013', 'France',
 'Bibliothèque universitaire des langues et civilisations.'),

('BU des Grands Moulins',
 'bibliotheque_universitaire',
 '5 Rue Thomas Mann',
 'Paris', '75013', 'France',
 'Bibliothèque universitaire de l''Université Paris Cité.'),

('Bibliothèque Sorbonne Nouvelle',
 'bibliotheque_universitaire',
 '8 Avenue de Saint-Mandé',
 'Paris', '75012', 'France',
 'Bibliothèque universitaire du campus Nation.'),

('Nuage Café',
 'coworking',
 '14 Rue des Carmes',
 'Paris', '75005', 'France',
 'Espace hybride café et coworking.'),

('LEVEL Coworking Café',
 'coworking',
 '11 Rue de l''École Polytechnique',
 'Paris', '75005', 'France',
 'Espace de coworking avec Wi-Fi et services de travail.');

