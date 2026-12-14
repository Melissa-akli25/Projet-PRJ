package fr.miageconnect.backend.signalement.application;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Signalement;
import fr.miageconnect.backend.entity.StatutSignalement;
import fr.miageconnect.backend.signalement.adapters.EtudiantRepository;
import fr.miageconnect.backend.signalement.adapters.SignalementJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SignalementService {

    private final SignalementJpaRepository signalementRepository;
    private final EtudiantRepository etudiantRepository;

    public SignalementService(
            SignalementJpaRepository signalementRepository,
            EtudiantRepository etudiantRepository) {
        this.signalementRepository = signalementRepository;
        this.etudiantRepository = etudiantRepository;
    }

    @Transactional
    public Signalement creerSignalement(
            Long etudiantId,
            String titre,
            String description,
            StatutSignalement statut) {
        if (etudiantId == null || titre == null || titre.isBlank()
                || description == null || description.isBlank() || statut == null) {
            throw new DonneesSignalementInvalidesException(
                    "L'étudiant, le titre, la description et le statut sont obligatoires");
        }

        Etudiant auteur = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new EtudiantIntrouvableException(etudiantId));

        LocalDateTime maintenant = LocalDateTime.now();
        Signalement signalement = new Signalement();
        signalement.setAuteur(auteur);
        signalement.setTitre(titre);
        signalement.setDescription(description);
        signalement.setStatut(statut);
        signalement.setDateCreation(maintenant);
        signalement.setDatePublication(statut == StatutSignalement.PUBLIE ? maintenant : null);

        return signalementRepository.save(signalement);
    }

    @Transactional
    public Signalement publierBrouillon(Long signalementId, Long etudiantId) {
        if (signalementId == null || etudiantId == null) {
            throw new DonneesSignalementInvalidesException(
                    "Les identifiants du signalement et de l'étudiant sont obligatoires");
        }
        Signalement signalement = signalementRepository.findByIdForUpdate(signalementId)
                .orElseThrow(() -> new SignalementIntrouvableException(signalementId));

        if (!etudiantRepository.existsById(etudiantId)) {
            throw new EtudiantIntrouvableException(etudiantId);
        }

        if (!signalement.getAuteur().getId().equals(etudiantId)) {
            throw new PublicationSignalementInterditeException(signalementId);
        }
        if (signalement.getStatut() == StatutSignalement.PUBLIE) {
            throw new SignalementDejaPublieException(signalementId);
        }

        signalement.setStatut(StatutSignalement.PUBLIE);
        signalement.setDatePublication(LocalDateTime.now());
        return signalement;
    }

    @Transactional(readOnly = true)
    public List<Signalement> listerSignalementsVisibles(Long etudiantId) {
        if (etudiantId == null) {
            throw new DonneesSignalementInvalidesException("L'identifiant de l'étudiant est obligatoire");
        }
        if (!etudiantRepository.existsById(etudiantId)) {
            throw new EtudiantIntrouvableException(etudiantId);
        }
        return signalementRepository.findVisiblesParEtudiant(etudiantId);
    }
}
