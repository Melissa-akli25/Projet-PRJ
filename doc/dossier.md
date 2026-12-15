---
title: "StudentConnect"
subtitle: "Dossier de projet — M1 MIAGE Apprentissage — v0.1.0-SNAPSHOT"
author:
  - Yasmine HADDAG, Melissa AKLI, Kenza CHAHNAZ, Daniel BADOYAN, Hélios LOTT
date: 13 décembre 2026
---

<!--
  Dossier de projet : évolue à chaque livraison.
  Compilation : make -C doc (pandoc + WeasyPrint ; mise en page dans style.css)
  Les commentaires HTML comme celui-ci n'apparaissent pas dans le PDF.
-->

# Équipe, comptes développeurs et dépôt

| Membre | Compte GitHub | Email des commits (`git config user.email`) |
|----------------------------|------------------------------|-----------------------------------------|
| Yasmine HADDAG | [`@yasminehdg`](https://github.com/yasminehdg) | `haddagyasmine9@gmail.com` |
| Melissa AKLI | [`@Melissa-akli25`](https://github.com/Melissa-akli25) | `melissa.akli2025@gmail.com` |
| Kenza CHAHNAZ | [`@0Kenza0`](https://github.com/0Kenza0) | `kenzachahnaz@outlook.fr` |
| Daniel BADOYAN | [`@DanielBadoyan`](https://github.com/DanielBadoyan) | `43003965@parisnanterre.fr` |
| Hélios LOTT | [`@helioslt`](https://github.com/helioslt) | `helioslott@gmail.com` |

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

**Qualité du code.** Les principes visés pour le projet sont :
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

**État du workflow :** le workflow s’exécute, mais le dernier lancement a échoué lors du chargement du contexte Spring, car le runner GitHub Actions ne dispose pas du serveur MySQL local utilisé par l’application. Les tests unitaires de l’algorithme et du service passent ; le test de démarrage de l’application (`contextLoads`) nécessite une configuration de test indépendante de la base locale, par exemple avec H2 ou un service MySQL dédié.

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
| Workflow GitHub Actions | Créé, échec au dernier lancement (connexion MySQL de test à configurer) |
| Docker Compose | À intégrer |
| Tag de version | À réaliser |

La fonctionnalité F1 dispose d'une première version opérationnelle en local. Les prochaines étapes portent sur la validation de l'intégration continue, la finalisation de la documentation technique, l'intégration des éléments d'industrialisation prévus et la préparation de la version livrable.

# Protocole d'usage de l'IA

Principes fondamentaux à appliquer pendant tout le long de ce projet :

- Vérifier au maximum les résultats qui vont nous être donnés par les intelligences artificielles que nous serons amenés à utiliser.
- Chaque prompt devra être réfléchi et notre utilisation de l'IA devra être intelligemment pilotée afin de ne pas perdre le fil de notre travail et des algorithmes/codes que nous serons amenés à écrire.
- Interdiction d'inclure du code qu'on ne comprend pas et de confier à l'IA des données personnelles.
| Activité | Ce que fait l'humain | Ce que fait l'IA |
|---|---|---|
| Recherche du sujet et conception des objectifs du projet | Trouve le sujet du projet et réfléchit aux fonctionnalités techniques et algorithmiques à inclure. | Aide l'humain dans son choix des fonctionnalités, notamment par rapport à la pertinence vis-à-vis des consignes et pour éviter de faire un projet type « interface d'une simple base de données ». |
| Algorithmes | Rassemble les attentes de rendu des algorithmes, puis les conçoit et les écrit en prenant en compte leur complexité. | Aide à comprendre les algorithmes de matching, de similarité, de classification et de scoring. Elle peut également vérifier le fonctionnement du code, l'annoter et proposer des améliorations. |
| Code technique (API, configuration, front) | Relit chaque ligne générée, compile et adapte le code en fonction des besoins pour répondre au sujet. | Peut générer certaines parties, notamment les fonctions les plus complexes, et aider à comprendre les choix techniques. |
| Tests | Définit les propriétés, vérifie les tests effectués et adapte les propositions de l'IA en fonction de l'avancée du projet. | Suggère les cas de test les plus courants, notamment pour les algorithmes de matching, de constitution des groupes et d'analyse des signalements. |
| Débogage et revue | Analyse les erreurs et corrige en conséquence. | Propose des diagnostics et des pistes de résolution des bugs persistants. |

Afin d’assurer une traçabilité de l’usage de l’IA dans notre projet, les codes entièrement générés seront annotés en conséquence avec la précision des technologies utilisées et le niveau d’utilisation (l’écriture complète étant le niveau le plus élevé et la simple demande de recommandations ou de perspectives d’amélioration étant plus faible).

# Annexe : part IA / part humaine {#annexe-part-ia}

![](part-ia.svg){.araignee}

Valeurs dans `doc/part-ia.json`, régénérées à chaque compilation. <!-- Commenter honnêtement les dépassements de plafond. -->

# Avancement de la livraison v0.1.0 — F3 Recherche d'espaces de travail

Cette section présente les travaux réalisés par Yasmine HADDAG sur la fonctionnalité F3.

## 1. Objectif de la fonctionnalité

La fonctionnalité F3 vise à aider les étudiants à trouver un espace de travail adapté à leurs besoins et à leurs contraintes.

Elle permet de rechercher des bibliothèques et des espaces de travail selon plusieurs critères :
- La localisation géographique de l'étudiant ;
- La distance maximale souhaitée ;
- Les équipements nécessaires ;
- Le jour et les horaires de disponibilité ;
- Le niveau de calme souhaité.

L'objectif est de proposer des espaces correspondant aux besoins de l'étudiant et de les classer selon leur pertinence.

## 2. Modélisation et base de données

La base de données MySQL `miage_connect` contient quatre tables supplémentaires dédiées à la recherche d'espaces de travail :

| Table | Rôle |
|---|---|
| `espace_travail` | Informations sur les espaces : nom, adresse, ville, coordonnées géographiques, capacité et niveau de calme |
| `equipement` | Liste des équipements disponibles |
| `espace_equipement` | Association entre les espaces et leurs équipements |
| `horaire_ouverture` | Jours et horaires d'ouverture des espaces |

La table `espace_travail` constitue l'entité centrale du modèle. Elle est associée aux équipements par une relation plusieurs-à-plusieurs, représentée par la table intermédiaire `espace_equipement`. Chaque espace peut également posséder plusieurs horaires d'ouverture, enregistrés dans la table `horaire_ouverture`.

Des données de démonstration ont été insérées dans la base afin de tester la recherche sur plusieurs lieux situés notamment à Nanterre et à Paris.

Pour cette première version, les tables ont été créées manuellement avec MySQL Workbench à partir du script `database/migrations/miage_connect_f3.sql`.

La configuration Hibernate utilise `ddl-auto=none` afin de ne pas modifier automatiquement le schéma existant. Flyway est temporairement désactivé pour le démarrage local du backend ; l'intégration définitive des migrations reste à réaliser.

## 3. Algorithme de recherche multicritère

L'algorithme de F3 repose sur deux étapes principales : le filtrage des espaces selon les contraintes de l'utilisateur, puis le classement des espaces retenus grâce à un score de pertinence.

### 3.1. Calcul de la distance géographique

Pour calculer la distance entre la position de l'étudiant et un espace de travail, nous utilisons la formule de Haversine.

Cette formule calcule la distance entre deux points à partir de leurs coordonnées géographiques (latitude et longitude), en tenant compte de la courbure de la Terre. La distance est calculée en kilomètres à partir d'un rayon terrestre approximatif de 6 371 km.

### 3.2. Filtrage multicritère

Les espaces actifs sont examinés selon les critères renseignés par l'utilisateur :

- **Distance :** l'espace doit se trouver dans la distance maximale définie par l'étudiant.
- **Équipements :** tous les équipements demandés doivent être disponibles dans l'espace.
- **Horaires :** l'espace doit être ouvert pendant l'intégralité du créneau souhaité.
- **Calme :** le niveau de calme de l'espace doit être supérieur ou égal au minimum demandé.

Un espace qui ne respecte pas l'une des contraintes renseignées est exclu des résultats.

### 3.3. Calcul du score de pertinence

Après le filtrage, les espaces retenus sont classés selon un score pondéré sur 100 points.

| Critère | Pondération | Méthode de calcul |
|---|---:|---|
| Distance | 30 points | Plus l'espace est proche, plus il obtient de points |
| Équipements | 40 points | Points attribués lorsque tous les équipements demandés sont disponibles |
| Horaires | 20 points | Points attribués lorsque le créneau demandé est respecté |
| Niveau de calme | 10 points | Points attribués lorsque le niveau de calme minimum est respecté |

Le score final correspond à la somme des points obtenus pour les différents critères applicables. Les espaces sont ensuite triés par score décroissant afin de présenter en premier les lieux les plus pertinents.

### 3.4. Justification des résultats

Pour rendre les résultats compréhensibles, l'application affiche également les raisons pour lesquelles chaque espace a été retenu :

- Situé à proximité de la position de l'étudiant ;
- Tous les équipements demandés sont disponibles ;
- Ouvert pendant le créneau souhaité ;
- Niveau de calme correspondant à la préférence.

Cette approche permet à l'étudiant de comprendre le classement proposé.

### 3.5. Complexité et alternatives

Pour une recherche portant sur N espaces actifs, chaque espace est examiné individuellement. Les calculs de distance, les vérifications des critères et le calcul du score sont réalisés en temps constant par espace, en considérant un nombre limité de critères.

Le filtrage et le calcul des scores ont donc une complexité de O(N). Le classement final des résultats utilise un tri de complexité O(R log R), où R représente le nombre d'espaces retenus.

La complexité globale est donc de O(N + R log R).

Une alternative aurait été d'effectuer une partie du filtrage directement dans des requêtes SQL. Cependant, l'approche retenue permet de centraliser les règles métier et le calcul du score dans le service Java, ce qui facilite leur évolution.

## 4. Règles de sélection des espaces

Le service de recherche applique plusieurs règles avant de retourner les résultats :

- Seuls les espaces actifs sont pris en compte.
- Les espaces situés au-delà de la distance maximale sont exclus.
- Tous les équipements demandés doivent être présents.
- Les horaires d'ouverture doivent couvrir entièrement le créneau demandé.
- Le niveau de calme doit respecter le minimum choisi.
- Les espaces retenus sont classés par score décroissant.
- Chaque résultat contient les informations de l'espace, sa distance, son score et les raisons de sa sélection.

Ces règles permettent de garantir que les résultats correspondent aux contraintes renseignées par l'utilisateur.

## 5. Développement du backend et de l'API REST

Le backend est développé en Java 21 avec Spring Boot, Spring Data JPA et Hibernate.

Les composants réalisés sont :
- Les entités JPA `EspaceTravail`, `Equipement`, `EspaceEquipement` et `HoraireOuverture` ;
- Les repositories Spring Data JPA pour l'accès aux données ;
- La classe `DistanceUtils` pour le calcul de la distance géographique avec la formule de Haversine ;
- La classe `EspaceTravailService` pour appliquer les filtres et calculer les scores ;
- La classe `EspaceTravailController` pour exposer les fonctionnalités à travers l'API REST ;
- Les DTO `RechercheEspaceRequest` et `RechercheEspaceResultat` pour structurer les échanges entre le frontend et le backend.

Les endpoints développés sont :

| Méthode | Endpoint | Rôle |
|---|---|---|
| GET | `/api/espaces` | Récupérer la liste des espaces actifs |
| GET | `/api/espaces/{id}` | Récupérer un espace à partir de son identifiant |
| POST | `/api/espaces/recherche` | Effectuer une recherche multicritère et retourner les résultats classés |

L'endpoint de recherche reçoit les critères au format JSON et retourne une liste de résultats contenant les espaces correspondant aux contraintes de l'utilisateur.

L'API a été testée localement avec les données présentes dans MySQL. La documentation OpenAPI/Swagger n'est pas encore configurée.

## 6. Développement du frontend

L'interface est développée avec React, JavaScript et CSS, à l'aide de Vite.

Elle permet à l'étudiant de :
- Renseigner sa position géographique grâce à sa latitude et sa longitude ;
- Définir une distance maximale de recherche ;
- Sélectionner les équipements nécessaires ;
- Choisir un jour et un créneau horaire ;
- Définir un niveau de calme minimum ;
- Lancer une recherche multicritère ;
- Consulter les espaces proposés et leur score de pertinence.

Les résultats affichent notamment le nom de l'espace, son adresse, sa distance, son niveau de calme, son score et les raisons expliquant sa sélection.

Le frontend communique avec le backend à travers l'API REST. Un proxy Vite redirige les requêtes `/api` vers le serveur Spring Boot.

La page F3 a été intégrée à l'interface principale StudentConnect, avec une navigation permettant de passer de la fonctionnalité de matching à la recherche d'espaces de travail.

Le scénario de recherche a été testé de bout en bout avec les données de démonstration présentes dans la base MySQL.

## 7. Tests et validation

Plusieurs tests fonctionnels manuels ont été réalisés afin de vérifier le comportement de la recherche multicritère.

Ils portent notamment sur :
- La recherche d'espaces avec le Wi-Fi comme équipement nécessaire ;
- La recherche combinant plusieurs équipements ;
- Le filtrage selon un niveau de calme minimum ;
- La vérification des horaires d'ouverture pendant un créneau demandé ;
- Le filtrage selon la distance maximale ;
- Le classement des espaces selon leur score de pertinence ;
- Le comportement de la recherche lorsqu'aucun espace ne satisfait les critères.

Un exemple de recherche a été réalisé avec les critères suivants :
- Position de référence : BU Paris Nanterre ;
- Distance maximale : 20 km ;
- Équipement demandé : Wi-Fi ;
- Jour : mardi ;
- Créneau : 17 h à 20 h ;
- Niveau de calme minimum : 3/5.

Les résultats obtenus étaient :

| Espace | Distance | Calme | Score |
|---|---:|---:|---:|
| BU Paris Nanterre | 0,00 km | 4/5 | 100,00/100 |
| BnF François-Mitterrand | 14,17 km | 5/5 | 78,74/100 |

Ces résultats respectent les critères renseignés et sont classés par score décroissant.

Des vérifications techniques complémentaires ont également été effectuées :
- Compilation du frontend avec `npm run build` : réussie ;
- Vérification du frontend avec `npm run lint` : 0 avertissement et 0 erreur ;
- Compilation du backend avec Maven : réussie ;
- Démarrage local du backend et connexion à MySQL : vérifiés ;
- Communication entre le frontend et l'API REST : vérifiée.

Les tests unitaires automatisés avec JUnit 5 et Mockito, ainsi que les tests d'intégration de la persistance, restent à réaliser pour compléter la validation de cette fonctionnalité.

## 8. Gestion du code et intégration continue

Le développement de F3 est réalisé sur la branche :

`feature/F3-espaces-travail`

Les modifications ont été enregistrées dans un commit :

`d47042a` — `feat(F3): implement workspace search with filters and ranking`

La branche a été publiée sur le dépôt GitHub du projet.

Une Pull Request a ensuite été créée :

**Pull Request #4 :** `feat(F3): implement workspace search with filters and ranking`

Cette Pull Request propose l'intégration de la branche `feature/F3-espaces-travail` dans la branche `main`.

La Pull Request est actuellement ouverte et en attente de revue.

Les vérifications locales du frontend ont été effectuées avec les commandes `npm run build` et `npm run lint`.

L'exécution des tests automatisés du backend et la validation complète de l'intégration continue restent à confirmer.

## 9. État d'avancement de F3

| Élément | État |
|---|---|
| Modélisation des données F3 | Réalisée |
| Création des tables MySQL | Réalisée |
| Insertion des données de démonstration | Réalisée |
| Connexion à MySQL | Réalisée |
| Entités et repositories | Réalisés |
| Calcul de distance avec Haversine | Réalisé |
| Filtrage multicritère | Réalisé |
| Calcul du score de pertinence | Réalisé |
| Service de recherche | Réalisé |
| API REST | Réalisée et testée localement |
| Interface React | Réalisée et testée localement |
| Tests fonctionnels manuels | Réalisés |
| Compilation du frontend | Réussie |
| Vérification du frontend avec Oxlint | Réussie |
| Compilation du backend | Réussie |
| Tests unitaires automatisés | À réaliser |
| Tests d'intégration | À réaliser |
| Documentation OpenAPI/Swagger | À réaliser |
| Intégration définitive de Flyway | À réaliser |
| Pull Request GitHub | Créée et ouverte |
| Fusion dans main | En attente de revue |

La fonctionnalité F3 dispose d'une première version opérationnelle en local. Elle permet de rechercher des espaces de travail selon plusieurs contraintes et de classer les résultats à l'aide d'un score de pertinence.

Les prochaines étapes portent sur la réalisation des tests automatisés, l'intégration définitive des migrations Flyway, la documentation de l'API et la revue de la Pull Request avant son intégration dans la branche principale.

# Avancement de la livraison v0.1.0 — F4 Partage de ressources pédagogiques
 
Cette section présente les travaux réalisés par Daniel BADOYAN sur la fonctionnalité F4.
 
## 1. Objectif de la fonctionnalité
 
La fonctionnalité F4 permet aux étudiants de partager des ressources pédagogiques (fiches de révision, liens vers des documents) **dans le respect du droit d'auteur**.
 
Elle repose sur trois idées simples :
 
- l'étudiant indique **l'origine** de la ressource qu'il partage ;
- une ressource issue **du cours d'un professeur** doit être **validée par ce professeur** avant d'être publiée ;
- l'auteur choisit **qui peut voir** la ressource.
## 2. Modélisation et base de données
 
F4 ajoute trois tables à la base `miage_connect` :
 
| Table | Rôle |
|---|---|
| `professeur` | Professeurs pouvant valider une ressource |
| `ressource` | Titre, description, lien, origine, statut, visibilité, auteur, professeur validateur, date de création |
| `ressource_acces` | Étudiants autorisés à voir une ressource restreinte. Clé composite (`ressource_id`, `etudiant_id`) et booléen `approuve_par_prof` |
 
La table `ressource` est reliée à la table `etudiant` de F1 (l'auteur) et à la table `professeur` (le validateur).
 
Les valeurs métier sont limitées à des listes fixes :
 
| Valeur | Possibilités |
|---|---|
| Origine (`type_origine`) | `ORIGINAL`, `DOMAINE_PUBLIC`, `COURS_PROFESSEUR` |
| Statut (`statut`) | `PUBLIEE`, `EN_ATTENTE_VALIDATION`, `REFUSEE` |
| Visibilité (`visibilite`) | `PUBLIC`, `PRIVE`, `RESTREINT` |
 
Les règles importantes sont aussi garanties **par la base elle-même** :
 
- des contraintes `CHECK` n'acceptent que les valeurs ci-dessus ;
- une ressource `COURS_PROFESSEUR` ne peut pas être enregistrée sans professeur validateur ;
- la suppression d'une ressource supprime automatiquement ses accès (`ON DELETE CASCADE`).
Le script est `database/migrations/miage_connect_f4.sql`. Il suit la même convention que F1 et F3 et s'exécute manuellement. Il ajoute aussi trois professeurs de démonstration.
 
## 3. Algorithme : workflow de validation et contrôle d'accès
 
### 3.1. Workflow de validation
 
Le statut d'une ressource dépend de son origine :
 
| Origine | Statut à la création | Accès restreints approuvés ? |
|---|---|---|
| `ORIGINAL` | `PUBLIEE` | Oui, immédiatement |
| `DOMAINE_PUBLIC` | `PUBLIEE` | Oui, immédiatement |
| `COURS_PROFESSEUR` | `EN_ATTENTE_VALIDATION` | Non, après validation |
 
Une ressource en attente ne peut changer de statut que par une décision du **professeur désigné comme validateur** :
 
`EN_ATTENTE_VALIDATION` → `PUBLIEE` (acceptée) ou `REFUSEE` (refusée)
 
Lorsqu'elle est acceptée, ses accès restreints sont approuvés.
 
### 3.2. Politique d'accès
 
Pour savoir si un utilisateur peut voir une ressource, les règles sont appliquées **dans cet ordre** :
 
1. L'**auteur** et le **professeur validateur** voient toujours la ressource, quel que soit son statut.
2. Pour les autres, une ressource non publiée est invisible.
3. Si elle est publiée, la visibilité décide :
   - `PUBLIC` : visible par tous ;
   - `PRIVE` : visible uniquement par l'auteur ;
   - `RESTREINT` : visible uniquement par les étudiants approuvés dans `ressource_acces`.
**Point d'attention.** Les étudiants et les professeurs sont stockés dans deux tables différentes : l'étudiant n° 5 et le professeur n° 5 peuvent donc exister en même temps. L'utilisateur est toujours identifié par **son type et son identifiant**, pour qu'un professeur ne soit jamais confondu avec un étudiant. Un test vérifie spécifiquement ce cas.
 
### 3.3. Complexité et alternatives
 
| Opération | Complexité | Explication |
|---|---|---|
| Vérifier si un utilisateur peut voir une ressource | O(1) | Quelques comparaisons, et une recherche dans un ensemble (`Set`) d'étudiants approuvés |
| Lister les ressources visibles par un utilisateur | O(N) | Chacune des N ressources est vérifiée une fois |
 
Une alternative aurait été de filtrer directement en SQL. L'approche retenue garde les règles métier dans une classe Java pure, indépendante de Spring et de la base, ce qui les rend simples à tester et à faire évoluer. Si le volume augmente, les accès pourront être chargés en une seule requête.
 
## 4. Règles métier
 
- Seul un **étudiant** peut partager une ressource.
- Une ressource `COURS_PROFESSEUR` **exige** un professeur validateur.
- Seul le **professeur validateur désigné** peut accepter ou refuser une ressource.
- Seule une ressource **en attente** peut être acceptée ou refusée.
- Un professeur ou un étudiant inexistant cité dans la requête renvoie une erreur 400.
- Une ressource inexistante renvoie une erreur 404.
- Un accès non autorisé renvoie une erreur 403.
## 5. Développement du backend et de l'API REST
 
Le backend est développé en Java 21 avec Spring Boot, Spring Data JPA et Hibernate. Il est découpé en couches séparées :
 
| Couche | Contenu | Rôle |
|---|---|---|
| `domain/ressource` | `RessourceWorkflow`, `RessourcePolitiqueAcces`, enums, `Lecteur` | Règles métier en **Java pur**, sans Spring ni JPA |
| `entity` | `Professeur`, `Ressource`, `RessourceAcces`, `RessourceAccesId` | Entités JPA et clé composite |
| `repository` | `ProfesseurRepository`, `RessourceRepository`, `RessourceAccesRepository` | Accès aux données |
| `dto/ressource` | `CreerRessourceRequest`, `ValiderRessourceRequest`, `RessourceResponse` | Échanges JSON, avec Bean Validation |
| `service` | `RessourceService` | Lien entre la base et les règles métier |
| `controller` | `RessourceController`, `RessourceExceptionHandler` | API REST et traduction des erreurs en codes HTTP |
 
L'API ne renvoie jamais directement les données telles qu'elles sont stockées en base : elle renvoie uniquement les informations utiles au frontend, dans un format prévu pour cela.
 
Les adresses de l'API (endpoints) sont les suivantes :
 
| Méthode | Endpoint | Rôle | Codes |
|---|---|---|---|
| POST | `/api/v1/ressources` | Partager une ressource | 201, 400, 403 |
| GET | `/api/v1/ressources` | Lister les ressources visibles par l'utilisateur | 200 |
| GET | `/api/v1/ressources/{id}` | Consulter une ressource | 200, 403, 404 |
| GET | `/api/v1/ressources/en-attente` | Lister les ressources à valider (professeur) | 200, 403 |
| PATCH | `/api/v1/ressources/{id}/validation` | Accepter ou refuser une ressource | 200, 400, 403, 404 |
 
En attendant une authentification commune, l'utilisateur est identifié par deux en-têtes HTTP : `X-Utilisateur-Type` (`ETUDIANT` ou `PROFESSEUR`) et `X-Utilisateur-Id`.
 
Les erreurs sont renvoyées au format standard `ProblemDetail` (RFC 7807). Le gestionnaire d'erreurs ne s'applique qu'au contrôleur F4, pour ne pas modifier le comportement des autres fonctionnalités.
 
## 6. Développement du frontend
 
Une page React a été développée dans `frontend/src/ressources/`. Elle permet :
 
- de choisir l'utilisateur (étudiant ou professeur), en remplacement temporaire de la connexion ;
- de partager une ressource : les champs « professeur validateur » et « étudiants autorisés » n'apparaissent que lorsqu'ils sont nécessaires ;
- de consulter les ressources visibles, avec leur statut ;
- pour un professeur, d'accepter ou de refuser les ressources en attente.
La page n'est pas encore intégrée à la navigation principale : elle sera ajoutée dans `App.jsx` après la fusion du frontend dans `main`.
 
Elle n'a pas encore été testée de bout en bout avec le backend et MySQL. Ce test passera par **Docker** : une base MySQL sera lancée dans un conteneur, le script `miage_connect_f4.sql` y sera exécuté, puis le backend et la page React seront démarrés pour dérouler le scénario complet (partage d'une ressource, validation par le professeur, consultation selon la visibilité). Cette étape s'appuiera sur le Docker Compose prévu pour l'équipe.
 
## 7. Tests et validation
 
Des tests unitaires automatisés ont été réalisés avec JUnit 5, Mockito et MockMvc. Ils s'exécutent **sans base de données**.
 
| Classe de test | Ce qui est vérifié | Tests |
|---|---|---|
| `RessourceWorkflowTest` | Statut initial selon l'origine, validateur obligatoire, acceptation, refus, refus d'un autre professeur | 8 |
| `RessourcePolitiqueAccesTest` | Accès de l'auteur et du validateur, visibilités publique, privée et restreinte, confusion étudiant/professeur | 7 |
| `RessourceServiceTest` | Création, consultation, validation, erreurs 403 et 404, approbation des accès | 6 |
| `RessourceControllerTest` | Requêtes HTTP : codes 201, 200, 400, 403 et 404, JSON renvoyé | 7 |
 
Commande : `sh mvnw test -Dtest='Ressource*Test'` (dans `backend/`).
 
**Résultat des tests sur le GitHub Codespace : 28 tests exécutés, 0 échec et 0 erreur.**
 
Les tests d'intégration de la persistance et un test de bout en bout avec MySQL restent à réaliser.
 
## 8. Gestion du code et intégration continue
 
Le développement de F4 est réalisé sur la branche :
 
`feature/F4-partage-ressources`
 
Les modifications ont été enregistrées dans plusieurs commits (couche métier, API REST, tests, script SQL, page React) et publiées sur le dépôt GitHub.
 
Une Pull Request vers `main` a été ouverte. Elle est en attente de revue.
 
Le fichier `entity/formation.java` a également été renommé en `Formation.java`, car la compilation échouait sous Linux.
 
## 9. État d'avancement de F4
 
| Élément | État |
|---|---|
| Modélisation des données F4 | Réalisée |
| Script SQL `miage_connect_f4.sql` | Réalisé |
| Règles métier en Java pur | Réalisées |
| Entités et repositories | Réalisés |
| DTO avec Bean Validation | Réalisés |
| Service | Réalisé |
| API REST et gestion des erreurs | Réalisées |
| Tests unitaires automatisés | 28 tests réussis sur le GitHub Codespace |
| Interface React | Réalisée, à intégrer dans la navigation |
| Pull Request GitHub | Ouverte |
| Fusion dans `main` | En attente de revue |
| Catégorisation des ressources par matière | À réaliser |
| Test de bout en bout avec MySQL (via Docker) | À réaliser |
| Documentation OpenAPI/Swagger | À réaliser |
| Authentification commune | À réaliser (équipe) |
 
La fonctionnalité F4 dispose d'une première version complète côté backend : partage, validation par un professeur et contrôle de la visibilité, couverts par 28 tests automatisés. Les prochaines étapes portent sur la catégorisation des ressources par matière, l'intégration de la page React, le test de bout en bout avec MySQL et la documentation de l'API.


# Avancement de la livraison v0.1.0 — F5 Gestion des demandes d'entraide

Cette section présente les travaux réalisés par Hélios LOTT sur la fonctionnalité F5. La fiche détaillée se trouve dans `doc/features/F5-demandes-entraide.md`.

## 1. Objectif de la fonctionnalité

F5 permet à un étudiant bloqué sur une matière de **publier une demande d'entraide** : il décrit sa difficulté, choisit la matière concernée et indique les compétences recherchées. Les autres étudiants, y compris d'autres universités, peuvent consulter ces demandes et les filtrer.

Lorsqu'elles sont saisies librement, les données se dégradent vite. F5 apporte donc deux traitements :

- **normaliser les compétences** pour éviter les doublons (« JAVA », « Java », « Programation Java ») ;
- **signaler les demandes similaires** déjà ouvertes, pour éviter que les réponses se dispersent.

Le choix de l'étudiant qui aidera ne fait pas partie de F5 : il relève de F14 (v1.0.0).

## 2. Modélisation et base de données

F5 ajoutera deux tables à la base `miage_connect` :

| Table | Rôle |
|---|---|
| `demande_entraide` | Auteur, matière, titre, description, statut, dates de création et de mise à jour |
| `demande_competence` | Compétences recherchées par une demande. Clé composite (`demande_id`, `competence_id`) |

La table `demande_entraide` est reliée aux tables `etudiant` (l'auteur) et `matiere` de F1. La table `demande_competence` réutilise la table `competence` de F1, **sans la modifier**.

Le statut est limité aux valeurs `OUVERTE`, `EN_COURS`, `RESOLUE` et `FERMEE` par une contrainte `CHECK`. Un index sur (`matiere_id`, `statut`) accélère la recherche des demandes ouvertes d'une matière.

Le script prévu est `database/migrations/miage_connect_f5.sql`. Il suivra la même convention que F1, F3 et F4.

## 3. Algorithmes

### 3.1. Normalisation et rapprochement des compétences

Chaque libellé saisi est d'abord **normalisé** : on supprime les espaces en début et en fin, on passe en minuscules, on retire les accents et la ponctuation (en conservant `+` et `#`), puis on réduit les espaces multiples. Ensuite :

- si la forme normalisée existe déjà, la compétence existante est réutilisée ;
- sinon, on calcule pour chaque compétence la similarité `sim = 1 − lev / max(longueurs)`, où `lev` est la **distance de Levenshtein**. Les compétences avec `sim ≥ 0,8` sont proposées en suggestion (3 au plus) ;
- si aucune n'atteint ce seuil, le libellé devient une nouvelle compétence.

*Exemple :* « Programation objet » et « programmation objet » ne diffèrent que d'une lettre. On a donc `lev = 1` et `sim = 1 − 1/19 ≈ 0,95` : *Programmation objet* est proposée.

### 3.2. Détection des demandes similaires

Avant la publication, on compare la nouvelle demande aux demandes **ouvertes de la même matière** :

`score = 0,7 × J(compétences) + 0,3 × J(mots du titre)`, où `J` est la **similarité de Jaccard** (intersection / union).

Les demandes dont le score atteint 0,5 sont signalées (3 au plus). Ce signalement est **informatif** : il n'empêche jamais de publier.

### 3.3. Complexité et alternatives

| Algorithme | Temps | Mémoire |
|---|---|---|
| Rapprochement (n compétences, L caractères) | O(n·L²) | O(L) |
| Demandes similaires (d demandes) | O(d), grâce à un tas de taille 3 | O(d) |

Le calcul de Levenshtein est sauté dès que la différence de longueur dépasse la distance tolérée.

Les alternatives écartées sont la comparaison exacte seule, le codage phonétique (Soundex), les embeddings et TF-IDF. Le détail est dans la fiche.

## 4. Règles métier

- Une demande a de **1 à 5 compétences distinctes**, un titre de 5 à 120 caractères et une description de 20 à 2 000 caractères.
- Un étudiant inactif ne peut pas publier.
- Cycle de vie : `OUVERTE` → `EN_COURS` ou `FERMEE` ; `EN_COURS` → `OUVERTE`, `RESOLUE` ou `FERMEE`. `RESOLUE` et `FERMEE` sont des états finaux.
- Seul l'auteur peut changer le statut de sa demande.

## 5. Développement du backend et de l'API REST

Le backend de F5 suit l'organisation de F4 :

| Couche | Fichiers |
|---|---|
| Domaine (Java pur) | `domain/entraide/` : `NormalisateurCompetence`, `RapprocheurCompetences` (algorithme A), `DetecteurDemandesSimilaires` (algorithme B), `StatutDemande`, `LibelleCompetence` |
| Persistance | `entity/DemandeEntraide`, `repository/DemandeEntraideRepository` ; `Etudiant`, `Matiere` et `Competence` sont lus avec l'`EntityManager` pour ne pas dupliquer les repositories de F1 |
| Service | `service/DemandeEntraideService` : appelle les algorithmes du domaine, dédoublonne les compétences (« Java » = « JAVA ») et crée les nouvelles compétences |
| API | `controller/DemandeEntraideController`, `controller/EntraideExceptionHandler`, `dto/entraide/` |

Les erreurs sont renvoyées au format `problem+json`. L'étudiant qui agit est identifié par l'en-tête `X-Utilisateur-Id`, comme dans F4.

| Méthode | Route | Codes |
|---|---|---|
| `POST` | `/api/v1/demandes-entraide` | 201 + `Location`, 400, 404, 422 (étudiant inactif) |
| `GET` | `/api/v1/demandes-entraide?matiereId=&competenceId=&statut=&page=&taille=` | 200, 400 |
| `GET` | `/api/v1/demandes-entraide/{id}` | 200, 404 |
| `PATCH` | `/api/v1/demandes-entraide/{id}/statut` | 200, 403, 404, 409 |
| `POST` | `/api/v1/demandes-entraide/similaires` | 200 |
| `GET` | `/api/v1/competences/rapprochement?libelle=` | 200, 400 |

## 6. Développement du frontend

Les écrans sont dans `frontend/src/entraide/` :

- un formulaire de publication : chaque compétence saisie est rapprochée du référentiel (« JAVA » devient *Java*, « Programation objet » propose *Programmation objet*), et les demandes similaires déjà ouvertes s'affichent pendant la saisie, sans bloquer la publication ;
- une liste filtrable (matière, compétence, statut) et paginée ;
- le détail d'une demande et des boutons de changement de statut, réservés à l'auteur.

Les appels passent par le proxy `/api` configuré dans `vite.config.js`. L'ajout d'un onglet « Entraide » dans la navigation est en cours.

## 7. Tests et validation

| Type | Nombre | Ce qui est vérifié |
|---|---|---|
| Domaine (JUnit) | 42 | Normalisation, propriétés de Levenshtein et de Jaccard, seuils, tri, transitions de statut, scénarios T1 et T2 |
| API (MockMvc et Mockito) | 15 | Codes de retour, validation des données, filtres et pagination |

Deux tests de scénario vérifient aussi les limites de l'algorithme :

| Test | Résultat attendu |
|---|---|
| T1 : compétences « Java », « java » puis « Programmation Java » | « Java » et « java » sont fusionnées ; « Programmation Java » devient une nouvelle compétence |
| T2 : compétences « POO » et « Programmation orientée objet » | Deux compétences distinctes : Levenshtein ne relie pas un sigle à sa forme longue |

Les tests du service et les tests d'intégration avec la base restent à écrire.

## 8. Gestion du code et intégration continue

Le développement de F5 est réalisé sur la branche `feature/F5-demandes-entraide`. L'issue #5 suit l'avancement des cinq étapes, et la Pull Request #7 regroupe la fiche et le code en vue de la fusion dans `main`.

## 9. État d'avancement de F5

| Élément | État |
|---|---|
| Fiche d'idéation | Réalisée |
| Script SQL | Réalisé |
| Domaine (algorithmes A et B) | Réalisé, 42 tests |
| Entité, repository et service | Réalisés |
| API REST et gestion des erreurs | Réalisées, 15 tests |
| Interface React | Réalisée, intégration à la navigation en cours |
| Tests du service et d'intégration | À réaliser |
| Documentation Swagger | À réaliser (dépendance commune à l'équipe) |

F5 est développée de bout en bout. Il reste à l'intégrer à la navigation, à compléter les tests du service et d'intégration, puis à fusionner la Pull Request #7.


# Avancement de la livraison v0.2.0 — F6 Constitution de groupes de travail

Cette section présente les travaux réalisés par Melissa AKLI sur la fonctionnalité F6, prévue dans la livraison v0.2.0. Le développement s'appuie sur les profils étudiants et sur le résultat du matching interuniversitaire F1, afin de proposer des partenaires dont les profils académiques sont compatibles.

## 1. Objectif et principe de fonctionnement

F6 permet à un étudiant de rechercher des partenaires pour travailler sur une matière, de leur envoyer une demande de constitution de groupe et de suivre les demandes envoyées ou reçues. La fonctionnalité réutilise les données académiques déjà disponibles dans StudentConnect : étudiants, formations, matières et scores de compatibilité issus du matching.

Le parcours prévu dans l'interface est organisé en trois parties :

1. **Trouver des partenaires :** sélectionner une matière, lancer la recherche et consulter les étudiants proposés avec leurs informations académiques et leur score de compatibilité.
2. **Demandes reçues :** consulter les demandes envoyées par d'autres étudiants et identifier leur statut. Les demandes en attente présentent les actions d'acceptation et de refus.
3. **Demandes envoyées :** retrouver les demandes initiées par l'étudiant, le destinataire, la matière concernée et le statut de chaque demande.

## 2. Modélisation et base de données

Un script dédié a été préparé dans `database/migrations/miage_connect_f6.sql`. Il introduit les structures nécessaires à la gestion des groupes et des demandes :

| Table | Rôle |
|---|---|
| `groupe_travail` | Enregistrer les groupes de travail et les informations associées à leur création. |
| `groupe_travail_membre` | Représenter l'appartenance des étudiants aux groupes et conserver les informations de compatibilité associées. |
| `demande_groupe` | Enregistrer les demandes de constitution de groupe entre étudiants et permettre leur suivi. |

La conception réutilise les étudiants et les matières déjà présents dans la base `miage_connect`. Elle évite ainsi de dupliquer les informations académiques déjà utilisées par F1.

Le script SQL et les éléments de persistance F6 ont été développés dans la branche `feature/F6-constitution-groupes`. L'exécution et la validation complète de tous les scénarios sur une base de données propre restent à confirmer.

## 3. Réutilisation du matching interuniversitaire

Plutôt que de développer un second mécanisme indépendant de comparaison des profils, F6 s'appuie sur les résultats de F1. La recherche de partenaires tient compte de la matière sélectionnée et présente les candidats avec leur formation, leur niveau, leur université, leur ville et leur présentation lorsqu'elle est renseignée.

Le score de compatibilité calculé par F1 est également affiché. Cette réutilisation assure une cohérence entre la recommandation d'étudiants de F1 et la recherche de partenaires de F6, tout en limitant la duplication de logique métier.

## 4. Développement du backend

Le backend F6 a été structuré selon l'architecture déjà utilisée dans le projet Spring Boot. Les composants développés couvrent les différentes responsabilités :

- les entités pour représenter les groupes, leurs membres et les demandes ;
- les DTO pour structurer les données échangées avec le frontend ;
- les repositories pour accéder aux données persistées dans MySQL ;
- les services pour porter les traitements métier liés à la recherche de partenaires et à la gestion des demandes ;
- les contrôleurs pour exposer les opérations à travers l'API REST.

Le travail a été réalisé en s'appuyant sur les entités et repositories communs du projet, notamment ceux qui concernent les étudiants et les matières. L'objectif est de conserver une séparation entre la persistance, les règles métier et les échanges HTTP.

La première partie du parcours — rechercher des partenaires et initier une demande — a été développée. Le cycle complet de traitement d'une demande, notamment l'acceptation ou le refus et la finalisation du groupe dans la base, doit encore être validé de bout en bout.

## 5. Développement du frontend

La page de constitution de groupes est intégrée à la navigation principale sous l'entrée « Groupes de travail ». Elle reçoit l'identifiant de l'étudiant connecté afin de travailler dans le contexte de son compte.

L'interface comprend les éléments suivants :

- une liste déroulante permettant de sélectionner une matière ;
- un bouton de recherche des partenaires ;
- un état de chargement pendant la recherche ;
- des cartes présentant les étudiants proposés, leur formation, leur niveau, leur université, leur ville et leur présentation ;
- l'affichage du score de compatibilité ;
- une action permettant d'envoyer une demande à un candidat ;
- une section consacrée aux demandes reçues, avec les actions d'acceptation et de refus lorsque leur statut est `EN_ATTENTE` ;
- une section consacrée aux demandes envoyées et à leur statut ;
- des zones de retour permettant d'afficher les messages d'erreur et de succès.

Les états vides sont également prévus, par exemple lorsqu'aucune demande n'a été reçue ou envoyée.

## 6. État d'avancement et validation de F6

| Élément | État |
|---|---|
| Conception de la fonctionnalité à partir de F1 | Réalisée |
| Script SQL `miage_connect_f6.sql` | Développé ; validation complète à confirmer |
| Tables `groupe_travail`, `groupe_travail_membre` et `demande_groupe` | Prévues dans le modèle F6 |
| Entités, DTO, repositories, services et contrôleurs | Développés en première version |
| Réutilisation des résultats de matching F1 | Intégrée dans le principe de recherche |
| Recherche de partenaires par matière | Développée |
| Affichage des profils et scores de compatibilité | Développé |
| Envoi d'une demande de groupe | Développé en première version |
| Affichage des demandes reçues | Interface développée |
| Actions d'acceptation et de refus | Présentes dans l'interface ; traitement complet à valider |
| Affichage des demandes envoyées | Interface développée |
| Création et finalisation du groupe après traitement d'une demande | À valider et à finaliser |
| Tests automatisés dédiés à F6 | À compléter |
| Tests de bout en bout avec plusieurs comptes étudiants | À réaliser |

F6 dispose ainsi d'une première implémentation reliant la recherche de partenaires, les scores de compatibilité et le suivi des demandes. La prochaine étape est de valider le cycle complet entre deux comptes étudiants, depuis l'envoi d'une demande jusqu'à la constitution effective du groupe. Les règles définitives de capacité des groupes et la gestion de groupes de plusieurs membres devront également être vérifiées et documentées avant de considérer la fonctionnalité comme terminée.

# Avancement de la livraison v0.2.0 — F10 Suivi des signalements

Cette section présente les travaux réalisés par Hélios LOTT sur la fonctionnalité F10. La fiche détaillée se trouve dans `doc/features/F10-suivi-signalements.md`.

## 1. Objectif de la fonctionnalité

Une fois publié (F7), un signalement restait figé : rien n'indiquait s'il avait été pris en compte ou réglé. F10 ajoute aux signalements publiés un **cycle de vie de traitement** et un **historique non modifiable** de chaque changement. À partir de cet historique, F10 calcule le temps passé dans chaque statut et les délais de prise en charge et de résolution, et repère les signalements qui n'avancent plus.

## 2. Modélisation et base de données

F10 ne modifie pas les tables de F7. Le script `database/migrations/miage_connect_f10.sql`, exécuté après celui de F7, ajoute :

| Table | Rôle |
|---|---|
| `signalement_suivi` | Statut courant d'un signalement publié et date du dernier changement ; index (`statut`, `date_dernier_changement`) pour la détection de stagnation |
| `signalement_historique` | Journal des changements (ancien et nouveau statut, auteur, motif, date) ; index (`signalement_id`, `date_changement`, `id`) pour l'analyse |

Des contraintes `CHECK` garantissent que la 1ʳᵉ entrée démarre à `SIGNALE`, qu'un changement change réellement de statut et qu'un motif fait au moins 10 caractères.

## 3. Algorithmes

| Algorithme | Principe | Complexité |
|---|---|---|
| A. Machine à états | 5 statuts (SIGNALE, PRIS_EN_CHARGE, EN_TRAITEMENT, RESOLU, REJETE) ; motif obligatoire pour un rejet ou une réouverture ; seul l'auteur agit | O(1) |
| B. Analyse de l'historique | Un seul parcours : cohérence du journal, temps passé par statut, délais de prise en charge et de résolution, nombre de réouvertures | O(h) |
| C. Détection de stagnation | Retard relatif r = ancienneté / seuil du statut (3, 5 ou 10 jours) ; signalements avec r ≥ 1, triés par r décroissant ; candidats obtenus par une requête indexée | O(s log s) |

*Exemple (B) :* SIGNALE le 01/12 à 9h, pris en charge le 02/12 à 9h, en traitement le 03/12 à 15h, résolu le 05/12 à 15h. On obtient 24 h, 30 h et 48 h dans les trois statuts, un délai de prise en charge de 24 h et un délai de résolution de 102 h.

## 4. Règles métier

- Seuls les signalements **publiés** ont un suivi ; il démarre à `SIGNALE`, à la date de publication.
- Seul **l'auteur** du signalement peut changer son statut.
- Un rejet ou une réouverture doit être justifié par un motif de 10 à 500 caractères.
- `REJETE` est un état final ; `RESOLU` peut être rouvert.
- L'historique n'est jamais modifié : chaque changement ajoute une ligne.

## 5. Développement du backend et de l'API REST

| Couche | Contenu |
|---|---|
| Domaine (Java pur) | `signalement/suivi/domain` : les algorithmes A, B et C et leurs types |
| Persistance | Entités `SignalementSuivi` et `SignalementHistorique` (`@Immutable`), repositories avec verrou et requête indexée de stagnation |
| Service | `SuiviSignalementService` : démarrage du suivi, contrôle de l'auteur, appel des algorithmes ; réutilise les exceptions de F7 |
| API | `SuiviSignalementController`, erreurs au format `problem+json`, documentée dans Swagger UI |

| Méthode | Route | Codes |
|---|---|---|
| `GET` | `/api/v1/signalements/{id}/suivi` | 200, 404, 409 (non publié) |
| `PATCH` | `/api/v1/signalements/{id}/suivi?etudiantId=` | 200, 400, 403, 404, 409 |
| `GET` | `/api/v1/signalements/stagnants` | 200 |

## 6. Développement du frontend

Le suivi est intégré à la page Signalements de F7 (`frontend/src/signalements/suivi/`) :

- sur chaque signalement publié, un panneau « Voir le suivi » affiche le badge de statut, les indicateurs, la chronologie avec les motifs et, pour l'auteur seulement, les actions possibles ; le motif est demandé pour un rejet ou une réouverture ;
- un encadré « Signalements en stagnation » liste les signalements en retard, avec leur retard relatif.

## 7. Tests et validation

| Type | Nombre |
|---|---|
| Domaine (JUnit) | 25 |
| Intégration (JPA, MySQL, exécutés par la CI) | 6 |
| Service (Mockito) | 9 |
| API (MockMvc) | 12 |
| **Total** | **52** |

Les tests reprennent les exemples chiffrés de la fiche et vérifient une propriété de l'algorithme B : la somme des temps passés dans les statuts est égale à la durée totale du suivi. La revue du code a corrigé une transition manquante (PRIS_EN_CHARGE → RESOLU) et ajouté le contrôle des seuils de stagnation. Le front a été vérifié par un build Vite, oxlint et des scénarios d'utilisation.

## 8. Gestion du code et intégration continue

F10 est développée sur la branche `feature/F10-suivi-signalements`, créée à partir de la branche de F7 dont elle dépend. L'issue #14 suit l'avancement des cinq étapes, et la Pull Request #15 est fusionnée dans `main` après celle de F7. Le workflow de CI crée aussi les tables de F10 dans la base de test, pour exécuter les tests d'intégration.

## 9. État d'avancement de F10

| Élément | État |
|---|---|
| Fiche d'idéation | Réalisée |
| Script SQL | Réalisé |
| Domaine (algorithmes A, B, C) | Réalisé, 25 tests |
| Entités, repositories et service | Réalisés, 15 tests |
| API REST et gestion des erreurs | Réalisées, 12 tests |
| Interface React | Réalisée |

F10 est développée de bout en bout. Les limites connues (absence de rôle de gestionnaire, identification de l'étudiant par paramètre, seuils empiriques) sont détaillées dans la fiche.


# Authentification et gestion des comptes étudiants

En complément des features fonctionnelles du plan initial, un travail transversal a été engagé par Melissa AKLI pour permettre aux étudiants de créer un compte, de se connecter et de gérer leurs informations personnelles. Ces mécanismes constituent le point d'entrée de l'espace étudiant et doivent ensuite être utilisés de manière cohérente par les autres fonctionnalités de StudentConnect.

## 1. Évolution de la base de données

La table `etudiant` contenait déjà les informations nécessaires au profil académique. Pour permettre l'authentification, un champ dédié au stockage du mot de passe chiffré sous forme de hash a été ajouté :

| Champ | Type | Rôle |
|---|---|---|
| `password_hash` | `VARCHAR(255)` | Stocker le hash BCrypt du mot de passe de l'étudiant, et non le mot de passe en clair. |

L'ajout a été réalisé dans le script `database/migrations/miage_connect_auth.sql`, puis exécuté sur la base `miage_connect`. La présence de la colonne a été vérifiée.

La configuration Hibernate conserve `spring.jpa.hibernate.ddl-auto=none` afin de ne pas laisser Hibernate modifier automatiquement le schéma existant. Flyway reste désactivé dans la configuration locale actuelle ; les migrations sont donc encore exécutées séparément.

## 2. Inscription des étudiants

Une page d'inscription React a été développée dans `frontend/src/pages/Inscription.jsx` et reliée au backend Spring Boot.

Le backend comporte un service et un contrôleur dédiés : `InscriptionService` et `InscriptionController`. Le service prend en charge le traitement de l'inscription et l'enregistrement du compte étudiant dans la base de données.

La gestion des mots de passe repose sur `BCryptPasswordEncoder`, déclaré comme bean dans `SecurityConfig`. Le mot de passe est transformé en hash avant son enregistrement dans `password_hash`.

L'interface d'inscription est reliée à la page de connexion : l'utilisateur peut passer de l'une à l'autre depuis le parcours d'authentification.

**Validation restante :** dérouler plusieurs inscriptions dans l'application, vérifier l'enregistrement dans MySQL, contrôler le traitement d'une adresse e-mail déjà utilisée et tester les erreurs de saisie et de validation.

## 3. Connexion des étudiants

Une page de connexion a été développée dans `frontend/src/pages/Connexion.jsx`. Elle communique avec le backend pour transmettre les informations nécessaires à l'authentification.

Le traitement côté serveur est assuré par `ConnexionService` et `ConnexionController`. Le service recherche le compte à partir de l'adresse e-mail et vérifie le mot de passe fourni à l'aide du mécanisme BCrypt, sans comparer directement des mots de passe en clair.

Lorsque la connexion réussit, le frontend récupère les informations de l'étudiant connecté et ouvre son espace étudiant. L'application utilise notamment son identifiant pour charger les données du matching et pour accéder aux fonctionnalités qui nécessitent le contexte de l'étudiant.

## 4. Gestion du profil étudiant

Une page de gestion du profil a été développée dans `frontend/src/pages/Profil.jsx`. Elle permet à l'étudiant connecté de consulter et de modifier plusieurs informations personnelles et académiques.

Les informations modifiables comprennent :

- le prénom ;
- le nom ;
- l'adresse e-mail ;
- la présentation personnelle ;
- la formation.

Le frontend récupère les informations du profil et la liste des formations disponibles. Après modification, les données sont envoyées au backend pour être enregistrées.

Les opérations sont exposées par les routes suivantes :

| Méthode | Route | Rôle |
|---|---|---|
| `GET` | `/api/profil/{id}` | Consulter le profil d'un étudiant. |
| `PUT` | `/api/profil/{id}` | Modifier les informations du profil. |
| `PUT` | `/api/profil/{id}/mot-de-passe` | Modifier le mot de passe de l'étudiant. |

Le backend s'appuie sur `ProfilController` et `ProfilService` pour traiter ces opérations.

## 5. Changement du mot de passe

Une partie dédiée à la sécurité du compte a été ajoutée à la page de profil. Elle permet de saisir :

- le mot de passe actuel ;
- le nouveau mot de passe ;
- la confirmation du nouveau mot de passe.

Des contrôles côté frontend vérifient que le nouveau mot de passe contient au moins huit caractères et que les deux saisies du nouveau mot de passe correspondent. Le backend vérifie également l'ancien mot de passe avant d'enregistrer le nouveau hash BCrypt.

Après une modification réussie, les champs du formulaire sont réinitialisés et un message de retour est affiché. Les tests de persistance et les cas d'erreur doivent encore être déroulés dans l'application avec MySQL.

## 6. Configuration technique et sécurité

La configuration de sécurité a été adaptée pour permettre les échanges entre le frontend Vite et le backend Spring Boot. L'origine locale `http://localhost:5173` est autorisée par la configuration CORS. Le bean `BCryptPasswordEncoder` est déclaré pour l'encodage et la vérification des mots de passe.

À ce stade, la configuration reste temporaire : CSRF est désactivé, HTTP Basic et le formulaire Spring Security sont désactivés, et les requêtes sont encore autorisées avec `permitAll`. Cette configuration a facilité le développement et les premiers échanges entre le frontend et le backend, mais elle ne constitue pas une sécurisation suffisante pour une mise en production.

La configuration de la connexion à MySQL utilise une variable d'environnement `DB_PASSWORD` pour éviter d'inscrire le mot de passe de la base directement dans le fichier `application.properties`.

## 7. Intégration dans l'espace étudiant

Le composant principal `App.jsx` a été adapté pour organiser le parcours utilisateur :

- l'application affiche la page de connexion lorsque l'utilisateur n'est pas authentifié ;
- un lien permet d'accéder au formulaire d'inscription ;
- après une connexion réussie, l'utilisateur arrive sur le tableau de bord ;
- l'espace étudiant conserve les entrées de navigation vers le matching, les groupes de travail, les espaces de travail et l'équivalence des matières ;
- une entrée « Mon profil » a été ajoutée dans la version restaurée de l'interface ;
- une action de déconnexion permet de revenir au parcours de connexion et de réinitialiser les informations de l'étudiant connecté.

La version complète de l'interface a été reconstruite à partir de la dernière version complète disponible, afin de conserver le tableau de bord et les fonctionnalités déjà présentes au lieu de repartir d'une application simplifiée.

Lors de la reprise de l'interface, un décalage entre les classes CSS et la structure React a provoqué un affichage sans la mise en forme attendue. La feuille `frontend/src/App.css` a donc été reprise pour rétablir la barre latérale, la zone principale, le tableau de bord, les cartes et l'adaptation aux petits écrans. La validation visuelle de cette correction reste à effectuer dans le navigateur.

## 8. État d'avancement de l'authentification et du profil

| Élément | État |
|---|---|
| Ajout de `password_hash` à la table `etudiant` | Réalisé et vérifié dans MySQL |
| `BCryptPasswordEncoder` | Déclaré dans `SecurityConfig` |
| Backend d'inscription (`InscriptionService`, `InscriptionController`) | Développé ; tests fonctionnels à compléter |
| Page React d'inscription | Développée |
| Backend de connexion (`ConnexionService`, `ConnexionController`) | Développé ; tests fonctionnels à compléter |
| Page React de connexion | Développée |
| Vérification du mot de passe avec BCrypt | Intégrée au service de connexion |
| Consultation du profil | Développée |
| Modification des informations du profil | Développée |
| Changement du mot de passe | Développé côté frontend et backend |
| Validation minimale du nouveau mot de passe et confirmation | Intégrée côté frontend |
| Intégration du profil dans la navigation | Ajoutée dans la version restaurée de `App.jsx` |
| Déconnexion et retour à l'écran de connexion | Ajoutés dans la version restaurée de `App.jsx` |
| Validation visuelle complète de l'interface | En cours, CSS à vérifier dans le navigateur |
| Tests de bout en bout inscription / connexion / profil | À réaliser |
| Gestion sécurisée de session ou jeton | À mettre en place |
| Renforcement de Spring Security et protection des routes | À réaliser |

## 9. Perspectives

Les prochaines étapes de ce chantier transversal sont les suivantes :

1. Finaliser et vérifier l'affichage de l'interface principale et des formulaires d'authentification.
2. Tester une inscription complète et vérifier la création du compte dans MySQL.
3. Tester une connexion avec un compte existant, un mauvais mot de passe et une adresse inconnue.
4. Vérifier la consultation et la modification du profil, puis contrôler la persistance des changements dans MySQL.
5. Tester le changement de mot de passe avec un ancien mot de passe incorrect, un nouveau mot de passe trop court et une confirmation différente.
6. Mettre en place une véritable gestion de l'authentification et de la session utilisateur, puis protéger les routes et les opérations sensibles.
7. Reprendre les tests de F6 avec plusieurs comptes étudiants afin de valider le parcours complet des demandes et la création des groupes.

Ce travail fournit une première base pour disposer d'un compte étudiant et d'un espace personnel. Il reste à achever les tests de bout en bout et à renforcer la sécurité avant de considérer l'authentification comme finalisée.
