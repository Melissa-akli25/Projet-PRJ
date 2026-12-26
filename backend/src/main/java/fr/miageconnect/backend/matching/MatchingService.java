package fr.miageconnect.backend.matching;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Formation;
import fr.miageconnect.backend.entity.Universite;
import fr.miageconnect.backend.repository.EtudiantRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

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

        Etudiant demandeur = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Étudiant introuvable"));

        String regionRecherchee = normaliser(demandeur.getRegion());
        if (regionRecherchee.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Renseignez votre région dans votre profil pour utiliser le matching régional.");
        }

        List<Etudiant> candidats = etudiantRepository.findByActifTrue();

        return candidats.stream()
                // Ne pas se proposer soi-même.
                .filter(c -> !Objects.equals(c.getId(), demandeur.getId()))

                // Le candidat doit avoir une formation et une université renseignées.
                .filter(c -> c.getFormation() != null
                        && c.getFormation().getUniversite() != null
                        && demandeur.getFormation() != null
                        && demandeur.getFormation().getUniversite() != null)

                // Ne conserver que les étudiants de la même région.
                // Les profils sans région sont ignorés : ils doivent compléter leur profil.
                .filter(c -> regionRecherchee.equals(normaliser(c.getRegion())))

                // Conserver la règle F1 : ne pas proposer les étudiants de la même université.
                .filter(c -> !Objects.equals(
                        c.getFormation().getUniversite().getId(),
                        demandeur.getFormation().getUniversite().getId()))

                // Le score F1 (formation, matières, compétences) reste inchangé.
                .map(c -> new MatchingResult(
                        c,
                        matchingAlgorithm.calculerScore(demandeur, c)))

                .sorted(Comparator.comparingDouble(
                        (MatchingResult result) -> result.getCandidat().getScore())
                        .reversed())
                .toList();
    }

    private String normaliser(String valeur) {
        if (valeur == null) {
            return "";
        }
        String sansAccents = Normalizer.normalize(valeur.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sansAccents.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
