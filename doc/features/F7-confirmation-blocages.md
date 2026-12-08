# F7 : Confirmation des blocages

| | |
|---|---|
| Version | v0.2.0 |
| Responsable | Kenza CHAHNAZ (`@0Kenza0`) |
| Algorithme(s) | Comptage des confirmations actives |

## 1. Idéation

### Besoin

Lorsqu'un étudiant rencontre un blocage à l'université, il peut être difficile de savoir si d'autres étudiants vivent la même situation. La confirmation d'un signalement permet d'indiquer qu'un problème concerne plusieurs personnes. Le compteur de confirmations actives donne une indication simple de son ampleur.

### Scénarios d'usage

- *En tant qu'étudiant*, je souhaite confirmer un signalement publié qui décrit le même blocage que le mien afin d'indiquer que je rencontre aussi ce problème.
- *En tant qu'étudiant*, je souhaite retirer ma confirmation si ma situation change ou si j'ai confirmé par erreur, afin que le compteur reflète les confirmations actives.
- *En tant qu'étudiant*, je souhaite consulter les signalements publiés et leur nombre de confirmations afin de repérer les difficultés partagées.

### Modèle

F7 fonctionne de manière indépendante des autres fonctionnalités et possède son propre modèle de signalement et de confirmation.

- **Signalement** : identifiant, auteur (`etudiantId`), titre, description, statut de publication et dates de création et de publication.
- **SignalementConfirmation** : signalement, étudiant, date de confirmation et, si elle est retirée, date de retrait.

Lors de sa création, un signalement peut être enregistré en brouillon ou publié directement. Un brouillon reste invisible aux autres étudiants et ne peut pas recevoir de confirmations. Un signalement publié est visible par les autres étudiants et peut recevoir des confirmations d'étudiants de n'importe quelle université. Son auteur ne peut pas le confirmer. Un étudiant ne peut avoir qu'une confirmation active par signalement ; il peut la retirer puis confirmer à nouveau. Une confirmation retirée reste conservée, mais n'est pas comptée.

Pour le prototype, les requêtes transmettent `etudiantId`, vérifié dans la table existante `etudiant`. Ce mécanisme temporaire pourra être remplacé par une authentification sécurisée, par exemple JWT ; le lien entre la confirmation et l'étudiant sera conservé.

### Algorithme

À la création d'une confirmation, le système vérifie que l'étudiant existe, que le signalement est publié et que l'étudiant n'en est pas l'auteur. Il vérifie ensuite qu'il n'existe pas déjà de confirmation active de cet étudiant pour ce signalement. Si ces conditions sont respectées, il enregistre la confirmation. Le compteur correspond au nombre de confirmations dont la date de retrait est absente.

Lors d'un retrait, le système renseigne `date_retrait` sans supprimer la confirmation. Une nouvelle confirmation crée un nouvel enregistrement actif. Le service vérifie qu'il n'existe pas déjà de confirmation active et verrouille le signalement. La base protège également l'unicité avec la contrainte `uq_signalement_confirmation_active`.

Cette approche permet de compter les confirmations actives simplement, tout en conservant la possibilité de confirmer à nouveau après un retrait.

**Complexité algorithmique**

Les opérations reposent sur des recherches et des mises à jour en base de données, avec des index adaptés.

| Opération | Complexité |
|---|---|
| Créer une confirmation (vérification puis insertion) | \(O(\log n)\) |
| Vérifier si une confirmation active existe | \(O(\log n)\) |
| Compter les confirmations actives d'un signalement | \(O(\log n + k)\) |
| Retirer une confirmation | \(O(\log n)\) pour retrouver l'enregistrement, puis mise à jour |

Avec :
- \(n\) : nombre total de confirmations enregistrées ;
- \(k\) : nombre de confirmations du signalement parcourues dans l'index.

Ces complexités supposent les index déclarés dans le script SQL F7. Sans index adapté, le comptage des confirmations actives peut nécessiter un parcours de l'ensemble des confirmations, soit une complexité en \(O(n)\).

### Impact sur les couches

- **BD (MySQL)** : le script manuel `database/migrations/miage_connect_f7.sql`, exécuté après F1, crée les deux tables :
  - `signalement` : `id`, `auteur_etudiant_id`, `titre`, `description`, `statut`, `date_creation` (`DATETIME(6)`) et `date_publication` (`DATETIME(6)`, nullable). La clé étrangère de l'auteur référence `etudiant(id)`.
  - `signalement_confirmation` : `id`, `signalement_id`, `etudiant_id`, `date_confirmation` (`DATETIME(6)`) et `date_retrait` (`DATETIME(6)`, nullable). Ses clés étrangères référencent `signalement(id)` et `etudiant(id)`.
  - La colonne virtuelle générée `active_etudiant_id` (`BIGINT UNSIGNED`) vaut `etudiant_id` lorsque `date_retrait` est nulle et `NULL` après le retrait. La contrainte `uq_signalement_confirmation_active` est unique sur `(signalement_id, active_etudiant_id)`. MySQL autorise plusieurs valeurs `NULL` dans un index unique : les anciennes confirmations retirées sont donc conservées et une nouvelle confirmation peut être créée. Deux confirmations actives du même étudiant pour le même signalement sont refusées. Le script ajoute aussi `idx_signalement_statut`, `idx_signalement_auteur_statut`, `idx_signalement_confirmation_signalement_retrait` et `idx_signalement_confirmation_etudiant_signalement`.
- **Back** : module indépendant `signalement`, avec les règles de publication et de confirmation, le service de comptage et les adaptateurs de persistance.
- **API** :
  - `POST /api/v1/signalements` : le corps contient `etudiantId`, `titre`, `description` et `statut` (`BROUILLON` ou `PUBLIE`). Le DTO exige un identifiant et un statut non nuls, ainsi qu'un titre et une description non vides. La réponse est `201 Created` avec le DTO du signalement créé et un compteur initial à zéro. Les données ou le JSON invalides renvoient `400` ; un identifiant étudiant numérique qui ne correspond à aucun étudiant renvoie `404`.
  - `GET /api/v1/signalements?etudiantId={id}` : `etudiantId` est obligatoire. L'endpoint retourne les signalements publiés et les brouillons de cet étudiant ; chaque élément contient le nombre de confirmations actives. La réponse est `200 OK`. Un paramètre absent ou non convertible en nombre renvoie `400` ; un identifiant numérique négatif ou correspondant à un étudiant inexistant renvoie `404`.
  - `PATCH /api/v1/signalements/{id}/publication?etudiantId={id}` : `id` est dans le chemin et `etudiantId` est obligatoire en paramètre. Seul l'auteur peut publier son brouillon. La réponse est `200 OK` avec le DTO mis à jour et son compteur actif. L'absence de `etudiantId` ou une valeur non convertible renvoie `400` ; un autre étudiant reçoit `403` ; un signalement ou étudiant inexistant, notamment pour un identifiant numérique négatif, renvoie `404` ; un signalement déjà publié renvoie `409`.
  - `POST /api/v1/signalements/{id}/confirmations?etudiantId={id}` : crée une confirmation active et répond `201 Created` sans corps. L'absence de `etudiantId` ou une valeur non convertible renvoie `400`. Un signalement ou étudiant inexistant, y compris pour un identifiant numérique négatif, renvoie `404`. Un signalement non publié, une tentative de l'auteur ou une confirmation déjà active renvoie `409`. Une violation MySQL de `uq_signalement_confirmation_active` est aussi convertie en `409` si la chaîne d'exception contient le code MySQL `1062` et le nom de cette contrainte. Les autres erreurs d'intégrité ne sont pas converties en `409` par le gestionnaire F7.
  - `DELETE /api/v1/signalements/{id}/confirmations?etudiantId={id}` : retire la confirmation active de l'étudiant et répond `204 No Content` sans corps. L'absence de `etudiantId` ou une valeur non convertible renvoie `400`. Un signalement, un étudiant ou une confirmation active introuvable renvoie `404`, notamment lorsque l'identifiant fourni est numérique mais négatif.
  - Pour les routes avec `{id}`, une valeur présente mais non numérique renvoie `400`. Un identifiant numérique négatif est traité comme inexistant et renvoie `404`. Si le segment `{id}` est absent, l'URL ne correspond pas à la route et renvoie `404` ; cette erreur de routage n'est pas produite par le gestionnaire F7 et ne suit pas le format `ApiErrorResponse`.
  - DTO implémentés : `CreerSignalementRequest` contient `etudiantId`, `titre`, `description` et `statut` ; `SignalementResponse` contient `id`, `auteurEtudiantId`, `titre`, `description`, `statut`, `dateCreation`, `datePublication` et `nombreConfirmationsActives` ; `ApiErrorResponse` contient `status`, `message` et `path`. Les erreurs métier et de requête prises en charge par le gestionnaire utilisent `ApiErrorResponse`. Aucun DTO de réponse n'est utilisé pour les confirmations.
  - Le compteur de la liste est calculé avec `compterConfirmationsActives()` pour chaque signalement. Cette solution simple entraîne un comptage par élément. Les confirmations retirées restent dans l'historique et ne sont pas comptabilisées.
  - Pour le prototype, `etudiantId` est transmis par le client et vérifié dans la table `etudiant`. Cette valeur ne prouve pas l'identité de l'appelant et ne constitue pas une authentification.
- **Front** : écran de consultation des signalements publiés, affichant leur compteur et permettant de confirmer ou retirer sa confirmation.

### Critères d'acceptation

- [ ] Un étudiant existant peut créer un signalement en brouillon ou le publier directement.
- [ ] L'auteur peut publier ultérieurement un signalement enregistré en brouillon.
- [ ] Un étudiant ne peut pas publier le brouillon d'un autre étudiant.
- [ ] Un étudiant peut consulter ses propres brouillons, mais pas ceux des autres étudiants.
- [ ] Seuls les signalements publiés sont visibles par les autres étudiants et peuvent recevoir des confirmations.
- [ ] Un étudiant peut confirmer une fois un signalement publié, sauf s'il en est l'auteur.
- [ ] Les étudiants d'autres universités peuvent également confirmer un signalement.
- [ ] Une deuxième confirmation active du même étudiant pour le même signalement est refusée.
- [ ] La vérification métier et la protection en base empêchent deux confirmations actives du même étudiant pour le même signalement.
- [ ] Le retrait désactive la confirmation et diminue le compteur ; l'étudiant peut ensuite confirmer à nouveau.
- [ ] Le compteur ne comprend que les confirmations actives.
- [ ] Un signalement non publié ne peut pas recevoir de confirmation.
- [ ] Un `etudiantId` absent de la table `etudiant` est refusé.

### Limites connues

- `etudiantId` transmis par le client est un mécanisme provisoire et ne prouve pas l'identité de la personne qui fait la requête.
- Aucun processus avancé de modération des signalements n'est défini ici.
- Le regroupement, l'analyse, l'évaluation de gravité et le suivi des signalements ne sont pas inclus dans F7.

## 2. Bilan (à compléter en fin de feature)

### Tests

Les tests unitaires couvrent la création, la publication, la visibilité, la confirmation, le retrait, le comptage et les refus métier. Les tests web vérifient les cinq endpoints et le format des erreurs. Les tests d'intégration couvrent les repositories, la contrainte MySQL d'unicité, la reconfirmation après retrait et le conflit HTTP lorsqu'une deuxième confirmation active est demandée.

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
