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
- `Subject` : objet métier représentant une matière avec son identifiant, son intitulé, son contenu, son nombre d'ECTS et l'identifiant de son université (`universityId`). Dans la persistance F2, cet objet est lu et écrit dans l'entité JPA `Cours`, stockée dans la table `cours` et rattachée directement à une université, sans rattachement à une formation.
- `SubjectMatch` : représente un résultat de recherche, c'est-à-dire une matière équivalente associée à son score.

**Objets valeur**

- `SimilarityScore` : représente un score de similarité compris entre 0 et 1.

### Distinction entre matière (F1) et cours (F2)

Dans F1, la table `matiere` sert à répertorier les matières associées aux étudiants. Elle contient un nom et une description, mais n'est pas liée directement à une université et ne possède pas d'ECTS ni de contenu détaillé.

Pour F2, nous avons choisi d'utiliser une table `cours` distincte. Elle permet d'associer chaque cours à une université et de stocker son titre, son contenu et ses ECTS. Cela permet notamment de comparer les cours de différentes universités, même lorsqu'ils portent le même nom.

Les deux tables ont donc des rôles différents : `matiere` sert au catalogue de F1, tandis que `cours` contient les informations nécessaires à la recherche d'équivalences de F2. Aucune relation entre les deux tables n'existe actuellement.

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

Les tests unitaires couvrent la pondération 70 % / 30 %, les composantes de similarité et les seuils et limites des cas d'usage. La symétrie du score complet reste à vérifier explicitement.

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
  - Le script F1 crée notamment les tables `universite`, `formation` et `matiere`.
  - Le script F2 crée la table `cours`, avec les colonnes `titre`, `contenu`, `ects` et `universite_id`. Chaque cours est rattaché directement à une université existante ; le titre est unique dans cette université et le nombre d'ECTS doit être positif.
  - La table `cours` est distincte de la table F1 `matiere` et n'est pas rattachée à `formation` dans l'implémentation actuelle.
  - Aucune table supplémentaire n'est nécessaire pour stocker les équivalences : elles sont calculées à chaque recherche.

- **Back** :
  - `domain` : `Subject`, `SubjectMatch`, `SimilarityScore`, `TextNormalizer` et `SimilarityCalculator` ;
  - `application` : `SubjectRepository`, `SubjectWriter`, `CreateSubject`, `FindEquivalentSubjects` et `SearchEquivalentSubjectsByText` ;
  - `adapters` : entité JPA `Cours`, repositories JPA des cours et des universités (`CoursJpaRepository`, `UniversiteJpaRepository`), adaptateurs `JpaSubjectRepository` et `JpaSubjectWriter`, contrôleurs REST et DTO.

- **API** (`/api/v1`) :

  | Méthode | Route | Rôle |
  |---|---|---|
  | `GET` | `/subjects` | Lister les matières enregistrées avec leur université et leurs ECTS. |
  | `POST` | `/subjects` | Enregistrer une matière avec `title`, `content`, `ects` et l'identifiant d'une université existante (`universityId`). |
  | `GET` | `/subjects/{id}/equivalents?minScore=&limit=` | Obtenir les matières équivalentes à une matière enregistrée. |
  | `POST` | `/subjects/equivalents/search` | Rechercher à partir de `title`, `content` et `sourceUniversityId` (obligatoires) ; `minScore` et `limit` sont facultatifs. |
  | `GET` | `/universities` | Obtenir la liste des universités disponibles. |

  Les erreurs sont renvoyées au format `application/problem+json` : matière inconnue en `404` et paramètres invalides en `400`. Les routes sont documentées avec OpenAPI.

- **Front** : écran de recherche permettant de saisir l'intitulé et le contenu d'une matière, puis d'afficher les matières similaires avec leur score. Il permet également de consulter les équivalences d'une matière déjà enregistrée.

### Critères d'acceptation

| Critère | État | Preuve ou vérification restante |
|---|---|---|
| Deux matières ayant un contenu et un intitulé identiques obtiennent un score de 1,0. | Partiellement testé | Les tests vérifient séparément les scores parfaits de Dice et du cosinus ainsi que la combinaison de deux scores parfaits ; un test de bout en bout du calcul pour une paire de matières reste à ajouter. |
| Deux matières sans mot commun dans leur contenu et sans paire de lettres consécutives commune dans leurs intitulés obtiennent un score de 0,0. | Partiellement testé | Les composantes Dice et cosinus sont testées séparément ; le cas combiné complet reste à vérifier explicitement. |
| Le score est symétrique : `score(A, B) = score(B, A)`. | Non validé | Aucun test explicite de symétrie du score complet n'est présent. |
| Les accents, la casse et les mots vides n'influencent pas la comparaison. | Testé au niveau du domaine | Les tests de normalisation couvrent les accents, la casse et les mots vides. |
| Les résultats ne contiennent jamais une matière de la même université que la matière source. | Testé dans les cas d'usage | Les tests couvrent l'exclusion de l'université source ; la recherche textuelle teste aussi l'exclusion des matières sans université et conserve une matière d'une autre université. |
| Les résultats sont triés par score décroissant et respectent `minScore` et `limit`. | Testé dans les cas d'usage | Ces comportements ont des tests pour la recherche textuelle et la recherche depuis une matière enregistrée. |
| Un intitulé ou un contenu vide est refusé avec une erreur `400`. | Partiellement testé | MockMvc vérifie un titre vide ; un test HTTP explicite pour un contenu vide reste à ajouter. |
| Les endpoints sont accessibles dans Swagger UI et leurs tests passent. | Partiellement testé | Les routes sont couvertes par MockMvc ; l'affichage et l'accès dans Swagger UI restent à vérifier manuellement. |
| L'utilisateur peut rechercher une matière depuis le front et consulter les équivalents avec leur score. | À vérifier manuellement | Les deux parcours sont implémentés dans React, mais aucun test frontend automatisé n'est défini. |

### Limites connues

- La version 0.1.0 compare les intitulés et les contenus à partir des mots utilisés, sans comprendre leur sens comme pourrait le faire un modèle de langage.
- Les pondérations (70 % contenu, 30 % intitulé) et le seuil par défaut (`minScore = 0,30`) sont des paramètres initiaux qui pourront être ajustés.
- Les similarités sont calculées à chaque recherche. Aucun précalcul ni cache n'est prévu en v0.1.0.
- La version 0.1.0 vise un corpus de quelques milliers de matières. Les performances sur des volumes plus importants restent à évaluer.

## 2. Bilan

### Tests

**Tests réalisés et stratégie de vérification :**

- Tests unitaires du domaine et des algorithmes.
- Tests des cas d'usage avec un faux dépôt en mémoire.
- Tests des contrôleurs avec MockMvc.
- Tests de persistance JPA configurés pour MySQL, avec le schéma initialisé manuellement par les scripts SQL F1 puis F2. Aucun moteur H2 n'est configuré.
- Vérification manuelle des parcours React ; aucun test frontend automatisé n'est défini.

**Bilan du dernier passage ciblé :**

- Tests de domaine : 43 réussis.
- Tests de cas d'usage : 12 réussis.
- Tests MockMvc : 19 réussis.
- Tests de persistance MySQL : 6 présents, non exécutés lors du dernier passage ciblé.
- Tests frontend automatisés : aucun défini.
- Couverture du module : non mesurée.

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
