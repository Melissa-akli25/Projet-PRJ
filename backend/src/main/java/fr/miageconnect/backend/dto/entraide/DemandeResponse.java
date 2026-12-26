package fr.miageconnect.backend.dto.entraide;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F4, relu et adapté par Hélios LOTT.
 */

import fr.miageconnect.backend.domain.entraide.StatutDemande;
import fr.miageconnect.backend.entity.Competence;
import fr.miageconnect.backend.entity.DemandeEntraide;

import java.time.LocalDateTime;
import java.util.List;

public record DemandeResponse(
        Long id,
        String titre,
        String description,
        StatutDemande statut,
        Long auteurId,
        Long matiereId,
        String matiereNom,
        List<String> competences,
        LocalDateTime dateCreation,
        LocalDateTime dateMiseAJour
) {

    public static DemandeResponse depuis(DemandeEntraide demande) {
        return new DemandeResponse(
                demande.getId(),
                demande.getTitre(),
                demande.getDescription(),
                demande.getStatut(),
                demande.getAuteur().getId(),
                demande.getMatiere().getId(),
                demande.getMatiere().getNom(),
                demande.getCompetences().stream().map(Competence::getNom).sorted().toList(),
                demande.getDateCreation(),
                demande.getDateMiseAJour()
        );
    }
}
