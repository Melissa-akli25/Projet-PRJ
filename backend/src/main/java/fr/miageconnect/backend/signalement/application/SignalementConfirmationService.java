package fr.miageconnect.backend.signalement.application;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Signalement;
import fr.miageconnect.backend.entity.SignalementConfirmation;
import fr.miageconnect.backend.entity.StatutSignalement;
import fr.miageconnect.backend.signalement.adapters.EtudiantRepository;
import fr.miageconnect.backend.signalement.adapters.SignalementConfirmationJpaRepository;
import fr.miageconnect.backend.signalement.adapters.SignalementJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class SignalementConfirmationService {

    private final SignalementJpaRepository signalementRepository;
    private final SignalementConfirmationJpaRepository confirmationRepository;
    private final EtudiantRepository etudiantRepository;

    public SignalementConfirmationService(
            SignalementJpaRepository signalementRepository,
            SignalementConfirmationJpaRepository confirmationRepository,
            EtudiantRepository etudiantRepository) {
        this.signalementRepository = signalementRepository;
        this.confirmationRepository = confirmationRepository;
        this.etudiantRepository = etudiantRepository;
    }

    @Transactional
    public SignalementConfirmation confirmer(Long signalementId, Long etudiantId) {
        if (signalementId == null || etudiantId == null) {
            throw new DonneesSignalementInvalidesException(
                    "Les identifiants du signalement et de l'étudiant sont obligatoires");
        }
        Signalement signalement = signalementRepository.findByIdForUpdate(signalementId)
                .orElseThrow(() -> new SignalementIntrouvableException(signalementId));

        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new EtudiantIntrouvableException(etudiantId));

        if (signalement.getStatut() != StatutSignalement.PUBLIE) {
            throw new SignalementNonPublieException(signalementId);
        }
        if (signalement.getAuteur().getId().equals(etudiantId)) {
            throw new AuteurNePeutConfirmerException(signalementId);
        }

        if (confirmationRepository.existsBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(
                signalementId, etudiantId)) {
            throw new ConfirmationDejaActiveException(signalementId, etudiantId);
        }

        SignalementConfirmation confirmation = new SignalementConfirmation();
        confirmation.setSignalement(signalement);
        confirmation.setEtudiant(etudiant);
        confirmation.setDateConfirmation(LocalDateTime.now());
        confirmation.setDateRetrait(null);
        return confirmationRepository.save(confirmation);
    }

    @Transactional
    public void retirerConfirmation(Long signalementId, Long etudiantId) {
        if (signalementId == null || etudiantId == null) {
            throw new DonneesSignalementInvalidesException(
                    "Les identifiants du signalement et de l'étudiant sont obligatoires");
        }
        signalementRepository.findByIdForUpdate(signalementId)
                .orElseThrow(() -> new SignalementIntrouvableException(signalementId));
        if (!etudiantRepository.existsById(etudiantId)) {
            throw new EtudiantIntrouvableException(etudiantId);
        }

        SignalementConfirmation confirmation = confirmationRepository
                .findBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(signalementId, etudiantId)
                .orElseThrow(() -> new ConfirmationActiveIntrouvableException(signalementId, etudiantId));

        confirmation.setDateRetrait(LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public long compterConfirmationsActives(Long signalementId) {
        if (signalementId == null) {
            throw new DonneesSignalementInvalidesException("L'identifiant du signalement est obligatoire");
        }
        if (!signalementRepository.existsById(signalementId)) {
            throw new SignalementIntrouvableException(signalementId);
        }
        return confirmationRepository.countBySignalement_IdAndDateRetraitIsNull(signalementId);
    }

    @Transactional(readOnly = true)
    public boolean aConfirmationActive(Long signalementId, Long etudiantId) {
        if (signalementId == null || etudiantId == null) {
            throw new DonneesSignalementInvalidesException(
                    "Les identifiants du signalement et de l'étudiant sont obligatoires");
        }
        return confirmationRepository.existsBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(
                signalementId, etudiantId);
    }
}
