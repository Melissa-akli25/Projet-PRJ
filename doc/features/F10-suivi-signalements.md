# F10 : Suivi des signalements

| | |
|---|---|
| Version | v0.2.0 |
| Responsable | Hélios LOTT (`@helioslt`) |
| Algorithme(s) | Machine à états avec gardes ; analyse de l'historique (durées et délais) ; détection des signalements en stagnation |

## 1. Idéation

### Besoin

Une fois publié (F7), un signalement reste figé : rien n'indique s'il a été pris en compte, s'il est en cours de traitement ou s'il est réglé. Les étudiants qui l'ont confirmé ne savent pas si la situation avance, et rien ne permet de repérer les blocages oubliés.

F10 ajoute aux signalements publiés un **cycle de vie de traitement**, distinct de la publication de F7, ainsi qu'un **historique non modifiable** de chaque changement (qui, quand, de quel statut vers quel statut, pourquoi). À partir de cet historique, F10 calcule le temps passé dans chaque statut et les délais de prise en charge et de résolution, et repère les signalements qui n'avancent plus.

Hors périmètre : le regroupement (F8), la gravité (F9), les alertes e-mail (F13) et le tableau de bord (F15), qui pourra réutiliser l'historique et les indicateurs de F10.

### Scénarios d'usage

- *En tant qu'auteur d'un signalement publié*, je mets à jour son statut (pris en charge, en traitement, résolu) **afin d'informer les étudiants qui rencontrent le même blocage**.
- *En tant qu'auteur*, je rejette mon signalement en indiquant un motif (doublon, erreur) **afin qu'il ne soit plus considéré comme ouvert**.
- *En tant qu'auteur*, je rouvre un signalement résolu en expliquant pourquoi **afin de signaler que le problème est revenu**.
- *En tant qu'étudiant*, je consulte le statut, la chronologie et les délais d'un signalement **afin de savoir où en est son traitement**.
- *En tant qu'étudiant*, je consulte la liste des signalements en stagnation **afin de repérer les blocages oubliés**.

### Modèle

F10 ne modifie pas les tables de F7 : elle ajoute ses propres tables, rattachées au **signalement** de F7.

| Élément | Nature | Invariants |
|---|---|---|
| `SuiviSignalement` | Entité (1 par signalement publié) | statut courant et date du dernier changement ; existe seulement si le signalement est `PUBLIE` |
| `ChangementStatut` | Entité de l'historique, **jamais modifiée ni supprimée** | ancien statut (vide pour la 1ʳᵉ entrée), nouveau statut, acteur, motif, date |
| `StatutSuivi` | Énumération à transitions (pattern State) | voir le tableau ci-dessous |
| `Motif` | Objet valeur | de 10 à 500 caractères ; obligatoire pour un rejet ou une réouverture |

Dans le domaine (Java pur), l'historique est représenté par le record `ChangementStatut(id, ancienStatut, nouveauStatut, dateChangement)` et l'état courant par `SuiviCourant(signalementId, statut, dateDernierChangement)`. Les dates sont des `Instant` : les durées restent justes lors des changements d'heure.

**Cycle de vie :**

| Depuis \ Vers | SIGNALE | PRIS_EN_CHARGE | EN_TRAITEMENT | RESOLU | REJETE |
|---|---|---|---|---|---|
| **SIGNALE** | – | ✅ | – | – | ✅ motif |
| **PRIS_EN_CHARGE** | – | – | ✅ | ✅ | ✅ motif |
| **EN_TRAITEMENT** | – | – | – | ✅ | ✅ motif |
| **RESOLU** | ✅ réouverture, motif | – | – | – | – |
| **REJETE** | – | – | – | – | – |

**Règles :**
- Seul **l'auteur** du signalement peut changer son statut.
- Un brouillon n'a pas de suivi. Le suivi démarre au statut `SIGNALE`, daté de la publication et attribué à l'auteur. Il est créé à la première consultation ou au premier changement, pour ne pas modifier le code de F7.
- `REJETE` est un état final. `RESOLU` est un état terminé, mais il peut être rouvert.

### Algorithme

**A. Machine à états avec gardes.** Avant d'enregistrer un changement, on vérifie dans l'ordre que :
1. le signalement est publié ;
2. l'acteur en est l'auteur ;
3. la transition figure dans le tableau ;
4. un motif valide est fourni pour un rejet ou une réouverture.

Si tout est valide, on met à jour le statut courant et on **ajoute** une ligne à l'historique. Complexité : O(1).

**B. Analyse de l'historique** (`AnalyseurHistorique`). On parcourt **une seule fois** les changements d'un signalement, triés par date puis par identifiant (ordre fourni par l'index de la base) : la cohérence, les temps et les indicateurs sont calculés dans la même boucle.

1. **Vérification de la cohérence** : la 1ʳᵉ entrée va de *vide* à `SIGNALE` ; chaque entrée part du statut d'arrivée de la précédente ; chaque transition est autorisée par A ; les dates ne reculent jamais. En cas d'incohérence, l'analyse s'arrête : `HistoriqueIncoherentException` indique la position de l'entrée fautive.
2. **Temps passé dans chaque statut** : pour deux changements consécutifs i et i+1, on ajoute `date(i+1) − date(i)` au statut d'arrivée de l'entrée i. Pour le dernier statut, on compte jusqu'à *maintenant* s'il n'est pas terminé (le temps reste à 0 pour RESOLU ou REJETE). Si *maintenant* est antérieur au dernier changement (horloges décalées), on n'ajoute rien.
3. **Indicateurs** :
   - **délai de prise en charge** : temps entre `SIGNALE` et la première sortie de `SIGNALE` ;
   - **délai de résolution** : temps entre la 1ʳᵉ entrée et le dernier passage à `RESOLU` (vide si le signalement n'est pas résolu) ;
   - **nombre de réouvertures** : nombre de passages de `RESOLU` à `SIGNALE`.

   Le résultat est le record `AnalyseHistorique` ; les délais sont des `Optional`, vides quand ils n'ont pas de sens.

*Exemple :* `SIGNALE` le 01/12 à 9h, `PRIS_EN_CHARGE` le 02/12 à 9h, `EN_TRAITEMENT` le 03/12 à 15h, `RESOLU` le 05/12 à 15h. On obtient : SIGNALE 24 h, PRIS_EN_CHARGE 30 h, EN_TRAITEMENT 48 h ; délai de prise en charge 24 h ; délai de résolution 102 h ; 0 réouverture.

*Complexité :* O(h) en temps et O(1) en mémoire supplémentaire (5 compteurs), avec h le nombre de changements du signalement. Un index sur (`signalement_id`, `date_changement`) fournit l'historique déjà trié.

**C. Détection des signalements en stagnation** (`DetecteurStagnation`). Un signalement **non terminé** (SIGNALE, PRIS_EN_CHARGE ou EN_TRAITEMENT) stagne si son dernier changement est plus ancien qu'un seuil propre à son statut : **3 jours** pour SIGNALE, **5 jours** pour PRIS_EN_CHARGE, **10 jours** pour EN_TRAITEMENT.

- On calcule le **retard relatif** `r = ancienneté / seuil`. Un signalement stagne si `r ≥ 1`.
- Les résultats sont triés par `r` décroissant, puis par ancienneté décroissante, puis par identifiant croissant.

*Exemple :* le signalement S1 est SIGNALE depuis 6 jours, donc r = 2,0 ; S2 est EN_TRAITEMENT depuis 12 jours, donc r = 1,2 ; S3 est PRIS_EN_CHARGE depuis 4 jours, donc r = 0,8 et il ne stagne pas. L'ordre est S1, puis S2.

*Complexité :* O(log n + s) pour obtenir les s candidats grâce à l'index (`statut`, `date_dernier_changement`), puis O(s log s) pour le tri. La méthode `datesLimites(maintenant)` calcule, pour chaque statut, la date `maintenant − seuil` à passer à cette requête ; le filtre est refait dans le domaine pour qu'il reste juste quelle que soit la source des données.

Les seuils sont vérifiés à la construction : un seuil manquant ou nul pour un statut non terminé est refusé.

**Alternatives écartées :**
- se contenter de mettre à jour le statut, sans historique, ne permet ni chronologie ni indicateurs ;
- recalculer le statut courant à partir de l'historique à chaque lecture oblige à rejouer tout l'historique pour filtrer ou détecter la stagnation : on garde donc un statut courant dans une table, et l'historique sert de journal et de source des indicateurs ;
- un seuil de stagnation unique traiterait de la même façon un signalement jamais regardé et un signalement en cours de traitement ;
- classer par gravité relève de F9.

**Design patterns :** State (`StatutSuivi`), Value Object (`Motif`), journal en ajout seul pour l'historique.

### Impact sur les couches

- **BD** : script `database/migrations/miage_connect_f10.sql`, à exécuter après F7 (la CI l'exécute aussi sur la base de test) :
  - `signalement_suivi` : `signalement_id` (clé primaire et clé étrangère vers `signalement`), `statut` (CHECK sur les 5 valeurs), `date_dernier_changement`, et un index (`statut`, `date_dernier_changement`) pour l'algorithme C ;
  - `signalement_historique` : `id`, `signalement_id`, `ancien_statut` (nullable), `nouveau_statut`, `acteur_etudiant_id` (clé étrangère vers `etudiant`), `motif` (nullable), `date_changement`, et un index (`signalement_id`, `date_changement`, `id`) pour l'algorithme B. Des contraintes CHECK garantissent que la 1ʳᵉ entrée démarre à SIGNALE, qu'un changement change réellement de statut et qu'un motif fait au moins 10 caractères.
- **Back** : module `signalement/suivi`, organisé comme F7 :
  - `domain` en Java pur : `StatutSuivi`, `Motif`, `ChangementStatut`, `SuiviCourant`, `AnalyseurHistorique` et `AnalyseHistorique` (B), `DetecteurStagnation` et `Stagnation` (C), exceptions ;
  - `entity` : `SignalementSuivi` (identifiant partagé avec le signalement, `changerStatut` applique A et renvoie la ligne d'historique) et `SignalementHistorique` (`@Immutable`, sans setter) ;
  - `adapters` : repositories JPA (lecture avec verrou, historique trié, candidats de stagnation, signalements publiés sans suivi) et `SuiviMapper` (dates `LocalDateTime` en base, `Instant` dans le domaine) ;
  - `application` : `SuiviSignalementService`, qui réutilise les exceptions de F7 (signalement introuvable, non publié, étudiant introuvable) ;
  - `adapters/web` : `SuiviSignalementController`, `SuiviExceptionHandler` (limité au contrôleur de F10), DTO.
- **API** (`etudiantId` passé en paramètre, comme dans F7 ; erreurs au format `problem+json` ; visible dans Swagger UI) :
  - `GET /api/v1/signalements/{id}/suivi` : statut, indicateurs (B, durées en secondes) et chronologie. Codes : 200, 404, 409 si le signalement n'est pas publié ;
  - `PATCH /api/v1/signalements/{id}/suivi?etudiantId=` avec le corps `{statut, motif}`. Codes : 200, 400 (statut absent ou inconnu, motif manquant ou invalide), 403 (pas l'auteur), 404, 409 (transition interdite, signalement non publié) ;
  - `GET /api/v1/signalements/stagnants` : liste triée (C) avec titre, statut, ancienneté en heures, seuil en jours et retard relatif. Code : 200.
- **Front** : dans `frontend/src/signalements/suivi/`, intégré à la page Signalements de F7 (14 lignes ajoutées) :
  - sur chaque signalement publié, un panneau « Voir le suivi » avec le badge de statut, les indicateurs, la chronologie et, pour l'auteur seulement, les actions possibles (motif obligatoire pour un rejet ou une réouverture) ;
  - en haut de la page, un encadré « Signalements en stagnation ».

### Critères d'acceptation

*Tous les critères sont vérifiés par des tests automatisés (D = domaine, I = intégration, S = service, A = API).*

- [x] Un signalement publié a un suivi qui démarre à `SIGNALE`, à la date de publication ; un brouillon n'en a pas (409). *(S, A)*
- [x] Seul l'auteur peut changer le statut (403 sinon) ; une transition absente du tableau est refusée (409). *(D, S, A)*
- [x] Un rejet ou une réouverture sans motif de 10 à 500 caractères est refusé (400). *(D, I, S, A)*
- [x] Chaque changement ajoute exactement une ligne à l'historique ; aucune ligne n'est modifiée ni supprimée. *(I, S ; entité `@Immutable`)*
- [x] L'exemple de la fiche donne 24 h / 30 h / 48 h, un délai de prise en charge de 24 h, un délai de résolution de 102 h et 0 réouverture. *(D, et I sur un historique relu depuis la base)*
- [x] Un historique incohérent (statut de départ différent du statut d'arrivée précédent, transition interdite, date qui recule) est détecté. *(D)*
- [x] Seuls les signalements non terminés dont le retard relatif atteint 1 sont listés en stagnation, triés comme indiqué ; RESOLU et REJETE n'y apparaissent jamais. *(D, I, S, A)*

### Limites connues

- **L'auteur seul** change le statut : il relaie ce que l'administration lui indique. Aucun rôle de gestionnaire n'existe dans le projet pour l'instant.
- `etudiantId` est transmis par le client, comme dans F7 : ce n'est pas une authentification.
- Les **seuils de stagnation** (3, 5 et 10 jours) sont empiriques.
- Le suivi démarre à la première consultation, pour ne pas modifier le code de F7 ; la détection de stagnation démarre d'abord les suivis manquants, pour ne pas oublier les signalements jamais consultés.
- Le badge de statut s'affiche à l'ouverture du panneau : l'afficher sur toutes les cartes demanderait d'interroger l'API pour chaque signalement au chargement.
- Le caractère non modifiable de l'historique est garanti par l'application (`@Immutable`), pas par la base (aucun trigger).
- Le nombre de réouvertures n'est pas limité.
- **Prérequis** : F7 doit être fusionnée dans `main` avant F10.

## 2. Bilan

### Tests

<!-- Nombre de tests par type, propriétés vérifiées, couverture du module. -->

| Type | Nombre | Ce qui est vérifié |
|---|---|---|
| Domaine (JUnit) | 25 | Les 25 transitions et les motifs (A) ; l'exemple chiffré, les réouvertures, la 1ʳᵉ sortie de SIGNALE, la propriété « somme des temps = durée totale », 5 types d'incohérence avec leur position (B) ; l'exemple de la fiche, le seuil inclusif, les statuts terminés ignorés, le tri sur trois niveaux, les seuils invalides, les dates limites (C) |
| Intégration (JPA, MySQL, exécutés par la CI) | 6 | Enregistrement du suivi et de l'historique, historique relu depuis la base et analysé par B, ordre (date, id), date qui ne recule pas, motif obligatoire, requête des candidats de stagnation, lecture avec verrou |
| Service (Mockito) | 9 | Démarrage automatique du suivi, ligne d'historique enregistrée, refus (pas l'auteur, étudiant inconnu, rejet sans motif, transition interdite) sans rien enregistrer, stagnation avec démarrage des suivis manquants |
| API (MockMvc) | 12 | Codes 200 / 400 / 403 / 404 / 409 / 500, validation du corps, transmission du motif, valeurs arrondies de la stagnation |
| **Total** | **52** | |

Le front a été vérifié par un build Vite, oxlint, et des scénarios d'utilisation joués sur une API simulée (le projet n'a pas d'outil de test côté front).

La revue du code a détecté un bug : la première version de `StatutSuivi` oubliait la transition PRIS_EN_CHARGE → RESOLU, ce qui faisait déclarer incohérent un historique valide. Un test le vérifie désormais. Elle a aussi ajouté la vérification des seuils de stagnation à la construction.

### Part IA / part humaine

<!-- Valeurs déclarées pour cette feature (mêmes axes que doc/part-ia.json) et explication des dépassements de plafond. -->

*Valeurs finales de la feature.*

| Compétence | Part IA | Plafond |
|---|---|---|
| Idéation | 40 % | 30 % |
| Conception | 45 % | 30 % |
| Spécification | 50 % | 40 % |
| Algorithmique | 30 % | 30 % |
| Validation | 0 % | 20 % |
| Code | 65 % | 70 % |
| Tests | 60 % | 60 % |
| CI/CD | 60 % | 80 % |
| Rédaction | 70 % | 70 % |
| Débogage | 40 % | 70 % |

**Explication des dépassements.**
- *Idéation, conception, spécification.* L'IA a analysé le besoin à partir de F7 et proposé le cycle de vie, les tables et trois pistes d'algorithme. Le responsable a pris les quatre décisions de conception : l'auteur seul change le statut, les statuts proposés, une table dédiée à F10 et la combinaison A + B + C.
- *Algorithmique.* Les algorithmes B et C ont été écrits par le responsable (un seul parcours pour B, `Instant`, position de l'erreur, dates limites pour la requête SQL) ; l'IA les a relus.
- *Code.* L'algorithme A, les types du domaine, la persistance, le service, l'API et le front ont été générés par l'IA, puis relus, installés et testés par le responsable ; B et C sont du responsable. Chaque fichier porte une annotation qui précise le niveau d'aide.
- *Tests et débogage.* L'IA a écrit les 52 tests à partir des exemples et des critères de la fiche ; le responsable les a exécutés. La revue de l'IA a détecté le bug de transition et l'absence de contrôle des seuils.
- *CI/CD.* Une ligne ajoutée par l'IA au workflow commun pour créer les tables F10 dans la base de test.
- *Rédaction.* La fiche a été rédigée par l'IA à partir des décisions du responsable.
