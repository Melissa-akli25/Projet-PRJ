package fr.miageconnect.backend.gravite.adapters;

import java.time.LocalDateTime;

public record LigneSignalement(Long auteurId, LocalDateTime datePublication, Long confirmationsActives) {
}