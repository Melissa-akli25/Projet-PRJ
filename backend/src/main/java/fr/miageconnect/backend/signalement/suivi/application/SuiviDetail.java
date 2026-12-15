package fr.miageconnect.backend.signalement.suivi.application;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F7, relu par Hélios LOTT.
 */

import fr.miageconnect.backend.signalement.suivi.domain.AnalyseHistorique;
import fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi;

import java.time.LocalDateTime;
import java.util.List;

/** Ce que renvoie le service pour un signalement : statut courant, indicateurs (algorithme B) et chronologie. */
public record SuiviDetail(Long signalementId, String titre, Long auteurId, StatutSuivi statut,
                          LocalDateTime dateDernierChangement, AnalyseHistorique analyse,
                          List<EntreeHistorique> historique) {
}
