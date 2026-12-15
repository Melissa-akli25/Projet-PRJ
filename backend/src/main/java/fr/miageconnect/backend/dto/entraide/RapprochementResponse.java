package fr.miageconnect.backend.dto.entraide;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F4, relu et adapté par Hélios LOTT.
 */

import fr.miageconnect.backend.domain.entraide.RapprocheurCompetences.Resultat;
import fr.miageconnect.backend.domain.entraide.RapprocheurCompetences.TypeRapprochement;

import java.util.List;

public record RapprochementResponse(TypeRapprochement type, String competence, List<SuggestionResponse> suggestions) {

    public record SuggestionResponse(String competence, double similarite) {
    }

    public static RapprochementResponse depuis(Resultat resultat) {
        return new RapprochementResponse(
                resultat.type(),
                resultat.competence(),
                resultat.suggestions().stream()
                        .map(s -> new SuggestionResponse(s.competence(), Math.round(s.sim() * 100) / 100.0))
                        .toList());
    }
}
