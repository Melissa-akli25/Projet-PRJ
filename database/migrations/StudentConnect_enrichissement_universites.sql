-- StudentConnect : enrichissement des données de test
-- MySQL 8.0.46
-- Utilise uniquement les tables EXISTANTES. Aucun CREATE TABLE, même temporaire.
-- Aucune donnée existante n'est supprimée.
-- Les insertions sont conçues pour être relancées sans doublons.

USE miage_connect;
START TRANSACTION;

-- 1) Ajout d'universités françaises dans la table universite existante.
-- Les noms déjà présents sont ignorés. Aucun CREATE TABLE.
INSERT INTO universite (nom, ville, pays)
SELECT source.nom, source.ville, 'France'
FROM (
    SELECT 'Aix-Marseille Université' AS nom, 'Marseille' AS ville
    UNION ALL SELECT 'Avignon Université', 'Avignon'
    UNION ALL SELECT 'Université d''Angers', 'Angers'
    UNION ALL SELECT 'Université des Antilles', 'Pointe-à-Pitre'
    UNION ALL SELECT 'Université d''Artois', 'Arras'
    UNION ALL SELECT 'Université Bordeaux Montaigne', 'Pessac'
    UNION ALL SELECT 'Université Bourgogne Europe', 'Dijon'
    UNION ALL SELECT 'Université de Bretagne-Sud', 'Lorient'
    UNION ALL SELECT 'Université de Brest', 'Brest'
    UNION ALL SELECT 'Université Clermont Auvergne', 'Clermont-Ferrand'
    UNION ALL SELECT 'Université de Caen Normandie', 'Caen'
    UNION ALL SELECT 'Université de Corse Pasquale Paoli', 'Corte'
    UNION ALL SELECT 'Université de Guyane', 'Cayenne'
    UNION ALL SELECT 'Université de Haute-Alsace', 'Mulhouse'
    UNION ALL SELECT 'La Rochelle Université', 'La Rochelle'
    UNION ALL SELECT 'Le Mans Université', 'Le Mans'
    UNION ALL SELECT 'Université de Limoges', 'Limoges'
    UNION ALL SELECT 'Université de Lorraine', 'Nancy'
    UNION ALL SELECT 'Université de Montpellier', 'Montpellier'
    UNION ALL SELECT 'Université Paul-Valéry Montpellier 3', 'Montpellier'
    UNION ALL SELECT 'Université de Nîmes', 'Nîmes'
    UNION ALL SELECT 'Nantes Université', 'Nantes'
    UNION ALL SELECT 'Université de la Nouvelle-Calédonie', 'Nouméa'
    UNION ALL SELECT 'Université de la Polynésie française', 'Punaauia'
    UNION ALL SELECT 'Université de La Réunion', 'Saint-Denis'
    UNION ALL SELECT 'Université d''Orléans', 'Orléans'
    UNION ALL SELECT 'Université Paris Cité', 'Paris'
    UNION ALL SELECT 'Université Paris Dauphine - PSL', 'Paris'
    UNION ALL SELECT 'Université Paris-Panthéon-Assas', 'Paris'
    UNION ALL SELECT 'Université Paris 1 Panthéon-Sorbonne', 'Paris'
    UNION ALL SELECT 'Université Sorbonne Nouvelle', 'Paris'
    UNION ALL SELECT 'Sorbonne Université', 'Paris'
    UNION ALL SELECT 'Université Paris 8 Vincennes - Saint-Denis', 'Saint-Denis'
    UNION ALL SELECT 'Université Sorbonne Paris Nord', 'Villetaneuse'
    UNION ALL SELECT 'Université Paris-Est Créteil', 'Créteil'
    UNION ALL SELECT 'Université Gustave Eiffel', 'Champs-sur-Marne'
    UNION ALL SELECT 'Université Évry Paris-Saclay', 'Évry-Courcouronnes'
    UNION ALL SELECT 'Université Paris-Saclay', 'Gif-sur-Yvette'
    UNION ALL SELECT 'Université de Versailles Saint-Quentin-en-Yvelines', 'Guyancourt'
    UNION ALL SELECT 'Université de Pau et des Pays de l''Adour', 'Pau'
    UNION ALL SELECT 'Université de Perpignan Via Domitia', 'Perpignan'
    UNION ALL SELECT 'Université de Picardie Jules Verne', 'Amiens'
    UNION ALL SELECT 'Université de Poitiers', 'Poitiers'
    UNION ALL SELECT 'Université de Reims Champagne-Ardenne', 'Reims'
    UNION ALL SELECT 'Université de Rennes', 'Rennes'
    UNION ALL SELECT 'Université Rennes 2', 'Rennes'
    UNION ALL SELECT 'Université de Rouen Normandie', 'Rouen'
    UNION ALL SELECT 'Université Savoie Mont Blanc', 'Chambéry'
    UNION ALL SELECT 'Université de Strasbourg', 'Strasbourg'
    UNION ALL SELECT 'Université de Toulon', 'Toulon'
    UNION ALL SELECT 'Université de Toulouse', 'Toulouse'
    UNION ALL SELECT 'Université Toulouse - Jean Jaurès', 'Toulouse'
    UNION ALL SELECT 'Université Toulouse Capitole', 'Toulouse'
    UNION ALL SELECT 'Université Toulouse III - Paul Sabatier', 'Toulouse'
    UNION ALL SELECT 'Université de Tours', 'Tours'
    UNION ALL SELECT 'Université Jean Monnet', 'Saint-Étienne'
    UNION ALL SELECT 'Université Lumière Lyon 2', 'Lyon'
    UNION ALL SELECT 'Université Lyon 1 Claude Bernard', 'Villeurbanne'
    UNION ALL SELECT 'Université de technologie de Belfort-Montbéliard', 'Belfort'
    UNION ALL SELECT 'Université de technologie de Compiègne', 'Compiègne'
    UNION ALL SELECT 'Université de technologie de Troyes', 'Troyes'
    UNION ALL SELECT 'Université Polytechnique Hauts-de-France', 'Valenciennes'
    UNION ALL SELECT 'Université du Littoral Côte d''Opale', 'Dunkerque'
    UNION ALL SELECT 'Université Le Havre Normandie', 'Le Havre'
    UNION ALL SELECT 'CY Cergy Paris Université', 'Cergy'
    UNION ALL SELECT 'Université Marie et Louis Pasteur', 'Besançon'
    UNION ALL SELECT 'Université de Mayotte', 'Dembéni'
) AS source
WHERE NOT EXISTS (
    SELECT 1
    FROM universite AS u
    WHERE LOWER(TRIM(u.nom)) = LOWER(TRIM(source.nom))
);

-- 2) Ajouter trois formations complémentaires à chaque université.
-- La formation MIAGE Master 1 déjà présente est conservée.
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

-- 3) Matières supplémentaires. Les noms déjà présents sont ignorés.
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

-- 4) Compétences supplémentaires. Les noms déjà présents sont ignorés.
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

-- 5) Ajouter 5 étudiants de démonstration par formation.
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

-- 7) Inscrire chaque étudiant actif à au moins 7 matières.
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
