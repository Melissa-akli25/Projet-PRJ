USE miage_connect;

CREATE TABLE IF NOT EXISTS cours (
    id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    universite_id BIGINT UNSIGNED NOT NULL,
    titre VARCHAR(150) NOT NULL,
    contenu TEXT NOT NULL,
    ects INT NOT NULL,

    CONSTRAINT fk_cours_universite
        FOREIGN KEY (universite_id)
        REFERENCES universite(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT chk_cours_ects CHECK (ects > 0),

    UNIQUE (universite_id, titre)
) ENGINE=InnoDB;