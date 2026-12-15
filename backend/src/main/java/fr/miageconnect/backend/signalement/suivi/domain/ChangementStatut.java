package fr.miageconnect.backend.signalement.suivi.domain;

/*
 * Usage de l'IA : algorithme écrit par Hélios LOTT ; relecture et corrections signalées par l'IA (Claude).
 */

import java.time.Instant;
import java.util.Objects;

/** Une ligne de signalement_historique. ancienStatut est null pour la 1re entrée. */
public record ChangementStatut(long id, StatutSuivi ancienStatut, StatutSuivi nouveauStatut, Instant dateChangement) {
    public ChangementStatut {
        Objects.requireNonNull(nouveauStatut, "nouveauStatut");
        Objects.requireNonNull(dateChangement, "dateChangement");
    }
}
