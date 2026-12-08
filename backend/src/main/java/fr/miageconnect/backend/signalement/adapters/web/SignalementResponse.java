package fr.miageconnect.backend.signalement.adapters.web;

import fr.miageconnect.backend.entity.StatutSignalement;

import java.time.LocalDateTime;

public record SignalementResponse(
        Long id,
        Long auteurEtudiantId,
        String titre,
        String description,
        StatutSignalement statut,
        LocalDateTime dateCreation,
        LocalDateTime datePublication,
        long nombreConfirmationsActives,
        boolean confirmationActiveParEtudiant) {
}
