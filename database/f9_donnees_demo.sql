USE miage_connect;

DELETE c FROM signalement_confirmation c
JOIN signalement s ON s.id = c.signalement_id
WHERE s.titre LIKE '[DEMO]%';
DELETE FROM signalement WHERE titre LIKE '[DEMO]%';

SET @n1 = (SELECT e.id FROM etudiant e JOIN formation f ON f.id = e.formation_id WHERE f.universite_id = 1 ORDER BY e.id LIMIT 1 OFFSET 0);
SET @n2 = (SELECT e.id FROM etudiant e JOIN formation f ON f.id = e.formation_id WHERE f.universite_id = 1 ORDER BY e.id LIMIT 1 OFFSET 1);
SET @n3 = (SELECT e.id FROM etudiant e JOIN formation f ON f.id = e.formation_id WHERE f.universite_id = 1 ORDER BY e.id LIMIT 1 OFFSET 2);
SET @n4 = (SELECT e.id FROM etudiant e JOIN formation f ON f.id = e.formation_id WHERE f.universite_id = 1 ORDER BY e.id LIMIT 1 OFFSET 3);
SET @n5 = (SELECT e.id FROM etudiant e JOIN formation f ON f.id = e.formation_id WHERE f.universite_id = 1 ORDER BY e.id LIMIT 1 OFFSET 4);
SET @b1 = (SELECT e.id FROM etudiant e JOIN formation f ON f.id = e.formation_id WHERE f.universite_id = 2 ORDER BY e.id LIMIT 1 OFFSET 0);

INSERT INTO signalement (auteur_etudiant_id, titre, description, statut, date_creation, date_publication) VALUES
(@n5, '[DEMO] Nanterre matin 1', 'Barrage devant le hall A', 'PUBLIE', UTC_TIMESTAMP(6) - INTERVAL 330 MINUTE, UTC_TIMESTAMP(6) - INTERVAL 330 MINUTE),
(@n2, '[DEMO] Nanterre matin 2', 'Barrage toujours en place hall A', 'PUBLIE', UTC_TIMESTAMP(6) - INTERVAL 315 MINUTE, UTC_TIMESTAMP(6) - INTERVAL 315 MINUTE),
(@n1, '[DEMO] Nanterre actuel 1', 'Acces bloque entree principale', 'PUBLIE', UTC_TIMESTAMP(6) - INTERVAL 70 MINUTE, UTC_TIMESTAMP(6) - INTERVAL 70 MINUTE),
(@n2, '[DEMO] Nanterre actuel 2', 'Poubelles et chaises devant les portes', 'PUBLIE', UTC_TIMESTAMP(6) - INTERVAL 55 MINUTE, UTC_TIMESTAMP(6) - INTERVAL 55 MINUTE),
(@n3, '[DEMO] Nanterre actuel 3', 'Impossible de rentrer batiment B', 'PUBLIE', UTC_TIMESTAMP(6) - INTERVAL 40 MINUTE, UTC_TIMESTAMP(6) - INTERVAL 40 MINUTE),
(@n4, '[DEMO] Nanterre actuel 4', 'Toujours bloque cote parking', 'PUBLIE', UTC_TIMESTAMP(6) - INTERVAL 10 MINUTE, UTC_TIMESTAMP(6) - INTERVAL 10 MINUTE),
(@b1, '[DEMO] Bordeaux 1', 'Entree campus filtree', 'PUBLIE', UTC_TIMESTAMP(6) - INTERVAL 20 MINUTE, UTC_TIMESTAMP(6) - INTERVAL 20 MINUTE);

INSERT INTO signalement_confirmation (signalement_id, etudiant_id, date_confirmation)
SELECT s.id, @n5, UTC_TIMESTAMP(6) - INTERVAL 60 MINUTE FROM signalement s WHERE s.titre = '[DEMO] Nanterre actuel 1';
INSERT INTO signalement_confirmation (signalement_id, etudiant_id, date_confirmation)
SELECT s.id, @n3, UTC_TIMESTAMP(6) - INTERVAL 45 MINUTE FROM signalement s WHERE s.titre = '[DEMO] Nanterre actuel 1';
INSERT INTO signalement_confirmation (signalement_id, etudiant_id, date_confirmation)
SELECT s.id, @n5, UTC_TIMESTAMP(6) - INTERVAL 30 MINUTE FROM signalement s WHERE s.titre = '[DEMO] Nanterre actuel 2';