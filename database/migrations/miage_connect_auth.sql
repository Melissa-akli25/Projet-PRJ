USE miage_connect;

-- Ajout du mot de passe sécurisé
ALTER TABLE etudiant
ADD COLUMN password_hash VARCHAR(255) NULL
AFTER email;