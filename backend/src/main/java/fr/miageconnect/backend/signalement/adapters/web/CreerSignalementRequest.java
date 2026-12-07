package fr.miageconnect.backend.signalement.adapters.web;

import fr.miageconnect.backend.entity.StatutSignalement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreerSignalementRequest(
        @NotNull Long etudiantId,
        @NotBlank String titre,
        @NotBlank String description,
        @NotNull StatutSignalement statut) {
}
