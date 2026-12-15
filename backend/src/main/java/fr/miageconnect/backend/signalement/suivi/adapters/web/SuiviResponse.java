package fr.miageconnect.backend.signalement.suivi.adapters.web;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F7, relu par Hélios LOTT.
 */

import fr.miageconnect.backend.signalement.suivi.application.EntreeHistorique;
import fr.miageconnect.backend.signalement.suivi.application.SuiviDetail;
import fr.miageconnect.backend.signalement.suivi.domain.AnalyseHistorique;
import fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Réponse de GET et PATCH /api/v1/signalements/{id}/suivi.
 * Les durées sont en secondes : le front les met en forme (heures, jours).
 */
public record SuiviResponse(
        Long signalementId,
        String titre,
        Long auteurId,
        StatutSuivi statut,
        LocalDateTime dateDernierChangement,
        Indicateurs indicateurs,
        List<EntreeHistorique> historique
) {

    /** Résultat de l'algorithme B ; un délai vaut null quand il n'a pas de sens (jamais pris en charge, non résolu). */
    public record Indicateurs(Map<StatutSuivi, Long> secondesParStatut,
                              Long delaiPriseEnChargeSecondes,
                              Long delaiResolutionSecondes,
                              int nombreReouvertures) {

        static Indicateurs depuis(AnalyseHistorique analyse) {
            Map<StatutSuivi, Long> secondes = new EnumMap<>(StatutSuivi.class);
            analyse.tempsParStatut().forEach((statut, duree) -> secondes.put(statut, duree.toSeconds()));
            return new Indicateurs(secondes,
                    analyse.delaiPriseEnCharge().map(Duration::toSeconds).orElse(null),
                    analyse.delaiResolution().map(Duration::toSeconds).orElse(null),
                    analyse.nombreReouvertures());
        }
    }

    public static SuiviResponse depuis(SuiviDetail detail) {
        return new SuiviResponse(detail.signalementId(), detail.titre(), detail.auteurId(), detail.statut(),
                detail.dateDernierChangement(), Indicateurs.depuis(detail.analyse()), detail.historique());
    }
}
