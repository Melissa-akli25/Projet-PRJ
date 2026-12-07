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

Lors d'un retrait, le système enregistre la date de retrait de la confirmation active. Une nouvelle confirmation crée un nouvel enregistrement actif. Une vérification métier et une protection en base devront empêcher deux confirmations actives du même étudiant pour le même signalement.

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

Ces complexités supposent la présence des index adaptés, qui seront définis lors de la conception SQL. Sans index adapté, le comptage des confirmations actives peut nécessiter un parcours de l'ensemble des confirmations, soit une complexité en \(O(n)\).

### Impact sur les couches

- **BD (MySQL)** : création des deux tables indépendantes dans le script SQL d'initialisation, selon la méthode actuellement utilisée dans le projet :
  - `signalement` : `id`, `auteur_etudiant_id` (clé étrangère vers `etudiant`), `titre`, `description`, `statut` (brouillon ou publié), `created_at`, `published_at`.
  - `signalement_confirmation` : `id`, `signalement_id`, `etudiant_id`, `created_at`, `retired_at` nullable. Les clés étrangères pointent vers `signalement` et `etudiant`. Un index sur le signalement et l'état actif facilitera le comptage ; l'unicité d'une confirmation active sera garantie par la logique métier et, si possible, par une contrainte adaptée à MySQL.
- **Back** : module indépendant `signalement`, avec les règles de publication et de confirmation, le service de comptage et les adaptateurs de persistance.
- **API** :
  - `POST /api/v1/signalements` : créer un signalement en choisissant le statut `brouillon` ou `publié`. Le signalement est enregistré avec le statut choisi. Un signalement publié est visible par les autres étudiants et peut recevoir des confirmations ; un brouillon reste invisible aux autres étudiants et ne peut pas recevoir de confirmations (`201`, `400` si les données sont invalides, `404` si l'étudiant est inconnu).
  - `PATCH /api/v1/signalements/{id}/publication` : permettre uniquement à l'auteur de publier ultérieurement son signalement enregistré en brouillon. Un autre étudiant ne peut pas le publier (`200`, `403` si un étudiant autre que l'auteur tente de le publier, `404` si le signalement n'existe pas, `409` si le signalement est déjà publié).
  - `GET /api/v1/signalements` : consulter les signalements publiés, visibles par tous les étudiants, ainsi que leur nombre de confirmations actives. L'auteur peut également consulter ses propres brouillons pour les retrouver et les publier ultérieurement ; ceux-ci ne sont jamais visibles par les autres étudiants (`200`).
  - `POST /api/v1/signalements/{id}/confirmations` : confirmer avec `etudiantId` dans la requête (`201`, `404` si le signalement ou l'étudiant n'existe pas, `409` si le signalement n'est pas publié, si l'auteur tente de confirmer ou si une confirmation est déjà active).
  - `DELETE /api/v1/signalements/{id}/confirmations?etudiantId={etudiantId}` : retirer la confirmation de l'étudiant identifié par `etudiantId` transmis dans la requête (par exemple `DELETE /api/v1/signalements/12/confirmations?etudiantId=5`; `204`, `404` si aucune confirmation active n'existe).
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

À prévoir : tests des règles de confirmation et de retrait, des signalements non publiés, de l'interdiction pour l'auteur, des étudiants inconnus, du comptage actif et d'une nouvelle confirmation après retrait. Prévoir aussi des tests d'intégration de la persistance et des endpoints REST.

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
