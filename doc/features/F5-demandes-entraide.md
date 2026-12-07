# F5 : Gestion des demandes d'entraide

| | |
|---|---|
| Version | v0.1.0 |
| Responsable | Hélios LOTT (`@helioslt`) |
| Algorithme(s) | Normalisation des compétences (distance de Levenshtein) ; détection des demandes similaires (similarité de Jaccard) |

## 1. Idéation

### Besoin

Lorsqu'un étudiant bloque sur une matière, il doit pouvoir décrire ses difficultés et les rendre visibles auprès des autres étudiants, y compris ceux des autres universités.

Les données se dégradent rapidement lorsqu'elles sont saisies librement :
- **des compétences identiques se dupliquent** (« JAVA », « Java », « Programmation Java »), ce qui peut rendre le référentiel inexploitable pour F1 et F14 ;
- **les demandes se répètent** : plusieurs étudiants partagent la même difficulté et, résultat, les réponses peuvent se disperser et se répéter.

En bref, F5 permet de publier, de consulter et de faire évoluer les demandes. Elle normalise les compétences saisies et signale chaque demande similaire déjà ouverte. Le choix de l'étudiant qui aidera relève quant à lui de F14.

### Scénarios d'usage

- *En tant qu'étudiant bloqué*, je publie une demande (matière, titre, description, compétences recherchées) **afin d'obtenir de l'aide**. Si je saisis « Programation objet », l'application me propose *Programmation objet*.
- *En tant qu'étudiant sur le point de publier*, je vois les demandes ouvertes similaires dans la même matière **afin de suivre l'une d'elles plutôt que de créer un doublon**. Ce signalement ne bloque jamais la publication.
- *En tant qu'étudiant qui veut aider*, je filtre les demandes par matière, compétence et statut **afin de trouver celles auxquelles je peux répondre**.
- *En tant qu'auteur*, je fais évoluer le statut de ma demande **afin d'indiquer si elle attend encore de l'aide**.

### Modèle

Entité pivot : **`DemandeEntraide`**. Elle est liée à `Etudiant` (son auteur), à `Matiere` et à plusieurs `Competence`. Ces trois entités existent déjà.

| Élément | Invariants (vérifiés à la construction) |
|---|---|
| `DemandeEntraide` | auteur actif, matière, titre de 5 à 120 caractères, description de 20 à 2 000 caractères, **1 à 5 compétences distinctes** |
| `LibelleCompetence` (objet valeur) | non vide ; égalité sur la forme normalisée (« Java » = « JAVA ») |
| `StatutDemande` (enum, pattern State) | OUVERTE → EN_COURS ou FERMEE ; EN_COURS → OUVERTE, RESOLUE ou FERMEE ; RESOLUE et FERMEE sont finaux |

Seul l'auteur peut changer le statut de sa demande.

### Algorithme

**A. Normalisation et rapprochement des compétences**
1. `normaliser(x)` : supprimer les espaces en début et en fin, passer en minuscules, retirer les accents (Unicode NFD), remplacer la ponctuation par des espaces (en conservant `+` et `#`), puis réduire les espaces multiples.
2. Si la forme normalisée existe déjà dans le référentiel, on réutilise la compétence existante.
3. Sinon, on calcule `sim = 1 − lev(x, c) / max(|x|, |c|)` pour chaque compétence `c` du référentiel, où `lev` est la distance de Levenshtein **calculée sur les formes normalisées** de `x` et de `c`. Les compétences avec `sim ≥ 0,8` sont proposées en suggestion. **Si plus de 3 dépassent le seuil, on garde les 3 de plus forte similarité.** Si aucune n'atteint le seuil, c'est une nouvelle compétence.
4. Pour un libellé de 3 caractères ou moins, seule la correspondance exacte compte, pour éviter que « C » soit rapproché de « R ».

*Exemple :* après normalisation, `programation objet` fait 18 caractères et `programmation objet` en fait 19. Il suffit d'insérer un « m » pour passer de l'un à l'autre, donc `lev = 1` et `sim = 1 − 1/19 ≈ 0,947`. C'est au-dessus de 0,8, donc c'est une suggestion.

*Saut du calcul :* `sim ≥ 0,8` équivaut à `lev ≤ 0,2 × max(|x|, |c|)`. Or la distance est toujours au moins égale à la différence de longueur des deux chaînes. On peut donc sauter `c` sans calculer `lev` dès que `| |x| − |c| | > 0,2 × max(|x|, |c|)`. Par exemple, pour 19 caractères, on tolère au plus 3 éditions (0,2 × 19 = 3,8).

*Complexité :* avec n compétences de L caractères au plus :
- en temps, O(n·L²) : n comparaisons, à O(L²) chacune ;
- en mémoire, O(L) : la programmation dynamique ne garde que deux lignes de la matrice.

**B. Détection des demandes similaires**
On calcule `score = 0,7 × J(compétences) + 0,3 × J(mots du titre sans mots vides)`, où `J(A,B) = |A∩B| / |A∪B|` est la similarité de Jaccard. Le calcul ne porte que sur les demandes **ouvertes de la même matière**. On renvoie celles dont `score ≥ 0,5` (3 au plus), par ordre décroissant.

*Exemple :* on compare la nouvelle demande « Comprendre l'héritage et le polymorphisme » {poo, java} à la demande existante « Problème avec le polymorphisme en Java » {poo, java}.
- Compétences : elles sont identiques, donc J = 2/2 = 1.
- Mots du titre, une fois les mots vides retirés : {comprendre, heritage, polymorphisme} d'un côté, {probleme, polymorphisme, java} de l'autre. Ils ont 1 mot en commun sur 5 mots distincts, donc J = 1/5 = 0,2.
- Score : 0,7 × 1 + 0,3 × 0,2 = **0,76**. C'est au-dessus de 0,5, donc la demande est signalée.
*Complexité :* O(d·(k+t)) avec des `HashSet`, plus O(d log d) pour le tri. Ici d est le nombre de demandes ouvertes, k le nombre de compétences et t le nombre de mots du titre.

**Alternatives écartées :**
- la comparaison exacte seule laisse passer les fautes de frappe ;
- avec Soundex, le codage phonétique est pensé pour l'anglais ;
- les embeddings sont peu explicables et trop lourds ;
- TF-IDF sur les descriptions est déjà couvert par F2 et F8 ;
- bloquer les doublons empêcherait de demander de l'aide en cas de faux positif.

### Impact sur les couches

- **BD** : script `database/migrations/miage_connect_f5.sql` avec les tables `demande_entraide` (CHECK sur le statut, index sur `matiere_id, statut`) et `demande_competence` (clé primaire composite). Les tables `etudiant`, `matiere` et `competence` ne sont pas modifiées.
- **Back** : `domain/entraide` en Java pur (`StatutDemande`, `LibelleCompetence`, `NormalisateurCompetence`, `RapprocheurCompetences`, `DetecteurDemandesSimilaires`), `entity`, `repository`, `service/DemandeEntraideService`, `dto/entraide`, `controller`.
- **API** (erreurs en `problem+json`) :
  - `POST /api/v1/demandes-entraide` : 201 / 400 / 404 ;
  - `GET /api/v1/demandes-entraide?matiereId=&competence=&statut=` : 200 ;
  - `GET /api/v1/demandes-entraide/{id}` : 200 / 404 ;
  - `PATCH /api/v1/demandes-entraide/{id}/statut` : 200 / 403 / 404 / 409 ;
  - `POST /api/v1/demandes-entraide/similaires` : 200 ;
  - `GET /api/v1/competences/rapprochement?libelle=` : 200 / 400.
- **Front** : `frontend/src/entraide/`, avec un formulaire de publication (suggestions de compétences, encart des demandes similaires), une liste filtrable et une page de détail.

### Critères d'acceptation

- [ ] Une demande valide est créée au statut OUVERTE ; une demande invalide (0 ou plus de 5 compétences, titre ou description hors limites) renvoie 400.
- [ ] Une matière ou un étudiant inconnu renvoie 404 ; un étudiant inactif ne peut pas publier.
- [ ] « JAVA » et « Modélisation SQL » sont rattachés aux compétences existantes *Java* et *Modélisation SQL*.
- [ ] « Programation objet » produit la suggestion *Programmation objet* ; un libellé de 3 caractères ou moins n'est jamais rapproché d'un autre.
- [ ] Seules les demandes ouvertes de la même matière avec un score ≥ 0,5 sont signalées, 3 au plus, triées par score.
- [ ] Une transition de statut interdite renvoie 409 ; un étudiant autre que l'auteur reçoit 403.

### Limites connues

- Pas d'authentification en v0.1.0 : l'identifiant de l'auteur est transmis dans la requête.
- Levenshtein ne comprend pas les synonymes (« BDD » ≠ « bases de données »).
- Les seuils (0,8 et 0,5) et les poids (0,7 / 0,3) sont empiriques et seront à ajuster sur le jeu de données.
- L'unicité en base porte sur `competence.nom` brut ; ajouter une colonne normalisée est à discuter avec F1.

## 2. Bilan (à compléter en fin de feature)

### Tests

<!-- Nombre de tests par type, propriétés vérifiées, couverture du module. -->

**Tests de scénario prévus** : on saisit une même notion sous plusieurs formes et on observe le comportement des deux algorithmes. Les résultats attendus ont été vérifiés en exécutant le prototype de l'algorithme.

| # | Saisie | Résultat attendu | Ce que le test montre |
|---|---|---|---|
| T1 | Trois demandes dont la compétence est « Java », « java » puis « Programmation Java » | « Java » et « java » donnent la même compétence (EXACTE). « Programmation Java » devient une **nouvelle** compétence (distance trop grande). La 2ᵉ demande est signalée comme similaire à la 1ʳᵉ (score ≥ 0,7) ; la 3ᵉ ne l'est pas à cause des compétences (score ≈ 0,1). | La normalisation supprime les doublons de casse et d'accents, mais pas les variantes de formulation. |
| T2 | Deux demandes de même titre, l'une avec la compétence « POO », l'autre avec « Programmation orientée objet » | Deux compétences distinctes (NOUVELLE). Score = 0,3 (seule la partie titre compte) : pas de signalement. | Confirme une limite connue : Levenshtein ne relie pas un sigle à sa forme longue. |

Ces deux tests vérifient volontairement des **limites** de l'algorithme autant que son bon fonctionnement. Le résultat attendu est inscrit dans le test, pour qu'un changement de comportement soit détecté.

### Part IA / part humaine

<!-- Valeurs déclarées pour cette feature (mêmes axes que doc/part-ia.json) et explication des dépassements de plafond. -->

*État après l'idéation et le prototype de l'algorithme. Les axes encore « à venir » seront renseignés au fil des étapes suivantes.*

| Compétence | Part IA | Plafond |
|---|---|---|
| Idéation | 35 % | 30 % |
| Conception | 40 % | 30 % |
| Spécification | 50 % | 40 % |
| Algorithmique | 35 % | 30 % |
| Validation | 0 % | 20 % |
| Code | 20 % | 70 % |
| Tests | 30 % | 60 % |
| CI/CD | à venir | 80 % |
| Rédaction | 60 % | 70 % |
| Débogage | 40 % | 70 % |

**Explication des dépassements.**
- *Idéation.* Le besoin vient du scénario 5 du dossier, rédigé par l'équipe. L'IA a proposé trois pistes d'algorithme ; le responsable a retenu la combinaison A + B et a reformulé le besoin et les alternatives.
- *Algorithmique.* Les formules et les seuils ont été proposés par l'IA. Le responsable a refait les calculs à la main, a précisé la condition d'élagage et la règle des 3 meilleures suggestions, puis a implémenté les deux algorithmes en ajoutant ses propres optimisations (tas de taille 3, tolérance d'arrondi).
- *Conception et spécification.* L'IA a rédigé une première version du modèle, des endpoints et des critères d'acceptation. Le responsable les a relus et ajustés.
- *Code et débogage.* Le code est écrit par le responsable. L'IA l'a relu et a proposé des corrections (saisie vide, comparaison au seuil en entiers, départage des égalités, suppression d'une duplication).
- *Tests.* Les scénarios T1 et T2 sont proposés par le responsable ; l'IA les a reformulés et a calculé les résultats attendus.
- *Validation.* Elle est entièrement humaine : la fiche est validée par un autre membre de l'équipe.
