package fr.miageconnect.backend.signalement.suivi.adapters.web;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F7, relu par Hélios LOTT.
 */

import fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Corps du PATCH : le statut visé et, pour un rejet ou une réouverture, le motif (10 à 500 caractères). */
public record ChangerStatutSuiviRequest(
        @NotNull(message = "Le statut est obligatoire.")
        StatutSuivi statut,

        @Size(max = 500, message = "Le motif ne doit pas dépasser 500 caractères.")
        String motif
) {
}
