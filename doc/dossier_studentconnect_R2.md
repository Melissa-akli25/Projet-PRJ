---
title: "StudentConnect"
subtitle: "Dossier de projet — M1 MIAGE Apprentissage — v0.1.0-SNAPSHOT"
author:
  - Yasmine HADDAG, Melissa AKLI, Kenza CHAHNAZ, Daniel BADOYAN, Hélios LOTT
date: 1 décembre 2026
---

<!--
  Dossier de projet : évolue à chaque livraison.
  Compilation : make -C doc (pandoc + WeasyPrint ; mise en page dans style.css)
  Les commentaires HTML comme celui-ci n'apparaissent pas dans le PDF.
-->

# Équipe, comptes développeurs et dépôt

| Membre | Compte GitHub | Email des commits (`git config user.email`) |
|----------------------------|------------------------------|-----------------------------------------|
| Yasmine HADDAG | [`@yasminehdg`](https://github.com/yasminehdg) | `email`(haddagyasmine9@gmail.com) |
| Melissa AKLI | [`@Melissa-akli25`](https://github.com/Melissa-akli25) | `email`(melissa.akli2025@gmail.com) |
| Kenza CHAHNAZ | [`@0Kenza0`](https://github.com/0Kenza0) | `email`(kenzachahnaz@outlook.fr) |
| Daniel BADOYAN | [`@DanielBadoyan`](https://github.com/DanielBadoyan) | `email`(43003965@parisnanterre.fr) |
| Hélios LOTT | [`@helioslt`](https://github.com/helioslt) | `email`(helioslott@gmail.com) |

Chaque membre a vérifié que son email Git est associé à son compte GitHub, pour que ses commits lui soient bien attribués. **Dépôt** : <https://github.com/Melissa-akli25/Projet-PRJ> · **page de projet** : à compléter.

# Projet et caractère innovant

### Le problème

L'idée de **StudentConnect** est née de la situation rencontrée à l'Université Paris Nanterre, notamment des blocages et des perturbations qui ont pu empêcher le déroulement normal des enseignements et entraîner des changements d'organisation, comme le passage de certains cours à distance. Dans ces périodes, les étudiants peuvent rencontrer plusieurs difficultés : suivre les informations, trouver des espaces où travailler, accéder à des ressources utiles, continuer à réviser et travailler avec d'autres étudiants.

**StudentConnect** est une plateforme d'entraide et d'organisation destinée aux étudiants. Elle vise à faciliter la continuité du travail universitaire en regroupant plusieurs services : mise en relation entre étudiants de différentes universités, recherche de matières équivalentes, recherche d'espaces de travail, partage de ressources pédagogiques autorisées, demandes d'entraide et signalement des difficultés rencontrées à l'université.

### Ce qui est innovant

**Une réponse à une situation concrète** Le projet part des difficultés observées à Nanterre et cherche à apporter des solutions pratiques lorsque les cours ou l'organisation universitaire sont perturbés.

**Une ouverture interuniversitaire** La mise en relation ne se limite pas aux étudiants d'un même établissement. Elle peut s'appuyer sur les formations, les matières et les compétences pour identifier des étudiants qui travaillent sur des contenus proches.

**Des fonctionnalités qui produisent un résultat** L'application ne se limite pas à publier et consulter des informations : elle compare des matières, calcule des correspondances, regroupe des signalements, évalue leur priorité et oriente les demandes d'entraide.

**Des ressources partagées dans le respect du droit d'auteur** Les étudiants peuvent partager leurs propres fiches de révision et référencer des ressources accessibles publiquement, en indiquant leur source. Les documents protégés ne sont pas reproduits ni redistribués sans autorisation.

### Ce qui différencie StudentConnect

Les plateformes universitaires permettent de consulter des informations, d'accéder à des ressources ou de suivre ses cours. StudentConnect souhaite aller plus loin en combinant l'entraide entre étudiants, le partage de ressources et le suivi des difficultés universitaires.

L'objectif n'est donc pas seulement de faciliter l'accès aux informations, mais de *permettre aux étudiants de s'entraider, de maintenir la continuité de leurs études et de trouver des solutions ensemble, même entre différentes universités*.

# Scénarios d'usage

1. En tant qu'étudiant de Nanterre, je renseigne ma formation, mes matières et mes compétences. L'application me propose des étudiants d'autres universités qui suivent des matières ou des formations similaires, grâce à un matching multicritère.

2. En tant qu'étudiant qui recherche un équivalent à une matière, je renseigne son intitulé et son contenu. L'application compare les programmes renseignés et identifie les matières similaires dans d'autres universités.

3. En tant qu'étudiant qui ne peut pas travailler chez lui, je recherche une bibliothèque ou un espace de travail. L'application filtre les lieux selon ma localisation, les horaires et les équipements disponibles.

4. En tant qu'étudiant qui souhaite aider les autres, je publie une fiche de révision que j'ai créée ou je référence un lien vers une ressource publique. Les autres étudiants peuvent retrouver cette ressource par matière et par catégorie.

5. En tant qu'étudiant bloqué sur une matière, je publie une demande d'entraide. L'application permet de décrire ma difficulté et de l'associer à une matière et à des compétences recherchées.

6. En tant qu'étudiant qui souhaite réviser avec d'autres personnes, je renseigne mon niveau, mes matières et mes objectifs. L'application peut constituer un groupe de travail selon ces critères.

7. En tant qu'étudiant confronté à un blocage universitaire, je consulte un signalement déjà publié et je confirme que je rencontre le même problème. Le nombre de confirmations permet de mieux identifier les difficultés partagées.

8. En tant qu'étudiant qui consulte les signalements, je souhaite retrouver les déclarations qui concernent un même problème. L'application analyse les textes et regroupe les signalements similaires.

# Plan feature

Une feature a un effet sur **la BD, le back, l'API REST et le front**. Chaque feature est portée par **une seule personne** et repose sur **un algorithme** identifié.

| Version | Yasmine | Melissa | Kenza | Daniel | Hélios |
|-----|---------|---------|---------|---------|---------|
| **v0.1.0** 24/11 | F3 Recherche d'espaces de travail — filtrage multicritère | F1 Matching interuniversitaire — matching multicritère | F2 Équivalence des matières entre universités — calcul de similarité | F4 Partage de ressources pédagogiques — gestion et catégorisation des ressources | F5 Gestion des demandes d'entraide — gestion des demandes et des compétences associées |
| **v0.2.0** 08/12 | F8 Analyse des signalements universitaires — analyse textuelle et classification | F6 Constitution de groupes de travail — répartition multicritère | F7 Confirmation des blocages — comptabilisation des confirmations | F9 Évaluation de la gravité des blocages — système de scoring | F10 Suivi des signalements — gestion des statuts et historique |
| **v1.0.0** 19/01 | F13 Alertes automatiques par e-mail — déclenchement automatique des notifications | F11 Recommandation personnalisée de ressources — système de recommandation par score | F12 Planification intelligente des révisions — algorithme d'ordonnancement | F14 Répartition des demandes d'entraide — affectation multicritère | F15 Tableau de bord des difficultés étudiantes — analyse statistique et visualisation |

# Architecture

Le front transmet les demandes à l'API REST. Le back exécute les règles métier et les algorithmes, accède à la base de données, puis renvoie les résultats au front au format JSON. L'API REST est intégrée à l'application Spring Boot.

| Couche | Choix | Remarques |
|--|-----|-----|
| Front | React, JavaScript, HTML/CSS, Vite | Interface web ; le frontend consomme l'API REST ; dossier `frontend/`. |
| API REST | Spring Web (Spring Boot) | Échanges HTTP et JSON ; endpoint de matching exposé sous `/api/v1/matching`. |
| Back | Java 21, Spring Boot, Spring Data JPA, Hibernate | Règles métier, accès aux données et algorithme de matching ; dossier `backend/`. |
| BD | MySQL 8 | Base `miage_connect` ; tables créées manuellement avec MySQL Workbench pour cette première version. |
| Tests | JUnit 5, Mockito, Maven | Tests unitaires de l'algorithme et du service ; exécution avec `mvn test`. |
| Intégration continue | GitHub Actions | Workflow `.github/workflows/ci.yml` : installation de Java 21 et exécution des tests Maven du backend. |
| Gestion de versions | Git et GitHub | Développement sur des branches dédiées et commits publiés sur le dépôt distant. |

**Éléments prévus mais non encore opérationnels dans cette version :**
- Flyway : la dépendance est prévue dans le projet, mais les migrations ne sont pas encore utilisées. Elles ont été temporairement désactivées, car le schéma MySQL a été créé manuellement.
- OpenAPI / Swagger UI : la documentation interactive de l'API reste à mettre en place.
- JaCoCo et SonarCloud : la mesure de couverture et l'analyse de qualité restent à intégrer.
- Docker Compose : la conteneurisation de la base et de l'application reste à réaliser.
- H2 : son utilisation pour les tests d'intégration n'est pas encore mise en place.

**Qualité du code.** Les principes retenus pour le projet restent :
- **Clean Code** : noms métier explicites, fonctions courtes, pas de duplication, commentaires qui expliquent le *pourquoi* ;
- **SOLID**, objets valeur immuables et invariants vérifiés à la construction ;
- **design patterns** quand ils servent, nommés dans les fiches de features ;
- conventions **REST** et règles de sécurité **OWASP** ;
- *quality gate* SonarCloud à mettre en place.

# Démarche pour chaque feature

Les étapes s'enchaînent **dans cet ordre, sans en sauter** : on ne commence une étape que lorsque la précédente est terminée.

| Étape | Ce qu'on fait | Terminé quand |
|--|--------|-----|
| 1. Idéation | Besoin et scénario ; **algorithme retenu**, complexité, alternatives ; impact sur le schéma et l'API ; critères d'acceptation. Issue + fiche `doc/features/`. | La fiche est validée par un autre membre. |
| 2. Back | Modèle de données ; domaine et règles métier ; services ; adaptateurs de persistance. Les migrations Flyway sont à intégrer. | Le code compile et les règles métier sont vérifiées. |
| 3. Tests | Tests unitaires des algorithmes et des services ; tests d'intégration de la persistance à compléter. | La compilation et les tests passent ; chaque critère d'acceptation est couvert. |
| 4. API REST | Endpoints `/api/v1`, DTO, gestion des erreurs et documentation OpenAPI. | Endpoints testés et documentation consultable. |
| 5. Front | Développement des interfaces React qui consomment uniquement l'API REST. | Scénario jouable de bout en bout ; PR relue ; fiche complétée. |

# Avancement de la livraison v0.1.0 — F1 Matching interuniversitaire

Cette section présente les travaux réalisés par Melissa AKLI sur la fonctionnalité F1.

## 1. Objectif de la fonctionnalité

La fonctionnalité F1 vise à mettre en relation des étudiants appartenant à des universités différentes, en fonction de leurs similitudes académiques.

Le matching repose sur trois critères :
- La formation suivie ;
- Les matières étudiées ;
- Les compétences possédées.

L'objectif est de proposer des étudiants ayant des profils académiques proches afin de faciliter les échanges et le travail collaboratif entre universités.

## 2. Modélisation et base de données

La base de données MySQL `miage_connect` contient les tables nécessaires au matching :

| Table | Rôle |
|---|---|
| `universite` | Informations sur les universités |
| `formation` | Formations proposées par les universités |
| `etudiant` | Profils des étudiants |
| `matiere` | Matières étudiées |
| `etudiant_matiere` | Association entre étudiants et matières |
| `competence` | Compétences disponibles |
| `etudiant_competence` | Association entre étudiants et compétences |

L'étudiant constitue l'entité centrale du modèle. Il est associé à une formation, à des matières et à des compétences.

Les associations permettent de comparer les profils de plusieurs étudiants. Des données de test ont été insérées dans la base afin de vérifier le fonctionnement du matching entre plusieurs universités.

Pour cette première version, le schéma a été créé manuellement dans MySQL Workbench. La configuration Hibernate utilise `ddl-auto=none` afin de ne pas modifier automatiquement le schéma existant. Flyway est temporairement désactivé ; les scripts de migration restent à intégrer.

## 3. Algorithme de matching multicritère

L'algorithme repose sur une approche de similarité entre deux profils étudiants.

Les critères sont pondérés de la manière suivante :

| Critère | Pondération | Méthode de comparaison |
|---|---:|---|
| Formation | 30 % | Comparaison du nom et du niveau |
| Matières | 40 % | Indice de Jaccard |
| Compétences | 30 % | Indice de Jaccard |

Pour la formation, le score vaut 1 lorsque le nom et le niveau sont identiques, et 0 dans le cas contraire.

Pour les matières et les compétences, l'indice de Jaccard est utilisé :

`J(A,B) = |A ∩ B| / |A ∪ B|`

Il mesure la proportion d'éléments communs entre deux ensembles.

Le score final correspond à la somme pondérée des similarités disponibles. Lorsqu'un critère n'est pas renseigné pour l'un des deux profils, son poids est retiré du calcul et les autres poids sont renormalisés. Si aucun critère n'est disponible, le score retourné est nul.

Les pondérations constituent les paramètres retenus pour cette première implémentation. Leur justification devra être détaillée dans la fiche technique de F1.

## 4. Règles de sélection des candidats

Le service de matching applique plusieurs règles avant de retourner les résultats :

- L'étudiant ne peut pas être proposé à lui-même.
- Les étudiants appartenant à la même université que le demandeur sont exclus.
- Seuls les étudiants actifs sont proposés.
- Les candidats sont classés par score de compatibilité décroissant.
- Si l'étudiant demandé n'existe pas, l'API retourne une erreur HTTP 404.

## 5. Développement du backend et de l'API REST

Le backend est développé en Java 21 avec Spring Boot.

Les composants réalisés sont :
- Les entités JPA représentant les étudiants, les universités, les formations, les matières et les compétences ;
- Les repositories Spring Data JPA pour l'accès aux données ;
- La classe `MatchingAlgorithm` pour le calcul des scores ;
- La classe `MatchingService` pour la sélection et le classement des candidats ;
- Le contrôleur `MatchingController` pour exposer le service à travers l'API REST ;
- Les objets de résultat permettant de retourner les informations du candidat et son score.

L'endpoint développé est :

`GET /api/v1/matching/{etudiantId}`

Il retourne une liste de candidats au format JSON, contenant leurs informations principales et leur score de compatibilité.

L'API a été vérifiée localement avec des données présentes dans MySQL. La documentation OpenAPI/Swagger n'est pas encore configurée.

## 6. Développement du frontend

L'interface est développée avec React, JavaScript et Vite.

Elle permet :
- D'afficher les étudiants recommandés ;
- De visualiser leur score de compatibilité ;
- De rechercher un étudiant par nom, université ou formation ;
- De consulter le profil détaillé d'un étudiant.

Le frontend communique avec le backend à travers l'API REST. Un proxy Vite redirige les requêtes `/api` vers le serveur Spring Boot.

Le scénario de matching est fonctionnel de bout en bout avec les données de test présentes dans la base. Le nom affiché dans l'interface a été remplacé par **Student Connect**.

## 7. Tests et validation

Des tests unitaires ont été réalisés avec JUnit 5 et Mockito.

Ils vérifient notamment :
- Le score de deux profils identiques ;
- La comparaison des formations ;
- L'absence de similarité entre deux profils ;
- La prise en compte des matières communes ;
- Le comportement avec des profils vides ;
- L'exclusion des étudiants de la même université ;
- L'exclusion des étudiants inactifs ;
- La gestion d'un étudiant inexistant ;
- Le classement des candidats par score décroissant.

**Résultat des tests locaux : 10 tests exécutés, 0 échec et 0 erreur.**

Les tests d'intégration de la persistance et les mesures de couverture restent à compléter.

## 8. Gestion du code et intégration continue

Le développement de F1 est réalisé sur la branche :

`feature/F1-matching-interuniversitaire`

Cette branche a été publiée sur le dépôt GitHub du projet. Les modifications réalisées ont été enregistrées dans des commits.

Un workflow GitHub Actions a été ajouté dans `.github/workflows/ci.yml`.

Il prévoit :
- La récupération du code source ;
- L'installation de Java 21 ;
- L'exécution automatique des tests Maven dans le dossier `backend`.

Le workflow est déclenché lors des pushs sur `main` et les branches `feature/**`, ainsi que lors des pull requests vers `main`.

**État du workflow :** premier lancement en cours de vérification au moment de la rédaction. Le succès de la CI ne sera confirmé qu'après l'apparition d'un résultat vert dans GitHub Actions.

## 9. État d'avancement de F1

| Élément | État |
|---|---|
| Modélisation des données | Réalisée |
| Création manuelle du schéma MySQL | Réalisée |
| Connexion à MySQL | Réalisée |
| Entités et repositories | Réalisés |
| Algorithme de matching | Réalisé |
| Service de matching | Réalisé |
| API REST | Réalisée et testée localement |
| Interface React | Réalisée et testée localement |
| Tests unitaires | 10 tests réussis en local |
| Branche Git publiée | Réalisée |
| Workflow GitHub Actions | Créé, résultat à confirmer |
| Migrations Flyway | À intégrer |
| Documentation OpenAPI / Swagger | À intégrer |
| JaCoCo / SonarCloud | À intégrer |
| Docker Compose | À intégrer |
| Documentation technique détaillée de F1 | À finaliser |
| Tag de version | À réaliser |

La fonctionnalité F1 dispose d'une première version opérationnelle en local. Les prochaines étapes portent sur la validation de l'intégration continue, la finalisation de la documentation technique, l'intégration des éléments d'industrialisation prévus et la préparation de la version livrable.

# Protocole d'usage de l'IA

Principes fondamentaux à appliquer pendant tout le long de ce projet :

- Vérifier au maximum les résultats qui vont nous être donnés par les intelligences artificielles que nous serons amenés à utiliser.
- Chaque prompt devra être réfléchi et notre utilisation de l'IA devra être intelligemment pilotée afin de ne pas perdre le fil de notre travail et des algorithmes/codes que nous serons amenés à écrire.
- Interdiction d'inclure du code qu'on ne comprend pas et de confier à l'IA des données personnelles.

| Activité | Ce que fait l'IA | Ce que fait l'humain |
|---|-----|-----|
| Recherche du sujet et conception des objectifs du projet | Aide l'humain dans son choix des fonctionnalités à inclure, notamment par rapport à la pertinence vis-à-vis des consignes et pour éviter de faire un projet type « interface d'une simple base de données ». | Trouver le sujet du projet et réfléchir aux fonctionnalités techniques et algorithmiques qui pourraient être incluses. |
| Algorithmes | Aide à comprendre les algorithmes de matching, de similarité, de classification et de scoring. Elle peut également vérifier le fonctionnement du code, l'annoter et proposer des améliorations. | Rassemble les attentes de rendu des algorithmes puis les conçoit et les écrit en prenant en compte leur complexité. |
| Code technique (API, configuration, front) | Peut générer certaines parties, notamment les fonctions les plus complexes, et aider à comprendre les choix techniques. | Relit chaque ligne générée et compile avant d'adapter le code en fonction des besoins pour répondre au sujet. |
| Tests | Suggère les cas de test les plus courants, notamment pour les algorithmes de matching, de constitution des groupes et d'analyse des signalements. | Définit les propriétés, vérifie les tests effectués et adapte les propositions de l'IA en fonction de l'avancée du projet. |
| Débogage et revue | Propose des diagnostics et des pistes de résolution des bugs persistants. | Analyse les erreurs et corrige en conséquence. |

Afin d’assurer une traçabilité de l’usage de l’IA dans notre projet, les codes entièrement générés seront annotés en conséquence avec la précision des technologies utilisées et le niveau d’utilisation (l’écriture complète étant le niveau le plus élevé et la simple demande de recommandations ou de perspectives d’amélioration étant plus faible).

# Annexe : part IA / part humaine {#annexe-part-ia}

![](part-ia.svg){.araignee}

Valeurs dans `doc/part-ia.json`, régénérées à chaque compilation. <!-- Commenter honnêtement les dépassements de plafond. -->
