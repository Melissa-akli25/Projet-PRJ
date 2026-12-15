package fr.miageconnect.backend.signalement.suivi.adapters.web;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F7, relu par Hélios LOTT.
 */

import fr.miageconnect.backend.signalement.suivi.application.SignalementStagnant;
import fr.miageconnect.backend.signalement.suivi.domain.Stagnation;
import fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi;

/** Un signalement en stagnation (algorithme C). retardRelatif est arrondi à 2 décimales pour l'affichage. */
public record StagnationResponse(long signalementId, String titre, StatutSuivi statut,
                                 long ancienneteHeures, long seuilJours, double retardRelatif) {

    public static StagnationResponse depuis(SignalementStagnant stagnant) {
        Stagnation s = stagnant.stagnation();
        return new StagnationResponse(s.signalementId(), stagnant.titre(), s.statut(),
                s.anciennete().toHours(), s.seuil().toDays(), Math.round(s.retardRelatif() * 100) / 100.0);
    }
}
