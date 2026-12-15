package fr.miageconnect.backend.matching;

import fr.miageconnect.backend.dto.MatchingResponse;
import fr.miageconnect.backend.entity.Etudiant;

public class MatchingResult {

    private final MatchingResponse candidat;

    public MatchingResult(Etudiant etudiant, double score) {

        var formation = etudiant.getFormation();
        var universite = formation.getUniversite();

        this.candidat = new MatchingResponse(
                etudiant.getId(),
                etudiant.getNom(),
                etudiant.getPrenom(),
                etudiant.getPresentation(),
                formation.getNom(),
                formation.getNiveau(),
                universite.getNom(),
                universite.getVille(),
                Math.round(score * 10000.0) / 100.0
        );
    }

    public MatchingResponse getCandidat() {
        return candidat;
    }
}