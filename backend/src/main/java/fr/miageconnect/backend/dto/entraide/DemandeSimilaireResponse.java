package fr.miageconnect.backend.dto.entraide;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F4, relu et adapté par Hélios LOTT.
 */

import fr.miageconnect.backend.domain.entraide.DetecteurDemandesSimilaires.Similaire;

public record DemandeSimilaireResponse(Long id, String titre, double score) {

    public static DemandeSimilaireResponse depuis(Similaire similaire) {
        return new DemandeSimilaireResponse(
                similaire.demande().id(),
                similaire.demande().titre(),
                Math.round(similaire.score() * 100) / 100.0);
    }
}
