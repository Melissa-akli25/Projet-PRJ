# MIAGE Connect – Avancement du projet

## 1. Environnement de développement

Mise en place de l'environnement backend avec les technologies suivantes :

- Java 21
- Spring Boot 4.2
- Maven
- MySQL 8.0
- Spring Data JPA
- Scripts SQL d'initialisation manuelle
- Spring Web

## 2. Configuration du backend

Création du projet Spring Boot et mise en place de sa structure.

Organisation des packages Java :

- `controller` : gestion des API REST.
- `dto` : objets d'échange de données.
- `entity` : entités métier.
- `repository` : accès aux données.
- `service` : logique métier.
- `matching` : algorithme de matching.

Connexion entre Spring Boot et la base de données MySQL vérifiée.

## 3. Fonctionnalité F1 – Matching interuniversitaire

Objectif : mettre en relation des étudiants issus d'universités différentes selon plusieurs critères :

- Formation.
- Matières.
- Compétences.

Le principe retenu repose sur un matching multicritère permettant de comparer et de classer les profils étudiants.

## 4. Première version du modèle de données

Création de la base `miage_connect` sous MySQL.

Les tables définies sont :

- `universite`
- `formation`
- `etudiant`
- `matiere`
- `etudiant_matiere`
- `competence`
- `etudiant_competence`

Mise en place des relations entre les tables avec des clés primaires et étrangères.

## 5. État d'avancement

Les éléments suivants sont réalisés :

- Installation et configuration de l'environnement Java.
- Création du backend Spring Boot.
- Organisation des packages.
- Configuration de la connexion MySQL.
- Création du premier modèle relationnel SQL.
- Vérification de la connexion entre Spring Boot et MySQL.

## 6. Prochaines étapes

- Validation du modèle de données avec l'équipe.
- Intégration du script SQL dans le projet Git.
- Création des entités Java et des repositories.
- Développement et tests de l'algorithme de matching.
- Création des API REST.
- Intégration avec le frontend React.

**Remarque :** le modèle de données présenté constitue une première proposition pour F1. Il pourra évoluer après validation et coordination avec les autres fonctionnalités du projet.
