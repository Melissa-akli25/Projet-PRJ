package fr.miageconnect.backend.dto.ressource;

import fr.miageconnect.backend.domain.ressource.TypeOrigine;
import fr.miageconnect.backend.domain.ressource.Visibilite;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CreerRessourceRequest(
        @NotBlank(message = "Le titre est obligatoire.")
        @Size(max = 200, message = "Le titre ne doit pas dépasser 200 caractères.")
        String titre,

        @Size(max = 5000, message = "La description ne doit pas dépasser 5000 caractères.")
        String description,

        @NotBlank(message = "Le lien est obligatoire.")
        @Size(max = 500, message = "Le lien ne doit pas dépasser 500 caractères.")
        String lien,

        @NotNull(message = "Le type d'origine est obligatoire.")
        TypeOrigine typeOrigine,

        @NotNull(message = "La visibilité est obligatoire.")
        Visibilite visibilite,

        Long professeurValidateurId,

        Set<Long> etudiantsAutorises
) {
}