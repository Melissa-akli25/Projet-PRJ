# F2 : Équivalence des matières entre universités

| | |
|---|---|
| Version | v0.1.0 |
| Responsable | Kenza CHAHNAZ (`@0Kenza0`) |
| Algorithme(s) | TF-IDF + similarité cosinus et coefficient de Dice |

## 1. Idéation

### Besoin

Permettre à un étudiant de trouver, dans d'autres universités, des matières dont le contenu est similaire à celui de sa matière.

Cette recherche ne peut pas se baser uniquement sur les intitulés, qui peuvent être différents malgré des programmes proches. L'application compare donc les intitulés et les contenus pour identifier les équivalences et faciliter l'entraide entre étudiants ainsi que le partage de ressources.

### Scénarios d'usage

- *En tant qu'étudiant*, je renseigne l'intitulé et le contenu de ma matière afin de trouver des matières similaires dans d'autres universités.
- *En tant qu'étudiant*, je consulte les matières équivalentes à une matière enregistrée afin de trouver des étudiants qui suivent un enseignement similaire.

### Modèle

**Entités**

- `University` : représente une université ; contient notamment son identifiant, son nom et sa ville.
- `Formation` : représente une formation rattachée à une université ; contient notamment son identifiant, son nom et son niveau.
- `Subject` : représente une matière rattachée à une formation ; contient notamment son identifiant, son intitulé, son contenu, son nombre d'ECTS et l'identifiant de son université (nécessaire pour appliquer la règle « autre université »).
- `SubjectMatch` : représente un résultat de recherche, c'est-à-dire une matière équivalente associée à son score.

**Objets valeur**

- `SimilarityScore` : représente un score de similarité compris entre 0 et 1.

**Invariants et règles**

- Une matière doit avoir un intitulé et un contenu non vides.
- Le score de similarité doit être compris entre 0 et 1.
- Une matière équivalente doit provenir d'une autre université.
- Les résultats sont classés du plus similaire au moins similaire et respectent le score minimum (`minScore`) et le nombre maximal de résultats (`limit`).

Les matières et les scores sont vérifiés dans le domaine. Les autres règles sont appliquées lors de la recherche des équivalences.

### Algorithme

**Algorithme retenu : TF-IDF et similarité cosinus pour comparer les contenus, combinés au coefficient de Dice pour comparer les intitulés.**

1. **Normalisation du texte** : passage en minuscules, suppression des accents, de la ponctuation et des mots courants (le, la, de, des…), puis découpage en mots.

2. **Représentation du contenu (TF-IDF)** : chaque matière est représentée par un vecteur de mots pondérés. Les mots importants et peu fréquents ont un poids plus élevé que les mots courants.

3. **Comparaison des contenus** : la similarité cosinus mesure la proximité entre les vecteurs TF-IDF. Plus le score est proche de 1, plus les contenus sont similaires.

4. **Comparaison des intitulés (Dice)** : le coefficient de Dice compare les groupes de deux caractères consécutifs dans les intitulés normalisés. Il permet de reconnaître des intitulés proches même s'ils ne sont pas exactement identiques.

5. **Calcul du score final** : les deux résultats sont combinés avec une pondération de 70 % pour le contenu et de 30 % pour l'intitulé.

   `score = 0,7 × similarité du contenu + 0,3 × similarité de l'intitulé`

6. **Filtrage et classement** : les matières appartenant à d'autres universités sont conservées si leur score atteint le seuil minimum (`minScore`, fixé à 0,30 par défaut). Elles sont ensuite triées du score le plus élevé au plus faible, puis limitées au nombre de résultats demandé (`limit`).

Les pondérations (70 % / 30 %) et le seuil minimum sont configurables et feront l'objet de tests.

**Complexité**

- **Préparation des données** : `O(T)`, proportionnelle au nombre total de mots dans les matières.
- **Comparaison des matières** : `O(N × k)`, où `N` est le nombre de matières à comparer et `k` le nombre moyen de mots distincts par matière.
- **Tri des résultats** : `O(M log M)`, où `M` est le nombre de résultats retenus.

Pour quelques milliers de matières, ce temps de calcul est jugé acceptable pour la version 0.1.0. Aucun précalcul n'est donc prévu.

**Alternatives écartées**

| Alternative | Pourquoi écartée |
|---|---|
| Jaccard sur les mots | Ignore la rareté des mots et est trop sensible aux mots courants. |
| Distance de Levenshtein sur les titres seuls | Les titres peuvent être différents d'une université à l'autre alors que le contenu est proche. |
| BM25 | Adapté à la recherche de documents longs, mais considéré comme surdimensionné ici. |
| Embeddings (modèle de langage) | Introduisent une dépendance externe, donnent des résultats moins explicables et sont plus difficiles à tester de façon déterministe ; ils ne correspondent pas à l'exigence d'algorithmes en Java pur. |

### Impact sur les couches

- **BD** : évolutions du schéma réalisées à l'aide de scripts SQL préparés, validés et exécutés manuellement.
  - Réutilisation des tables `universite`, `formation` et `matiere` créées par F1.
  - Ajout des colonnes nécessaires à F2 dans `matiere` (notamment `contenu` en `TEXT` pour stocker le contenu détaillé des cours, et `ects` si cette colonne n'existe pas déjà).
  - Aucune table supplémentaire n'est nécessaire pour stocker les équivalences : elles sont calculées à chaque recherche.

- **Back** :
  - `domain` : `Subject`, `SubjectMatch`, `SimilarityScore`, `TextNormalizer`, `TfIdfVectorizer`, `SubjectSimilarityCalculator` ;
  - `application` : port `SubjectRepository` et service `FindEquivalentSubjects` ;
  - `adapters` : adaptateur de persistance JPA implémentant `SubjectRepository` (les entités JPA `University`, `Formation` et `Subject` y vivent, séparées du domaine), et contrôleur REST.

- **API** (`/api/v1`) :

  | Méthode | Route | Rôle |
  |---|---|---|
  | `POST` | `/subjects` | Enregistrer une matière avec son intitulé, son contenu et sa formation. |
  | `GET` | `/subjects/{id}/equivalents?minScore=&limit=` | Obtenir les matières équivalentes à une matière enregistrée. |
  | `POST` | `/subjects/equivalents/search` | Rechercher des matières similaires à partir d'un intitulé et d'un contenu saisis. |
  | `GET` | `/universities` | Obtenir la liste des universités disponibles. |

  Les erreurs sont renvoyées au format `application/problem+json` : matière inconnue en `404` et paramètres invalides en `400`. Les routes sont documentées avec OpenAPI.

- **Front** : écran de recherche permettant de saisir l'intitulé et le contenu d'une matière, puis d'afficher les matières similaires avec leur score. Il permet également de consulter les équivalences d'une matière déjà enregistrée.

### Critères d'acceptation

- [ ] Deux matières ayant un contenu et un intitulé identiques obtiennent un score de 1,0.
- [ ] Deux matières sans mot commun dans leur contenu et sans paire de lettres consécutives commune dans leurs intitulés obtiennent un score de 0,0.
- [ ] Le score est symétrique : `score(A, B) = score(B, A)`.
- [ ] Les accents, la casse et les mots vides n'influencent pas la comparaison.
- [ ] Les résultats ne contiennent jamais une matière de la même université que la matière source.
- [ ] Les résultats sont triés par score décroissant et respectent `minScore` et `limit`.
- [ ] Un intitulé ou un contenu vide est refusé avec une erreur `400`.
- [ ] Les endpoints sont accessibles dans Swagger UI et leurs tests passent.
- [ ] L'utilisateur peut rechercher une matière depuis le front et consulter les équivalents avec leur score.

### Limites connues

- La version 0.1.0 compare les intitulés et les contenus à partir des mots utilisés, sans comprendre leur sens comme pourrait le faire un modèle de langage.
- Les pondérations (70 % contenu, 30 % intitulé) et le seuil par défaut (`minScore = 0,30`) sont des paramètres initiaux qui pourront être ajustés.
- Les similarités sont calculées à chaque recherche. Aucun précalcul ni cache n'est prévu en v0.1.0.
- La version 0.1.0 vise un corpus de quelques milliers de matières. Les performances sur des volumes plus importants restent à évaluer.

## 2. Bilan (à compléter en fin de feature)

### Tests

**Tests prévus :**

- Tests unitaires de l'algorithme : cas limites (texte vide, un seul mot, mots répétés) et vérification des règles (symétrie, score compris entre 0 et 1, identité).
- Tests du service avec un faux dépôt en mémoire.
- Tests d'intégration de la persistance avec H2.
- Tests de l'API avec MockMvc.

**Bilan à compléter après l'implémentation :**

- Nombre de tests unitaires : à compléter.
- Nombre de tests de service : à compléter.
- Nombre de tests d'intégration : à compléter.
- Nombre de tests API : à compléter.
- Couverture du module : à compléter.

### Part IA / part humaine

La fiche d'idéation initiale a été rédigée avec l'aide de Claude, puis relue et ajustée par Kenza.

Les pourcentages seront renseignés au fur et à mesure de l'implémentation, selon la contribution réelle de l'IA et de l'humain.

| Compétence | Part IA | Plafond |
|---|---|---|
| Idéation | À compléter | 30 % |
| Conception | À compléter | 30 % |
| Spécification | À compléter | 40 % |
| Algorithmique | À compléter | 30 % |
| Validation | À compléter | 20 % |
| Code | À compléter | 70 % |
| Tests | À compléter | 60 % |
| CI/CD | À compléter | 80 % |
| Rédaction | À compléter | 70 % |
| Débogage | À compléter | 70 % |