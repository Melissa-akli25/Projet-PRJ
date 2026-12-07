package fr.miageconnect.backend.dto.entraide;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F4, relu et adapté par Hélios LOTT.
 */

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** Brouillon de demande, avant publication, pour lequel on cherche les demandes similaires. */
public record SimilairesRequest(
        @NotNull(message = "La matière est obligatoire.")
        Long matiereId,

        @NotBlank(message = "Le titre est obligatoire.")
        String titre,

        @NotNull(message = "La liste des compétences est obligatoire.")
        List<@NotBlank(message = "Une compétence ne peut pas être vide.") String> competences
) {
}
