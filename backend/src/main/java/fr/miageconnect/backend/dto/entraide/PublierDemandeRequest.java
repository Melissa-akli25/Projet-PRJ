package fr.miageconnect.backend.dto.entraide;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F4, relu et adapté par Hélios LOTT.
 */

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PublierDemandeRequest(
        @NotNull(message = "La matière est obligatoire.")
        Long matiereId,

        @NotBlank(message = "Le titre est obligatoire.")
        @Size(min = 5, max = 120, message = "Le titre doit contenir entre 5 et 120 caractères.")
        String titre,

        @NotBlank(message = "La description est obligatoire.")
        @Size(min = 20, max = 2000, message = "La description doit contenir entre 20 et 2000 caractères.")
        String description,

        @NotEmpty(message = "Au moins une compétence est obligatoire.")
        @Size(max = 5, message = "Une demande ne peut pas avoir plus de 5 compétences.")
        List<@NotBlank(message = "Une compétence ne peut pas être vide.")
             @Size(max = 150, message = "Une compétence ne doit pas dépasser 150 caractères.") String> competences
) {
}
