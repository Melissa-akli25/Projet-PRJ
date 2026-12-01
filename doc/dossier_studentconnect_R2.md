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
