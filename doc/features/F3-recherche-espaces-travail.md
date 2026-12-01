# F3 : Recherche-espaces-travail

| | |
|---|---|
| Version | v0.1.0 |
| Responsable | Yasmine HADDAG (`@yasminehdg`) |
| Algorithme(s) | Filtrage multicritère avec score pondéré |

## 1. Idéation

### Besoin
La recherche d'un espace de travail adapté représente une difficulté pour les étudiants qui ne peuvent pas toujours travailler chez eux ou qui souhaitent trouver un environnement favorable à leurs révisions.

Les solutions existantes permettent principalement de localiser des bibliothèques ou des lieux de travail, mais ne prennent pas nécessairement en compte l'ensemble des contraintes propres à une séance d'étude.

Un étudiant peut avoir besoin d'un espace situé à proximité, ouvert pendant toute la durée de sa séance, disposant du Wi-Fi et de prises électriques, et offrant un environnement calme.

L'objectif de cette fonctionnalité est donc de permettre aux étudiants de rechercher des espaces de travail selon leurs contraintes et leurs préférences. StudentConnect filtre les lieux incompatibles, classe les espaces restants selon un score de pertinence et explique les raisons de ses recommandations.

La fonctionnalité vise ainsi à aider l'étudiant à choisir un espace réellement adapté à ses besoins, plutôt que de simplement lui fournir une liste de lieux.

### Scénarios d'usage
#### Scénario principal : trouver un espace adapté à une séance de révision

- *En tant qu'étudiante préparant un examen*, je souhaite trouver un espace de travail situé à proximité, ouvert pendant toute la durée de ma séance et disposant des équipements nécessaires, afin de pouvoir réviser dans de bonnes conditions.

**Déroulement :**

1. L'étudiante ouvre StudentConnect et accède à la recherche d'espaces de travail.
2. Elle indique sa localisation et définit une distance maximale de 3 km.
3. Elle renseigne son créneau de travail, de 17 h à 20 h.
4. Elle sélectionne le Wi-Fi et les prises électriques comme équipements obligatoires.
5. Elle indique qu'elle préfère un environnement calme.
6. L'application élimine les espaces qui ne respectent pas les contraintes obligatoires.
7. Elle calcule un score de pertinence pour chaque espace restant et classe les résultats.
8. L'étudiante consulte les espaces proposés, leur distance, leurs équipements, leurs horaires et les raisons de leur classement.
9. Elle compare les résultats et sélectionne l'espace qui correspond le mieux à ses besoins.
10. Elle consulte son adresse et peut accéder à un service externe de cartographie pour préparer son déplacement.

L'étudiante peut ainsi passer de la recherche à un choix concret sans devoir comparer manuellement de nombreux lieux.

#### Scénario alternatif : aucun espace ne correspond aux contraintes

- *En tant qu'étudiant ne trouvant aucun espace correspondant à mes critères*, je souhaite être informé de l'absence de résultats et pouvoir modifier mes préférences, afin d'effectuer une nouvelle recherche sans recommencer entièrement.

**Déroulement :**

1. L'étudiant lance une recherche avec des contraintes précises.
2. L'application ne trouve aucun espace respectant l'ensemble des critères obligatoires.
3. Elle affiche un message indiquant qu'aucun résultat ne correspond à la recherche.
4. L'étudiant peut modifier ses critères, par exemple augmenter la distance maximale ou changer son créneau.
5. Il relance la recherche et consulte les nouveaux résultats.

Les critères obligatoires ne sont jamais ignorés automatiquement : c'est l'étudiant qui décide de les modifier.

#### Scénario alternatif : plusieurs espaces correspondent à la recherche

- *En tant qu'étudiant ayant plusieurs espaces compatibles avec mes contraintes*, je souhaite pouvoir comparer leur pertinence et comprendre leurs différences, afin de choisir celui qui convient le mieux à ma séance de travail.

**Déroulement :**

1. L'application identifie plusieurs espaces respectant les contraintes obligatoires.
2. Elle calcule leur score de pertinence à partir des préférences renseignées.
3. Elle présente les résultats par ordre décroissant de score.
4. L'étudiant consulte les détails et les raisons expliquant le classement.
5. Il sélectionne l'espace qui correspond le mieux à ses attentes.

#### Scénario alternatif : informations insuffisantes sur un espace

- *En tant qu'étudiant consultant un espace de travail*, je souhaite connaître les informations disponibles et identifier les informations manquantes, afin de ne pas choisir un lieu sur la base de données incertaines.

**Déroulement :**

1. L'étudiant consulte les résultats de sa recherche.
2. Certains espaces possèdent des informations incomplètes sur leurs horaires ou leurs équipements.
3. L'application ne considère pas une information inconnue comme une caractéristique validée.
4. Elle signale les informations indisponibles et évite de présenter ces espaces comme respectant des contraintes qui n'ont pas pu être vérifiées.


### Modèle

La fonctionnalité F3 repose sur un modèle métier permettant de représenter les espaces de travail, leurs équipements et leurs horaires d'ouverture.

Les principales entités sont les suivantes :

- **EspaceTravail** : représente un lieu dans lequel un étudiant peut travailler. Il contient notamment son identifiant, son nom, son adresse, ses coordonnées géographiques et son ambiance.
- **Equipement** : représente un équipement disponible dans un espace, par exemple le Wi-Fi, les prises électriques ou les ordinateurs.
- **EspaceEquipement** : représente l'association entre un espace de travail et ses équipements. Un espace peut disposer de plusieurs équipements et un même équipement peut être présent dans plusieurs espaces.
- **HoraireOuverture** : représente les horaires d'ouverture d'un espace selon les jours de la semaine.

Deux objets métier complémentaires sont utilisés pendant une recherche :

- **CritereRecherche** : contient les contraintes et préférences renseignées par l'étudiant, notamment sa localisation, la distance maximale, le créneau horaire, les équipements obligatoires et l'ambiance souhaitée.
- **ResultatRecherche** : contient les espaces retenus, leur distance, leur score de pertinence et les explications associées à leur classement.

Les équipements, les horaires et les caractéristiques des espaces sont stockés en base de données. Les critères de recherche et les résultats sont construits lors de l'exécution de la recherche.

Ce modèle permet de séparer les informations permanentes relatives aux espaces de travail des données propres à chaque recherche.

### Algorithme

    Vérifier les horaires d'ouverture
    Vérifier les équipements obligatoires

    Si les contraintes obligatoires sont respectées :
        Calculer le score de pertinence
        Ajouter l'espace aux résultats

Trier les résultats par score décroissant
Afficher les espaces classés à l'étudiant

Complexité :

Pour n espaces et k critères, le filtrage et l'évaluation nécessitent O(n × k). Le tri des espaces retenus nécessite au maximum O(n log n).

La complexité temporelle globale est donc O(n × k + n log n). La mémoire supplémentaire est de O(n) pour stocker les résultats.

Alternatives étudiées :

Un filtrage simple : facile à mettre en place, mais ne permet pas de classer les espaces selon leur pertinence.

Un classement par score pondéré : permet de prendre en compte les préférences de l'étudiant et de lui proposer les espaces les plus adaptés.

Des méthodes multicritères plus complexes : possibles, mais pas nécessaires pour une première version.

Nous retenons donc le filtrage suivi d'un score pondéré, car cette approche est compréhensible, adaptée au besoin et suffisamment simple à tester.

### Impact sur les couches

- **BD (MySQL)** : utilisation de la base de données MySQL commune pour stocker les espaces de travail, leurs équipements et leurs horaires d'ouverture. Les principales tables envisagées sont :
  - `espace_travail` : identifiant, nom, adresse, latitude, longitude et ambiance.
  - `equipement` : identifiant et nom de l'équipement.
  - `espace_equipement` : association entre les espaces et leurs équipements.
  - `horaire_ouverture` : horaires d'ouverture des espaces selon les jours de la semaine.

  Les tables seront reliées par les clés primaires et étrangères nécessaires.

- **Back** : création d'un module `workspace`, organisé en trois parties :
  - `domain` : représentation des espaces de travail, des équipements et des règles métier.
  - `application` : service de recherche chargé d'appliquer les filtres obligatoires, de calculer les scores et de classer les résultats.
  - `adapters` : accès aux données MySQL et récupération des espaces, équipements et horaires.

- **API** :
  - `GET /api/v1/workspaces` : récupérer la liste des espaces de travail (200 OK).
  - `GET /api/v1/workspaces/{id}` : consulter les détails d'un espace (200 OK, 404 Not Found).
  - `POST /api/v1/workspaces/search` : rechercher des espaces selon les critères fournis (200 OK, 400 Bad Request si les critères sont invalides).

- **Front** : création d'un écran de recherche d'espaces de travail permettant de renseigner la localisation, la distance maximale, les horaires, les équipements obligatoires et les préférences. Un écran de résultats présentera les espaces classés par pertinence.

### Critères d'acceptation

- [ ] L'étudiant peut saisir une localisation et définir une distance maximale pour sa recherche.
- [ ] L'étudiant peut sélectionner une plage horaire et des équipements obligatoires.
- [ ] Les espaces qui ne respectent pas les contraintes obligatoires sont exclus des résultats.
- [ ] Les espaces dont les horaires couvrent toute la durée de la séance sont conservés.
- [ ] Les espaces restants sont classés par score de pertinence décroissant.
- [ ] Chaque résultat affiche les informations utiles ainsi que les raisons de son classement.
- [ ] Si aucun espace ne correspond aux critères, un message indique qu'aucun résultat n'a été trouvé.
- [ ] Une information manquante ou inconnue n'est jamais considérée comme une contrainte vérifiée.
- [ ] Une recherche avec des critères invalides retourne une erreur explicite.

### Limites connues

- La fonctionnalité permet uniquement de rechercher et de comparer des espaces de travail ; elle ne permet pas de réserver une place.
- Les informations relatives aux espaces, aux équipements et aux horaires dépendent des données enregistrées dans la base de données.
- La disponibilité réelle des places ne peut pas être garantie en l'absence de données actualisées en temps réel.
- Le classement repose sur des critères et des pondérations définis à l'avance, qui pourront être ajustés ultérieurement.
- La navigation vers les espaces pourra être assurée par un service externe de cartographie, sans développer un système de navigation intégré.
- L'intégration de nouvelles sources de données et de critères supplémentaires pourra être envisagée dans une version future.

## 2. Bilan (à compléter en fin de feature)

### Tests
<!-- Nombre de tests par type, propriétés vérifiées, couverture du module. -->

### Part IA / part humaine
<!-- Valeurs déclarées pour cette feature (mêmes axes que doc/part-ia.json) et explication des dépassements de plafond. -->

| Compétence | Part IA | Plafond |
|---|---|---|
| Idéation | % | 30 % |
| Conception | % | 30 % |
| Spécification | % | 40 % |
| Algorithmique | % | 30 % |
| Validation | % | 20 % |
| Code | % | 70 % |
| Tests | % | 60 % |
| CI/CD | % | 80 % |
| Rédaction | % | 70 % |
| Débogage | % | 70 % |

