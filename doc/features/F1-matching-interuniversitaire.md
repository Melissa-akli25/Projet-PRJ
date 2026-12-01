# F1 : Matching interuniversitaire

| | |
|---|---|
| Version | v0.1.0 |
| Responsable | Melissa AKLI (`@à-compléter`) |
| Algorithme(s) | Algorithme de matching multicritère |

## 1. Idéation

### Besoin

Les étudiants rencontrent parfois des difficultés pour trouver d'autres étudiants capables de les accompagner dans leur apprentissage, notamment lorsqu'ils recherchent des compétences ou des connaissances complémentaires.

Cette difficulté est accentuée lorsque les étudiants appartiennent à des universités différentes : ils ne disposent pas nécessairement d'un moyen simple pour identifier des personnes partageant les mêmes matières ou possédant les compétences recherchées.

La fonctionnalité Matching interuniversitaire vise à mettre en relation des étudiants issus de différentes universités en fonction de leur formation, de leurs matières et de leurs compétences.

L'objectif est de faciliter l'entraide, le partage de connaissances et la création de groupes de travail interuniversitaires.

### Scénarios d'usage

- *En tant qu'étudiant*, je souhaite trouver des étudiants d'autres universités suivant une formation similaire afin de partager des connaissances et de travailler ensemble.
- *En tant qu'étudiant*, je souhaite identifier des personnes maîtrisant certaines matières afin de bénéficier de leur aide.
- *En tant qu'étudiant*, je souhaite découvrir des étudiants ayant des compétences complémentaires aux miennes afin de favoriser l'entraide.
- *En tant qu'étudiant*, je souhaite consulter les profils correspondant à mes critères afin de choisir les personnes avec lesquelles je souhaite entrer en contact.

### Modèle

La fonctionnalité repose sur les principales entités suivantes :

- **Étudiant** : représente un utilisateur inscrit sur la plateforme.
- **Université** : représente l'établissement auquel appartient l'étudiant.
- **Formation** : représente le cursus suivi par l'étudiant.
- **Matière** : représente les enseignements suivis ou maîtrisés.
- **Compétence** : représente les connaissances ou capacités déclarées par l'étudiant.

**Relation entre les entités :**

- Un étudiant appartient à une université.
- Un étudiant est associé à une formation.
- Un étudiant peut déclarer plusieurs matières et compétences.
- Plusieurs étudiants peuvent partager une même matière ou compétence.

**Entité pivot :** Étudiant.

**Invariants :**

- Un étudiant ne peut pas être proposé dans ses propres résultats.
- Les étudiants proposés doivent appartenir à une université différente.
- Les profils doivent disposer des informations nécessaires au calcul du matching.
- Un profil incomplet ne doit pas produire un résultat incohérent.

Ces règles seront vérifiées dans la couche métier du backend.

### Algorithme

**Principe : matching multicritère avec classement des candidats.**

L'algorithme analyse les profils des étudiants afin d'identifier ceux qui correspondent le mieux aux caractéristiques recherchées.

Les critères envisagés sont :

1. **Formation** : proximité entre les formations des étudiants.
2. **Matières** : nombre et pertinence des matières communes ou recherchées.
3. **Compétences** : correspondance entre les compétences recherchées et celles déclarées par les autres étudiants.

**Déroulement :**

1. Récupérer le profil de l'étudiant demandeur.
2. Identifier les autres étudiants inscrits sur la plateforme.
3. Écarter son propre profil et les étudiants de la même université.
4. Comparer les formations, les matières et les compétences.
5. Calculer un score de correspondance pour chaque candidat.
6. Classer les candidats selon leur score.
7. Retourner les profils les plus pertinents.

**Calcul du score :**

Le score global reposera sur une combinaison pondérée des différents critères :

Score = (poids formation × score formation) + (poids matières × score matières) + (poids compétences × score compétences).

Les poids et les méthodes de calcul de chaque critère seront définis et justifiés pendant la conception détaillée.

**Structures de données envisagées :**

- Listes pour parcourir les étudiants candidats.
- Ensembles (`Set`) pour comparer efficacement les matières et les compétences.
- Liste de résultats pour conserver et classer les scores obtenus.

**Complexité :**

Pour N étudiants candidats et K critères comparés, le parcours et le calcul des scores présentent une complexité dépendant du nombre de candidats et des données à comparer. Le classement final peut nécessiter un coût supplémentaire de l'ordre de O(N log N).

**Alternatives écartées :**

Une simple recherche par formation ou par matière ne permettrait pas de prendre en compte plusieurs critères simultanément. Le matching multicritère permet donc un classement plus pertinent.

### Impact sur les couches

- **BD** : exploitation des tables Étudiant, Université, Formation, Matière et Compétence. Création éventuelle de tables complémentaires selon le modèle de données existant. Migration Flyway `V1__matching_interuniversitaire.sql` si nécessaire.
- **Back** : module `matching` comprenant les éléments métier, le service de calcul du matching et les composants d'accès aux données.
- **API** : `GET /api/v1/matches` pour récupérer les profils correspondant à l'étudiant connecté.
  - `200` : résultats retournés.
  - `400` : paramètres invalides.
  - `401` : utilisateur non authentifié.
  - `500` : erreur interne.
- **Front** : écran de recherche et de résultats présentant les profils recommandés, leurs formations, leurs matières et leurs compétences.

### Critères d'acceptation

- [ ] L'étudiant peut obtenir une liste de profils provenant d'autres universités.
- [ ] Son propre profil n'apparaît jamais dans les résultats.
- [ ] Les étudiants de la même université sont exclus.
- [ ] Les candidats sont classés selon leur score de correspondance.
- [ ] Les profils incomplets sont correctement traités.
- [ ] Une liste vide est retournée lorsqu'aucun candidat ne correspond.
- [ ] Les erreurs et les accès non autorisés sont correctement gérés.

### Limites connues

- Le matching dépend de la qualité et de la complétude des profils renseignés.
- La première version repose sur les informations déclarées par les étudiants.
- La pertinence des correspondances dépendra des critères et des pondérations retenus.
- La fonctionnalité ne garantit pas la disponibilité ou la volonté des étudiants de collaborer.
- Les recommandations ne prennent pas encore en compte les disponibilités, les préférences de communication ou la localisation.
- Une amélioration de l'algorithme pourra être envisagée à partir des retours des utilisateurs.

## 2. Bilan (à compléter en fin de feature)

### Tests

À compléter après le développement :

- Tests unitaires de l'algorithme.
- Tests des règles métier et des cas particuliers.
- Tests d'intégration avec la base de données.
- Tests des endpoints REST.
- Mesure de la couverture du code.

### Part IA / part humaine

À compléter à la fin de la feature selon les contributions réellement effectuées.

| Compétence | Part IA | Plafond |
|---|---|---|
| Idéation | À évaluer | 30 % |
| Conception | À évaluer | 30 % |
| Spécification | À évaluer | 40 % |
| Algorithmique | À évaluer | 30 % |
| Validation | À évaluer | 20 % |
| Code | À évaluer | 70 % |
| Tests | À évaluer | 60 % |
| CI/CD | À évaluer | 80 % |
| Rédaction | À évaluer | 70 % |
| Débogage | À évaluer | 70 % |