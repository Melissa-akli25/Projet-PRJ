package fr.miageconnect.backend.service;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.matching.MatchingAlgorithm;
import fr.miageconnect.backend.matching.MatchingResult;
import fr.miageconnect.backend.repository.EtudiantRepository;
import fr.miageconnect.backend.repository.CandidatGroupeRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
public class ConstitutionGroupeService {

    private final EtudiantRepository etudiantRepository;
    private final CandidatGroupeRepository candidatGroupeRepository;
    private final MatchingAlgorithm matchingAlgorithm;

    public ConstitutionGroupeService(
            EtudiantRepository etudiantRepository,
            CandidatGroupeRepository candidatGroupeRepository) {

        this.etudiantRepository = etudiantRepository;
        this.candidatGroupeRepository = candidatGroupeRepository;
        this.matchingAlgorithm = new MatchingAlgorithm();
    }

    @Transactional(readOnly = true)
    public List<MatchingResult> trouverPartenaires(
            Long etudiantId, Long matiereId) {

        Etudiant demandeur = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Étudiant introuvable"));

        List<Etudiant> candidats =
                candidatGroupeRepository
                        .trouverEtudiantsParMatiere(matiereId);

        return candidats.stream()

                // Exclure le demandeur
                .filter(c -> !c.getId().equals(etudiantId))

                // Exclure les étudiants sans formation
                .filter(c -> c.getFormation() != null
                        && demandeur.getFormation() != null)

                // Conserver le matching interuniversitaire
                .filter(c -> !c.getFormation().getUniversite().getId()
                        .equals(demandeur.getFormation()
                                .getUniversite().getId()))

                // Calculer la compatibilité avec F1
                .map(c -> new MatchingResult(
                        c,
                        matchingAlgorithm.calculerScore(demandeur, c)))

                // Classer par score décroissant
                .sorted(Comparator.comparingDouble(
                        (MatchingResult r) ->
                                r.getCandidat().getScore()
                ).reversed())

                .toList();
    }
}