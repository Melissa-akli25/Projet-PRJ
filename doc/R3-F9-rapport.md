

# Avancement de la livraison v0.2.0 — F9 Évaluation de la gravité des blocages

Cette section présente les travaux réalisés par Daniel BADOYAN sur la fonctionnalité F9.

## 1. Objectif de la fonctionnalité

La fonctionnalité F9 évalue la **gravité des blocages** d'une université à partir des signalements publiés par les étudiants. Un blocage signalé par une seule personne pendant quelques minutes n'a pas la même importance qu'un blocage signalé par plusieurs étudiants pendant plusieurs heures : F9 transforme cette différence en un **score de 0 à 100**.

Elle repose sur trois idées simples :

- les signalements publiés d'une même université qui se suivent de près dans le temps décrivent **un seul blocage** ;
- la gravité dépend de **qui** signale (nombre de personnes différentes), de **depuis quand** (durée), des **confirmations** des autres étudiants et du fait que le blocage est **toujours en cours** ;
- le résultat est **expliqué** : chaque score est accompagné de ses raisons, écrites en français.

Exemple : des signalements à 8 h 00, 8 h 15, 8 h 30 et 9 h 00 forment un seul blocage de une heure, signalé par quatre personnes.

## 2. Modélisation et base de données

F9 **n'ajoute aucune table** : elle lit les données de F7 (signalements et confirmations) et de F1 (étudiants, formations, universités).

| Table | Rôle pour F9 |
|---|---|
| `signalement` (F7) | Signalements publiés : auteur, statut et date de publication |
| `signalement_confirmation` (F7) | Confirmations ; une confirmation est active si `date_retrait` est vide |
| `etudiant` (F1) | Relie l'auteur du signalement à sa formation |
| `formation` (F1) | Relie la formation à son université |
| `universite` (F1) | Université dont on évalue les blocages |

Les signalements de F7 ne contiennent pas de lieu. L'université d'un signalement est donc déduite de **l'auteur** : `signalement` → `etudiant` → `formation` → `universite`. Cela évite de modifier le modèle de F7.

Le script `database/f9_donnees_demo.sql` crée des signalements de démonstration pour la présentation : un blocage en cours et un blocage terminé pour Nanterre, un signalement isolé pour Bordeaux, aucun pour Lille. Il peut être relancé sans créer de doublons, car il supprime d'abord ses propres lignes (titres commençant par `[DEMO]`). Ses dates sont calculées par rapport à l'heure d'exécution.

**Point d'attention.** La connexion JDBC du projet utilise `serverTimezone=UTC` : l'application écrit et relit les dates de la base en UTC. Le script de démonstration utilise donc `UTC_TIMESTAMP(6)` et non `NOW(6)`. Avec `NOW(6)`, les dates de démonstration étaient décalées d'une heure par rapport aux signalements créés par l'application. L'adaptateur convertit enfin chaque date en instant avec le fuseau du serveur.

Les paramètres du calcul sont regroupés dans un objet `ParametresGravite`, avec des valeurs par défaut :

| Paramètre | Valeur par défaut | Rôle |
|---|---|---|
| `ecartMax` | 1 heure | Écart maximal entre deux signalements d'un même blocage |
| `auteursSaturation` | 6 personnes | Nombre de personnes à partir duquel ce critère est au maximum |
| `dureeSaturation` | 2 heures | Durée à partir de laquelle ce critère est au maximum |
| `confirmationsSaturation` | 5 confirmations | Nombre de confirmations à partir duquel ce critère est au maximum |

## 3. Algorithme : regroupement en blocages et score de gravité

### 3.1. Regroupement des signalements en blocages

Les signalements publiés d'une université sont triés par date de publication. Un nouveau blocage commence lorsque l'écart avec le signalement précédent **dépasse** `ecartMax`. Un écart exactement égal à `ecartMax` reste dans le même blocage.

Exemple avec `ecartMax` = 1 heure :

| Signalements | Résultat |
|---|---|
| 8 h 00, 8 h 15, 8 h 30, 9 h 00 | Un seul blocage, de 8 h 00 à 9 h 00 (1 heure) |
| 8 h 00, 8 h 15, 11 h 00 | Deux blocages : 8 h 00 à 8 h 15, puis 11 h 00 |

### 3.2. Calcul du score

Pour chaque blocage, le score est la somme de quatre critères pondérés. Chaque critère est **proportionnel** à sa valeur jusqu'à son seuil de saturation, puis plafonné.

| Critère | Poids | Maximum atteint à |
|---|---|---|
| Personnes différentes ayant signalé | 35 | 6 personnes |
| Durée entre le premier et le dernier signalement | 30 | 2 heures |
| Confirmations actives des autres étudiants | 20 | 5 confirmations |
| Blocage toujours en cours | 15 | Dernier signalement dans l'heure qui précède |

Le score est arrondi à l'entier et ne dépasse jamais 100. Il est ensuite converti en niveau :

| Score | Niveau |
|---|---|
| Moins de 25 | `FAIBLE` |
| De 25 à 49 | `MODERE` |
| De 50 à 74 | `ELEVE` |
| 75 et plus | `CRITIQUE` |

Exemple : 4 personnes, 1 heure, aucune confirmation, blocage en cours.

`4/6 × 35 = 23,3` + `1 h / 2 h × 30 = 15` + `0` + `15` = 53,3, soit un score de **53** (niveau `ELEVE`).

### 3.3. Justification des résultats

Chaque évaluation renvoie une liste de raisons, par exemple « 4 personnes différentes ont signalé ce blocage », « Blocage signalé depuis 1 h 03 », « 3 confirmations » et « Blocage toujours en cours ». Lorsque le dernier signalement est ancien, la raison devient « Aucun signalement récent : le blocage semble terminé ». L'utilisateur voit donc pourquoi un blocage est jugé grave.

### 3.4. Complexité et alternatives

Avec n le nombre de signalements publiés d'une université :

| Opération | Complexité | Explication |
|---|---|---|
| Regroupement en blocages | O(n log n) | Tri des signalements, puis un seul parcours |
| Évaluation d'un blocage | O(m) | Un parcours de ses m signalements, avec un ensemble (`Set`) pour compter les personnes différentes |
| Évaluation de tous les blocages | O(n) | La somme des m est égale à n |
| Lecture en base | 1 requête | Jointure et regroupement SQL : le nombre de confirmations de chaque signalement est calculé dans la même requête |

Mémoire : O(n). Le total de l'opération est donc en O(n log n), dominé par le tri.

Alternatives écartées :

- **Découper le temps en tranches fixes** (par exemple une tranche par heure) : un blocage à cheval sur deux tranches serait coupé en deux.
- **Regrouper les signalements en SQL** (fonctions de fenêtre) : les règles seraient liées à MySQL et plus difficiles à tester. L'approche retenue garde les règles dans des classes Java pures.
- **Compter les confirmations signalement par signalement**, comme le fait la liste de F7 : cela ferait une requête par signalement. F9 les compte toutes en une fois.

## 4. Règles métier

- Seuls les signalements **publiés**, avec une date de publication, sont pris en compte : les brouillons sont ignorés.
- Seules les confirmations **actives** (sans date de retrait) comptent.
- L'université d'un signalement est celle de la formation de son auteur.
- Un blocage contient au moins un signalement.
- Un écart strictement supérieur à `ecartMax` sépare deux blocages.
- Le score est compris entre 0 et 100 et correspond à un seul niveau.
- Une université sans signalement renvoie une liste vide (200).
- Une université inexistante renvoie une erreur 404.
- Un identifiant qui n'est pas un nombre renvoie une erreur 400.

## 5. Développement du backend et de l'API REST

Le backend est développé en Java 21 avec Spring Boot 4, Spring Data JPA et Hibernate. Le module `gravite` est indépendant, découpé en couches, et ne modifie aucun fichier de F7.

| Couche | Contenu | Rôle |
|---|---|---|
| `gravite/domain` | `Observation`, `Blocage`, `DetecteurBlocages`, `ParametresGravite`, `EvaluateurGravite`, `EvaluationGravite`, `NiveauGravite` | Règles métier en **Java pur**, sans Spring ni JPA |
| `gravite/application` | `ServiceGravite`, `SignalementsUniversite` (port), `SignalementPublie`, `BlocageEvalue`, `UniversiteIntrouvableException` | Cas d'usage : lit les signalements par le port, regroupe, évalue |
| `gravite/adapters` | `GraviteJpaRepository`, `LigneSignalement`, `SignalementsUniversiteJpa`, `GraviteConfiguration` | Lecture des tables de F7 et F1, assemblage du service |
| `gravite/adapters/web` | `GraviteController`, `BlocageDto` | API REST et traduction des erreurs en codes HTTP |

Le service dépend d'une **interface** (`SignalementsUniversite`) et ne connaît ni JPA ni les classes de F7. Seul l'adaptateur lit les entités de F7 (`Signalement`, `SignalementConfirmation`).

L'API ne renvoie jamais les entités JPA : elle renvoie un `BlocageDto` contenant `debut`, `derniereObservation`, `dureeMinutes`, `nombreSignalements`, `nombreAuteurs`, `confirmations`, `score`, `niveau` et `raisons`.

Les adresses de l'API (endpoints) sont les suivantes :

| Méthode | Endpoint | Rôle | Codes |
|---|---|---|---|
| GET | `/api/v1/universites/{universiteId}/blocages` | Lister les blocages d'une université avec leur gravité | 200, 400, 404 |

Les blocages sont renvoyés du plus ancien au plus récent. Les erreurs 404 renvoient un message JSON ; le gestionnaire d'erreurs ne s'applique qu'au contrôleur F9, pour ne pas modifier le comportement des autres fonctionnalités.

## 6. Développement du frontend

Une page React a été développée dans `frontend/src/gravite/` (`GravitePage.jsx`, `graviteApi.js`, `GravitePage.css`) et intégrée à la navigation principale par l'onglet **Gravité** dans `App.jsx`. Elle permet :

- de choisir l'université dans une liste alimentée par `GET /api/v1/universities` ;
- de consulter les blocages, du plus récent au plus ancien ;
- de voir pour chacun son niveau (couleur), son score avec une jauge, sa période et sa durée, le nombre de signalements, de personnes et de confirmations, ainsi que les raisons du score ;
- d'actualiser la liste, et de lire l'explication du calcul dans un encadré « Comment le score est-il calculé ? » ;
- de voir un message dédié pendant le chargement, en cas d'erreur et lorsqu'il n'y a aucun blocage.

La page a été testée de bout en bout sur le poste de développement (Windows) avec MySQL 8.0, le backend et le frontend lancés. Pour Nanterre, avec les données de démonstration, elle affiche deux blocages : un blocage `ELEVE` (score 66, 5 signalements, 4 personnes, 3 confirmations, en cours) et un blocage `FAIBLE` (score 15, terminé). Pour Lille, la liste est vide.

Ce test a aussi vérifié le lien avec F7 : un signalement créé par l'interface de F7 est pris en compte par le calcul de F9.

## 7. Tests et validation

Des tests unitaires automatisés ont été réalisés avec JUnit 5, Mockito et MockMvc. Ils s'exécutent **sans base de données**.

| Classe de test | Ce qui est vérifié | Tests |
|---|---|---|
| `BlocageTest` | Total des confirmations, refus d'un blocage vide, refus de confirmations négatives | 3 |
| `DetecteurBlocagesTest` | Regroupement par écart, écart égal au seuil, tri, blocages séparés | 8 |
| `EvaluateurGraviteTest` | Score selon les quatre critères, plafonnement, exemples chiffrés, raisons | 8 |
| `NiveauGraviteTest` | Conversion du score en niveau, valeurs limites, refus d'un score hors de 0 à 100 | 9 |
| `ServiceGraviteTest` | Évaluation d'une université, deux blocages, somme des confirmations, liste vide, université inconnue | 5 |
| `SignalementsUniversiteJpaTest` | Conversion des lignes en signalements publiés avec le fuseau du serveur, existence d'une université | 4 |
| `GraviteControllerTest` | Requêtes HTTP : codes 200, 400 et 404, JSON renvoyé | 4 |

Commande : `.\mvnw.cmd test -Dtest="*Gravite*Test,*Blocage*Test,SignalementsUniversiteJpaTest"` (dans `backend/`).

**Résultat des tests sur le poste local : 41 tests exécutés, 0 échec et 0 erreur.**

La requête JPQL de l'adaptateur n'est pas couverte par un test automatique, car le projet n'a pas de base de test embarquée. Elle a été validée au démarrage de l'application (Spring Data contrôle les requêtes) et par des appels réels sur MySQL. Les codes 400 et 404 sont vérifiés par les tests `MockMvc`.

## 8. Gestion du code et intégration continue

Le développement de F9 est réalisé sur la branche :

`feature/F9-gravite-blocages`

Les modifications ont été enregistrées dans plusieurs commits (regroupement, score et niveaux, confirmations par observation, service, adaptateur, contrôleur, page React, script de démonstration) et publiées sur le dépôt GitHub.

F9 lit les entités de F7, qui n'étaient pas encore dans `main` : la branche de F7 a été fusionnée dans la branche de F9. Cette fusion a provoqué un conflit dans `frontend/src/App.jsx`, résolu en conservant les onglets Équivalences, Espaces de travail, Ressources et Signalements, auxquels s'ajoute Gravité.

Un correctif de F4 est inclus : l'API des ressources est maintenant appelée par le proxy de Vite (adresse relative), ce qui supprime l'erreur CORS lors de l'ajout d'une ressource.

La Pull Request vers `main` reste à ouvrir.

## 9. État d'avancement de F9

| Élément | État |
|---|---|
| Regroupement des signalements en blocages | Réalisé |
| Score, niveaux et raisons | Réalisés |
| Service et port de lecture des signalements | Réalisés |
| Adaptateur JPA (lecture de F7 et F1) | Réalisé |
| API REST et gestion des erreurs | Réalisées |
| Tests unitaires automatisés | 41 tests réussis sur le poste local |
| Script de données de démonstration | Réalisé |
| Interface React | Réalisée et intégrée dans la navigation |
| Test de bout en bout avec MySQL | Réalisé sur le poste local |
| Pull Request GitHub | À ouvrir |
| Fusion dans `main` | À faire après la fusion de F7 |
| Test d'intégration automatique de la requête JPQL | À réaliser |
| Lieu précis du blocage (bâtiment, campus) | À réaliser |
| Paramètres de calcul modifiables sans recompilation | À réaliser |
| Lien avec F8 (analyse) et F10 (statuts) | À réaliser (équipe) |
| Authentification commune | À réaliser (équipe) |

La fonctionnalité F9 dispose d'une première version complète : regroupement des signalements en blocages, score expliqué, API et page React, couverts par 41 tests automatisés et un test de bout en bout avec MySQL. Les prochaines étapes portent sur l'ouverture de la Pull Request, un test d'intégration de la requête, une précision du lieu des blocages (aujourd'hui limité à l'université de l'auteur) et le lien avec les fonctionnalités F8 et F10.
