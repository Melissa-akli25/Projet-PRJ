package fr.miageconnect.backend.signalement.suivi.domain;

/*
 * Usage de l'IA : algorithme écrit par Hélios LOTT ; relecture et corrections signalées par l'IA (Claude).
 */

import java.time.Duration;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/** Résultat de l'algorithme B. Les délais sont vides quand ils n'ont pas de sens (jamais pris en charge, non résolu). */
public record AnalyseHistorique(
        StatutSuivi statutCourant,
        Map<StatutSuivi, Duration> tempsParStatut,
        Optional<Duration> delaiPriseEnCharge,
        Optional<Duration> delaiResolution,
        int nombreReouvertures) {

    public AnalyseHistorique {
        tempsParStatut = Collections.unmodifiableMap(tempsParStatut);
    }
}
