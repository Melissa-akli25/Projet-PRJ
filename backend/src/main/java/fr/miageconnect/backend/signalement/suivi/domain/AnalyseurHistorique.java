package fr.miageconnect.backend.signalement.suivi.domain;

/*
 * Usage de l'IA : algorithme écrit par Hélios LOTT ; relecture et corrections signalées par l'IA (Claude).
 */

import java.time.Duration;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Algorithme B : analyse de l'historique d'un signalement.
 * Un seul parcours : vérification de la cohérence, temps par statut et indicateurs.
 * Temps O(h), mémoire supplémentaire O(1) (5 compteurs + quelques variables).
 */
public class AnalyseurHistorique {

    /**
     * @param historique changements triés par (date_changement, id), comme les renvoie l'index
     *                   (signalement_id, date_changement)
     * @param maintenant instant de référence pour le statut en cours (injecté pour les tests)
     * @throws HistoriqueIncoherentException à la première incohérence
     */
    public AnalyseHistorique analyser(List<ChangementStatut> historique, Instant maintenant) {
        if (historique.isEmpty())
            throw new HistoriqueIncoherentException(0, "historique vide (un signalement publié démarre à SIGNALE)");

        // Les 5 compteurs de temps, initialisés à 0
        Map<StatutSuivi, Duration> temps = new EnumMap<>(StatutSuivi.class);
        for (StatutSuivi s : StatutSuivi.values()) temps.put(s, Duration.ZERO);

        Instant debut = null;                 // date de la 1re entrée (passage à SIGNALE)
        Instant premiereSortieSignale = null; // pour le délai de prise en charge
        Instant dernierPassageResolu = null;  // pour le délai de résolution
        int reouvertures = 0;
        ChangementStatut precedent = null;

        for (int i = 0; i < historique.size(); i++) {
            ChangementStatut c = historique.get(i);

            // ---- 1. Cohérence ------------------------------------------------
            if (precedent == null) {
                if (c.ancienStatut() != null || c.nouveauStatut() != StatutSuivi.SIGNALE)
                    throw new HistoriqueIncoherentException(i,
                            "la 1re entrée doit aller de vide à SIGNALE, trouvé "
                            + c.ancienStatut() + " -> " + c.nouveauStatut());
                debut = c.dateChangement();
            } else {
                if (c.ancienStatut() != precedent.nouveauStatut())
                    throw new HistoriqueIncoherentException(i,
                            "part de " + c.ancienStatut() + " alors que l'entrée précédente arrive à "
                            + precedent.nouveauStatut());
                if (!c.ancienStatut().peutPasserA(c.nouveauStatut()))
                    throw new HistoriqueIncoherentException(i,
                            "transition interdite " + c.ancienStatut() + " -> " + c.nouveauStatut());
                if (c.dateChangement().isBefore(precedent.dateChangement()))
                    throw new HistoriqueIncoherentException(i, "la date recule");

                // ---- 2. Temps passé dans le statut d'arrivée de l'entrée précédente
                Duration d = Duration.between(precedent.dateChangement(), c.dateChangement());
                temps.merge(precedent.nouveauStatut(), d, Duration::plus);

                // ---- 3. Indicateurs ------------------------------------------
                if (c.ancienStatut() == StatutSuivi.SIGNALE && premiereSortieSignale == null)
                    premiereSortieSignale = c.dateChangement();
                if (c.ancienStatut() == StatutSuivi.RESOLU && c.nouveauStatut() == StatutSuivi.SIGNALE)
                    reouvertures++;
            }
            if (c.nouveauStatut() == StatutSuivi.RESOLU)
                dernierPassageResolu = c.dateChangement();

            precedent = c;
        }

        // ---- 4. Dernier statut : le temps court jusqu'à maintenant s'il n'est pas terminé
        StatutSuivi courant = precedent.nouveauStatut();
        if (!courant.estTermine() && maintenant.isAfter(precedent.dateChangement()))
            temps.merge(courant, Duration.between(precedent.dateChangement(), maintenant), Duration::plus);

        Optional<Duration> delaiPriseEnCharge = (premiereSortieSignale == null)
                ? Optional.empty()
                : Optional.of(Duration.between(debut, premiereSortieSignale));
        // Délai de résolution : seulement si le signalement est résolu à ce jour
        Optional<Duration> delaiResolution = (courant == StatutSuivi.RESOLU)
                ? Optional.of(Duration.between(debut, dernierPassageResolu))
                : Optional.empty();

        return new AnalyseHistorique(courant, temps, delaiPriseEnCharge, delaiResolution, reouvertures);
    }
}
