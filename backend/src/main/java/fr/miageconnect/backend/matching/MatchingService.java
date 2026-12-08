package fr.miageconnect.backend.matching;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.repository.EtudiantRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
public class MatchingService {

    private final EtudiantRepository etudiantRepository;
    private final MatchingAlgorithm matchingAlgorithm;

    public MatchingService(EtudiantRepository etudiantRepository) {
        this.etudiantRepository = etudiantRepository;
        this.matchingAlgorithm = new MatchingAlgorithm();
    }

    @Transactional(readOnly = true)
    public List<MatchingResult> trouverMeilleursMatchs(Long etudiantId) {

        // Vérifier que l'étudiant existe
        Etudiant demandeur = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Étudiant introuvable"
                ));

        // Récupérer les étudiants actifs
        List<Etudiant> candidats = etudiantRepository.findByActifTrue();

        return candidats.stream()

                // Exclure l'étudiant qui effectue la recherche
                .filter(c -> !c.getId().equals(demandeur.getId()))

                // Exclure les étudiants sans formation
                .filter(c -> c.getFormation() != null
                        && demandeur.getFormation() != null)

                // Exclure les étudiants de la même université
                .filter(c -> !c.getFormation().getUniversite().getId()
                        .equals(demandeur.getFormation()
                                .getUniversite().getId()))

                // Calculer le score de similarité
                .map(c -> new MatchingResult(
                        c,
                        matchingAlgorithm.calculerScore(demandeur, c)
                ))

                // Classer les résultats du meilleur au moins bon
                .sorted(Comparator.comparingDouble(
                        (MatchingResult result) ->
                                result.getCandidat().getScore()
                ).reversed())

                .toList();
    }
}