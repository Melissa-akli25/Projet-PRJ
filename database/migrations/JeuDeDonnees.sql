USE miage_connect;

START TRANSACTION;

-- ==========================================
-- 1. UNIVERSITES
-- ==========================================

INSERT INTO universite (nom, ville, pays)
VALUES
('Université Paris Nanterre', 'Nanterre', 'France'),
('Université de Bordeaux', 'Bordeaux', 'France'),
('Université Jean Moulin Lyon 3', 'Lyon', 'France'),
('Université de Lille', 'Lille', 'France');

-- ==========================================
-- 2. FORMATIONS
-- ==========================================

INSERT INTO formation (universite_id, nom, niveau, description)
SELECT u.id, 'MIAGE', 'Master 1', 'Master MIAGE'
FROM universite u
WHERE u.nom IN (
    'Université Paris Nanterre',
    'Université de Bordeaux',
    'Université Jean Moulin Lyon 3',
    'Université de Lille'
);

-- ==========================================
-- 3. MATIERES
-- ==========================================

INSERT INTO matiere (nom, description)
VALUES
('SQL', 'Bases de données relationnelles'),
('Java', 'Programmation orientée objet'),
('Python', 'Programmation Python'),
('Statistiques', 'Analyse statistique'),
('Gestion de projet', 'Organisation et pilotage'),
('Systemes information', 'Conception des systèmes d information'),
('Algorithmique', 'Algorithmes et structures de données'),
('Developpement web', 'Développement web frontend et backend');

-- ==========================================
-- 4. COMPETENCES
-- ==========================================

INSERT INTO competence (nom, categorie, description)
VALUES
('Developpement backend', 'Technique', 'Développement côté serveur'),
('Developpement frontend', 'Technique', 'Développement interfaces'),
('Analyse de donnees', 'Technique', 'Analyse et traitement des données'),
('Modelisation SQL', 'Technique', 'Conception de bases de données'),
('Machine Learning', 'Technique', 'Apprentissage automatique'),
('Communication', 'Transversale', 'Communication professionnelle'),
('Travail en equipe', 'Transversale', 'Collaboration en équipe'),
('Gestion de projet', 'Transversale', 'Organisation de projets');

-- ==========================================
-- 5. ETUDIANTS
-- ==========================================

INSERT INTO etudiant
(formation_id, prenom, nom, email, presentation, actif)

SELECT f.id, e.prenom, e.nom, e.email, e.presentation, 1
FROM (
    SELECT 'Alice' prenom, 'Martin' nom,
    'alice@miageconnect.test' email,
    'Interessee par SQL, Java et le backend.' presentation,
    'Université Paris Nanterre' universite

    UNION ALL SELECT 'Lucas', 'Bernard',
    'lucas@miageconnect.test',
    'Interesse par Python et analyse de donnees.',
    'Université Paris Nanterre'

    UNION ALL SELECT 'Emma', 'Petit',
    'emma@miageconnect.test',
    'Interessee par le developpement web.',
    'Université Paris Nanterre'

    UNION ALL SELECT 'Hugo', 'Robert',
    'hugo@miageconnect.test',
    'Interesse par les statistiques et le machine learning.',
    'Université Paris Nanterre'

    UNION ALL SELECT 'Lea', 'Moreau',
    'lea@miageconnect.test',
    'Interessee par la gestion de projet et les bases de donnees.',
    'Université Paris Nanterre'

    UNION ALL SELECT 'Nathan', 'Simon',
    'nathan@miageconnect.test',
    'Interesse par Java et le developpement backend.',
    'Université de Bordeaux'

    UNION ALL SELECT 'Chloe', 'Laurent',
    'chloe@miageconnect.test',
    'Interessee par Python et les statistiques.',
    'Université de Bordeaux'

    UNION ALL SELECT 'Gabriel', 'Michel',
    'gabriel@miageconnect.test',
    'Interesse par SQL et la modelisation.',
    'Université de Bordeaux'

    UNION ALL SELECT 'Ines', 'Garcia',
    'ines@miageconnect.test',
    'Interessee par le frontend et le developpement web.',
    'Université de Bordeaux'

    UNION ALL SELECT 'Adam', 'David',
    'adam@miageconnect.test',
    'Interesse par la gestion de projet.',
    'Université de Bordeaux'

    UNION ALL SELECT 'Sarah', 'Roux',
    'sarah@miageconnect.test',
    'Interessee par Java et les bases de donnees.',
    'Université Jean Moulin Lyon 3'

    UNION ALL SELECT 'Thomas', 'Vincent',
    'thomas@miageconnect.test',
    'Interesse par Python et le machine learning.',
    'Université Jean Moulin Lyon 3'

    UNION ALL SELECT 'Jade', 'Fournier',
    'jade@miageconnect.test',
    'Interessee par les statistiques et les donnees.',
    'Université Jean Moulin Lyon 3'

    UNION ALL SELECT 'Louis', 'Morel',
    'louis@miageconnect.test',
    'Interesse par le developpement web.',
    'Université Jean Moulin Lyon 3'

    UNION ALL SELECT 'Mia', 'Girard',
    'mia@miageconnect.test',
    'Interessee par la gestion de projet et le travail en equipe.',
    'Université Jean Moulin Lyon 3'

    UNION ALL SELECT 'Ethan', 'Andre',
    'ethan@miageconnect.test',
    'Interesse par SQL et Java.',
    'Université de Lille'

    UNION ALL SELECT 'Manon', 'Lefevre',
    'manon@miageconnect.test',
    'Interessee par Python et analyse de donnees.',
    'Université de Lille'

    UNION ALL SELECT 'Noah', 'Mercier',
    'noah@miageconnect.test',
    'Interesse par le backend et les systemes information.',
    'Université de Lille'

    UNION ALL SELECT 'Camille', 'Dupont',
    'camille@miageconnect.test',
    'Interessee par les statistiques et le machine learning.',
    'Université de Lille'

    UNION ALL SELECT 'Raphael', 'Lambert',
    'raphael@miageconnect.test',
    'Interesse par le developpement web et la communication.',
    'Université de Lille'
) e
JOIN universite u ON u.nom = e.universite
JOIN formation f ON f.universite_id = u.id
                 AND f.nom = 'MIAGE'
                 AND f.niveau = 'Master 1';

-- ==========================================
-- 6. MATIERES DES ETUDIANTS
-- ==========================================

INSERT INTO etudiant_matiere (etudiant_id, matiere_id, niveau)

SELECT e.id, m.id, x.niveau
FROM (
    SELECT 'alice@miageconnect.test' email, 'SQL' matiere, 'Avance' niveau
    UNION ALL SELECT 'alice@miageconnect.test', 'Java', 'Intermediaire'
    UNION ALL SELECT 'alice@miageconnect.test', 'Algorithmique', 'Intermediaire'

    UNION ALL SELECT 'lucas@miageconnect.test', 'Python', 'Avance'
    UNION ALL SELECT 'lucas@miageconnect.test', 'Statistiques', 'Avance'
    UNION ALL SELECT 'lucas@miageconnect.test', 'SQL', 'Debutant'

    UNION ALL SELECT 'emma@miageconnect.test', 'Developpement web', 'Avance'
    UNION ALL SELECT 'emma@miageconnect.test', 'Java', 'Intermediaire'

    UNION ALL SELECT 'hugo@miageconnect.test', 'Statistiques', 'Avance'
    UNION ALL SELECT 'hugo@miageconnect.test', 'Python', 'Intermediaire'

    UNION ALL SELECT 'lea@miageconnect.test', 'SQL', 'Intermediaire'
    UNION ALL SELECT 'lea@miageconnect.test', 'Gestion de projet', 'Avance'

    UNION ALL SELECT 'nathan@miageconnect.test', 'Java', 'Avance'
    UNION ALL SELECT 'nathan@miageconnect.test', 'SQL', 'Intermediaire'

    UNION ALL SELECT 'chloe@miageconnect.test', 'Python', 'Avance'
    UNION ALL SELECT 'chloe@miageconnect.test', 'Statistiques', 'Avance'

    UNION ALL SELECT 'gabriel@miageconnect.test', 'SQL', 'Avance'
    UNION ALL SELECT 'gabriel@miageconnect.test', 'Systemes information', 'Intermediaire'

    UNION ALL SELECT 'ines@miageconnect.test', 'Developpement web', 'Avance'
    UNION ALL SELECT 'ines@miageconnect.test', 'Java', 'Debutant'

    UNION ALL SELECT 'adam@miageconnect.test', 'Gestion de projet', 'Avance'
    UNION ALL SELECT 'adam@miageconnect.test', 'Systemes information', 'Intermediaire'

    UNION ALL SELECT 'sarah@miageconnect.test', 'Java', 'Avance'
    UNION ALL SELECT 'sarah@miageconnect.test', 'SQL', 'Avance'

    UNION ALL SELECT 'thomas@miageconnect.test', 'Python', 'Avance'
    UNION ALL SELECT 'thomas@miageconnect.test', 'Statistiques', 'Intermediaire'

    UNION ALL SELECT 'jade@miageconnect.test', 'Statistiques', 'Avance'
    UNION ALL SELECT 'jade@miageconnect.test', 'Python', 'Intermediaire'

    UNION ALL SELECT 'louis@miageconnect.test', 'Developpement web', 'Avance'
    UNION ALL SELECT 'louis@miageconnect.test', 'Algorithmique', 'Intermediaire'

    UNION ALL SELECT 'mia@miageconnect.test', 'Gestion de projet', 'Avance'
    UNION ALL SELECT 'mia@miageconnect.test', 'Systemes information', 'Intermediaire'

    UNION ALL SELECT 'ethan@miageconnect.test', 'SQL', 'Avance'
    UNION ALL SELECT 'ethan@miageconnect.test', 'Java', 'Intermediaire'

    UNION ALL SELECT 'manon@miageconnect.test', 'Python', 'Avance'
    UNION ALL SELECT 'manon@miageconnect.test', 'Statistiques', 'Avance'

    UNION ALL SELECT 'noah@miageconnect.test', 'Java', 'Avance'
    UNION ALL SELECT 'noah@miageconnect.test', 'Systemes information', 'Avance'

    UNION ALL SELECT 'camille@miageconnect.test', 'Statistiques', 'Avance'
    UNION ALL SELECT 'camille@miageconnect.test', 'Python', 'Avance'

    UNION ALL SELECT 'raphael@miageconnect.test', 'Developpement web', 'Avance'
    UNION ALL SELECT 'raphael@miageconnect.test', 'Gestion de projet', 'Intermediaire'
) x
JOIN etudiant e ON e.email = x.email
JOIN matiere m ON m.nom = x.matiere;

-- ==========================================
-- 7. COMPETENCES DES ETUDIANTS
-- ==========================================

INSERT INTO etudiant_competence (etudiant_id, competence_id, niveau)

SELECT e.id, c.id, x.niveau
FROM (
    SELECT 'alice@miageconnect.test' email, 'Developpement backend' competence, 'Avance' niveau
    UNION ALL SELECT 'alice@miageconnect.test', 'Modelisation SQL', 'Avance'
    UNION ALL SELECT 'alice@miageconnect.test', 'Travail en equipe', 'Intermediaire'

    UNION ALL SELECT 'lucas@miageconnect.test', 'Analyse de donnees', 'Avance'
    UNION ALL SELECT 'lucas@miageconnect.test', 'Machine Learning', 'Intermediaire'

    UNION ALL SELECT 'emma@miageconnect.test', 'Developpement frontend', 'Avance'
    UNION ALL SELECT 'emma@miageconnect.test', 'Travail en equipe', 'Avance'

    UNION ALL SELECT 'hugo@miageconnect.test', 'Analyse de donnees', 'Avance'
    UNION ALL SELECT 'hugo@miageconnect.test', 'Machine Learning', 'Avance'

    UNION ALL SELECT 'lea@miageconnect.test', 'Modelisation SQL', 'Intermediaire'
    UNION ALL SELECT 'lea@miageconnect.test', 'Gestion de projet', 'Avance'

    UNION ALL SELECT 'nathan@miageconnect.test', 'Developpement backend', 'Avance'
    UNION ALL SELECT 'nathan@miageconnect.test', 'Travail en equipe', 'Intermediaire'

    UNION ALL SELECT 'chloe@miageconnect.test', 'Analyse de donnees', 'Avance'
    UNION ALL SELECT 'chloe@miageconnect.test', 'Machine Learning', 'Avance'

    UNION ALL SELECT 'gabriel@miageconnect.test', 'Modelisation SQL', 'Avance'
    UNION ALL SELECT 'gabriel@miageconnect.test', 'Gestion de projet', 'Intermediaire'

    UNION ALL SELECT 'ines@miageconnect.test', 'Developpement frontend', 'Avance'
    UNION ALL SELECT 'ines@miageconnect.test', 'Communication', 'Avance'

    UNION ALL SELECT 'adam@miageconnect.test', 'Gestion de projet', 'Avance'
    UNION ALL SELECT 'adam@miageconnect.test', 'Communication', 'Intermediaire'

    UNION ALL SELECT 'sarah@miageconnect.test', 'Developpement backend', 'Avance'
    UNION ALL SELECT 'sarah@miageconnect.test', 'Modelisation SQL', 'Avance'

    UNION ALL SELECT 'thomas@miageconnect.test', 'Machine Learning', 'Avance'
    UNION ALL SELECT 'thomas@miageconnect.test', 'Analyse de donnees', 'Avance'

    UNION ALL SELECT 'jade@miageconnect.test', 'Analyse de donnees', 'Avance'
    UNION ALL SELECT 'jade@miageconnect.test', 'Communication', 'Intermediaire'

    UNION ALL SELECT 'louis@miageconnect.test', 'Developpement frontend', 'Avance'
    UNION ALL SELECT 'louis@miageconnect.test', 'Travail en equipe', 'Avance'

    UNION ALL SELECT 'mia@miageconnect.test', 'Gestion de projet', 'Avance'
    UNION ALL SELECT 'mia@miageconnect.test', 'Communication', 'Avance'

    UNION ALL SELECT 'ethan@miageconnect.test', 'Modelisation SQL', 'Avance'
    UNION ALL SELECT 'ethan@miageconnect.test', 'Developpement backend', 'Intermediaire'

    UNION ALL SELECT 'manon@miageconnect.test', 'Analyse de donnees', 'Avance'
    UNION ALL SELECT 'manon@miageconnect.test', 'Machine Learning', 'Intermediaire'

    UNION ALL SELECT 'noah@miageconnect.test', 'Developpement backend', 'Avance'
    UNION ALL SELECT 'noah@miageconnect.test', 'Gestion de projet', 'Intermediaire'

    UNION ALL SELECT 'camille@miageconnect.test', 'Machine Learning', 'Avance'
    UNION ALL SELECT 'camille@miageconnect.test', 'Communication', 'Intermediaire'

    UNION ALL SELECT 'raphael@miageconnect.test', 'Developpement frontend', 'Avance'
    UNION ALL SELECT 'raphael@miageconnect.test', 'Communication', 'Avance'
) x
JOIN etudiant e ON e.email = x.email
JOIN competence c ON c.nom = x.competence;

COMMIT;