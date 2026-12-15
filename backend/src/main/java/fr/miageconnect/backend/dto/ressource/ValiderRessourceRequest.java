package fr.miageconnect.backend.dto.ressource;

import jakarta.validation.constraints.NotNull;

public record ValiderRessourceRequest(
        @NotNull(message = "La décision (acceptee) est obligatoire.")
        Boolean acceptee
) {
}