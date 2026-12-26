-- StudentConnect : enrichissement des données de test
-- MySQL 8.0+
-- Utilise uniquement les tables existantes. Aucune table (temporaire ou permanente) n'est créée.
-- Les données déjà présentes ne sont ni supprimées ni remplacées.
-- Les INSERT IGNORE rendent le script réexécutable sans ajouter les mêmes lignes.

USE miage_connect;
START TRANSACTION;

-- 1) Formations supplémentaires dans les universités déjà présentes.
-- Les 4 formations MIAGE Master 1 existantes sont conservées.
INSERT IGNORE INTO formation (universite_id, nom, niveau, description)
SELECT u.id, f.nom, f.niveau, f.description
FROM universite AS u
CROSS JOIN (
    SELECT 'MIAGE Licence 3' AS nom, 'Licence 3' AS niveau,
           'Formation en méthodes informatiques appliquées à la gestion des entreprises' AS description
    UNION ALL
    SELECT 'MIAGE Master 2', 'Master 2',
           'Formation avancée en systèmes d''information, gestion de projet et informatique'
    UNION ALL
    SELECT 'Informatique Master 1', 'Master 1',
           'Formation en informatique, développement logiciel et systèmes'
) AS f;

-- 2) Matières supplémentaires. Les noms déjà présents sont ignorés.
INSERT IGNORE INTO matiere (nom, `description`) VALUES
('SQL','Bases de données relationnelles'),
('Java','Programmation orientée objet'),
('Python','Programmation Python'),
('Statistiques','Analyse statistique'),
('Gestion de projet','Organisation et pilotage'),
('Systèmes d''information','Conception des systèmes d''information'),
('Algorithmique','Algorithmes et structures de données'),
('Développement web','Développement frontend et backend'),
('Réseaux','Architecture et protocoles réseau'),
('Sécurité informatique','Cybersécurité et protection'),
('Intelligence artificielle','Fondements de l''intelligence artificielle'),
('Machine Learning','Apprentissage automatique'),
('Big Data','Traitement de données massives'),
('Analyse de données','Analyse et visualisation des données'),
('Comptabilité','Comptabilité générale'),
('Finance','Gestion financière'),
('Marketing','Marketing et stratégie'),
('Droit informatique','Cadre juridique du numérique'),
('Anglais professionnel','Communication professionnelle en anglais'),
('Modélisation des processus','Analyse des processus métier');

-- 3) Compétences supplémentaires. Les noms déjà présents sont ignorés.
INSERT IGNORE INTO competence (nom, categorie, `description`) VALUES
('Développement backend','Technique','Développement côté serveur'),
('Développement frontend','Technique','Développement des interfaces'),
('Analyse de données','Technique','Analyse et traitement des données'),
('Modélisation SQL','Technique','Conception de bases de données'),
('Machine Learning','Technique','Apprentissage automatique'),
('Communication','Transversale','Communication professionnelle'),
('Travail en équipe','Transversale','Collaboration en équipe'),
('Gestion de projet','Transversale','Organisation et pilotage de projets'),
('Java avancé','Technique','Développement Java avancé'),
('Programmation Python','Technique','Développement de scripts et applications Python'),
('Statistiques','Technique','Analyse statistique et probabilités'),
('Visualisation de données','Technique','Création de visualisations et tableaux de bord'),
('Cybersécurité','Technique','Notions de sécurité des systèmes'),
('Administration SQL','Technique','Administration et optimisation SQL'),
('Conception UML','Technique','Modélisation UML'),
('Tests logiciels','Technique','Tests unitaires et fonctionnels'),
('DevOps','Technique','Intégration et déploiement continus'),
('Cloud computing','Technique','Services et infrastructures cloud'),
('Gestion des risques','Transversale','Identification et suivi des risques'),
('Résolution de problèmes','Transversale','Analyse et résolution de problèmes'),
('Autonomie','Transversale','Organisation autonome du travail'),
('Rédaction technique','Transversale','Documentation technique'),
('Anglais','Transversale','Anglais professionnel'),
('Leadership','Transversale','Animation et coordination d''équipe'),
('Analyse métier','Transversale','Compréhension des besoins métier');

-- 4) Ajouter 5 étudiants de démonstration par formation.
-- Les 5 adresses sont propres à chaque formation et restent identiques à chaque exécution.
-- Les mots de passe sont NULL : ces comptes servent aux tests de données, pas à la connexion.
INSERT IGNORE INTO etudiant
    (formation_id, prenom, nom, email, password_hash, presentation, actif)
SELECT
    f.id,
    CASE n.n
        WHEN 1 THEN 'Camille'
        WHEN 2 THEN 'Thomas'
        WHEN 3 THEN 'Sarah'
        WHEN 4 THEN 'Yanis'
        ELSE 'Nina'
    END,
    CASE n.n
        WHEN 1 THEN 'Demo'
        WHEN 2 THEN 'Test'
        WHEN 3 THEN 'Martin'
        WHEN 4 THEN 'Bernard'
        ELSE 'Petit'
    END,
    CONCAT('demo.f', f.id, '.', n.n, '@miageconnect.test'),
    NULL,
    CONCAT('Etudiant de démonstration - formation ', f.nom, '.'),
    1
FROM formation AS f
CROSS JOIN (
    SELECT 1 AS n
    UNION ALL SELECT 2
    UNION ALL SELECT 3
    UNION ALL SELECT 4
    UNION ALL SELECT 5
) AS n;

-- 5) Inscrire chaque étudiant actif à au moins 7 matières.
-- La règle MOD répartit les matières différemment selon les étudiants.
-- Avec 20 matières, chaque étudiant reçoit environ 13 ou 14 matières.
INSERT IGNORE INTO etudiant_matiere (etudiant_id, matiere_id, niveau)
SELECT
    e.id,
    m.id,
    CASE WHEN MOD(e.id + m.id, 2) = 0 THEN 'Avancé' ELSE 'Intermédiaire' END
FROM etudiant AS e
CROSS JOIN matiere AS m
WHERE e.actif = 1
  AND MOD(e.id + m.id, 3) IN (0, 1);

-- 6) Associer plusieurs compétences à chaque étudiant actif.
-- La répartition varie selon l'étudiant.
INSERT IGNORE INTO etudiant_competence (etudiant_id, competence_id, niveau)
SELECT
    e.id,
    c.id,
    CASE WHEN MOD(e.id + c.id, 2) = 0 THEN 'Avancé' ELSE 'Intermédiaire' END
FROM etudiant AS e
CROSS JOIN competence AS c
WHERE e.actif = 1
  AND MOD(e.id + c.id, 3) IN (0, 1);

COMMIT;

-- 7) Vérifications : volumes principaux.
SELECT 'universite' AS table_name, COUNT(*) AS total FROM universite
UNION ALL
SELECT 'formation', COUNT(*) FROM formation
UNION ALL
SELECT 'etudiant', COUNT(*) FROM etudiant
UNION ALL
SELECT 'matiere', COUNT(*) FROM matiere
UNION ALL
SELECT 'competence', COUNT(*) FROM competence
UNION ALL
SELECT 'etudiant_matiere', COUNT(*) FROM etudiant_matiere
UNION ALL
SELECT 'etudiant_competence', COUNT(*) FROM etudiant_competence;

-- Vérifier le nombre de matières par étudiant actif.
SELECT e.id, e.prenom, e.nom, COUNT(em.matiere_id) AS nombre_matieres
FROM etudiant AS e
LEFT JOIN etudiant_matiere AS em ON em.etudiant_id = e.id
WHERE e.actif = 1
GROUP BY e.id, e.prenom, e.nom
ORDER BY nombre_matieres ASC, e.id ASC;
