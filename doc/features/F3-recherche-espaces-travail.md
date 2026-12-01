# F<n> : <nom de la feature>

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
<!-- Entités et objets valeur ; invariants (règles toujours vraies) et où ils sont vérifiés. Lien avec l'entité pivot. -->

### Algorithme
<!-- Principe, pseudo-code ou déroulé sur un petit exemple, complexité en temps et en mémoire,
     alternatives écartées et pourquoi, structures de données choisies. -->

### Impact sur les couches
- **BD** : migration `V<n>__<nom>.sql` (tables, contraintes)
- **Back** : module `<module>` (domain, application, adapters)
- **API** : `MÉTHODE /api/v1/...` (codes de retour)
- **Front** : <écran>

### Critères d'acceptation
- [ ] <comportement observable et testable>
- [ ] <cas d'erreur>

### Limites connues
<!-- Ce qui n'est pas traité, les simplifications assumées, les pistes pour plus tard. -->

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

