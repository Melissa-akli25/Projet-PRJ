package fr.miageconnect.backend.dto.ressource;

import fr.miageconnect.backend.domain.ressource.StatutRessource;
import fr.miageconnect.backend.domain.ressource.TypeOrigine;
import fr.miageconnect.backend.domain.ressource.Visibilite;
import fr.miageconnect.backend.entity.Professeur;
import fr.miageconnect.backend.entity.Ressource;

import java.time.LocalDateTime;

public record RessourceResponse(
        Long id,
        String titre,
        String description,
        String lien,
        TypeOrigine typeOrigine,
        StatutRessource statut,
        Visibilite visibilite,
        Long auteurId,
        Long professeurValidateurId,
        LocalDateTime dateCreation
) {

    public static RessourceResponse depuis(Ressource ressource) {
        Professeur validateur = ressource.getProfesseurValidateur();
        return new RessourceResponse(
                ressource.getId(),
                ressource.getTitre(),
                ressource.getDescription(),
                ressource.getLien(),
                ressource.getTypeOrigine(),
                ressource.getStatut(),
                ressource.getVisibilite(),
                ressource.getAuteur().getId(),
                validateur == null ? null : validateur.getId(),
                ressource.getDateCreation()
        );
    }
}