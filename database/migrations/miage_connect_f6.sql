USE miage_connect;

-- Demandes de constitution de groupes
CREATE TABLE groupe_travail (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    createur_id BIGINT UNSIGNED NOT NULL,
    matiere_id BIGINT UNSIGNED NOT NULL,
    nombre_participants INT NOT NULL,
    statut VARCHAR(30) NOT NULL DEFAULT 'CONSTITUE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_groupe_createur
        FOREIGN KEY (createur_id)
        REFERENCES etudiant(id),

    CONSTRAINT fk_groupe_matiere
        FOREIGN KEY (matiere_id)
        REFERENCES matiere(id),

    CONSTRAINT chk_nombre_participants
        CHECK (nombre_participants >= 2)
);

-- Membres des groupes
CREATE TABLE groupe_travail_membre (
    groupe_id BIGINT UNSIGNED NOT NULL,
    etudiant_id BIGINT UNSIGNED NOT NULL,
    score_compatibilite DECIMAL(5,2),

    PRIMARY KEY (groupe_id, etudiant_id),

    CONSTRAINT fk_membre_groupe
        FOREIGN KEY (groupe_id)
        REFERENCES groupe_travail(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_membre_etudiant
        FOREIGN KEY (etudiant_id)
        REFERENCES etudiant(id)
);