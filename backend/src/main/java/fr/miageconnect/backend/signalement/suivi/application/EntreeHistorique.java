package fr.miageconnect.backend.signalement.suivi.application;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F7, relu par Hélios LOTT.
 */

import fr.miageconnect.backend.entity.SignalementHistorique;
import fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi;

import java.time.LocalDateTime;

/** Une ligne de la chronologie, telle qu'affichée (ancienStatut est null pour la 1re entrée). */
public record EntreeHistorique(Long id, StatutSuivi ancienStatut, StatutSuivi nouveauStatut, Long acteurId,
                               String motif, LocalDateTime date) {

    static EntreeHistorique depuis(SignalementHistorique entree) {
        return new EntreeHistorique(entree.getId(), entree.getAncienStatut(), entree.getNouveauStatut(),
                entree.getActeur().getId(), entree.getMotif(), entree.getDateChangement());
    }
}
