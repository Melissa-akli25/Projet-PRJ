package fr.miageconnect.backend.dto.entraide;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F4, relu et adapté par Hélios LOTT.
 */

import fr.miageconnect.backend.domain.entraide.StatutDemande;
import jakarta.validation.constraints.NotNull;

public record ChangerStatutRequest(
        @NotNull(message = "Le statut est obligatoire.")
        StatutDemande statut
) {
}
