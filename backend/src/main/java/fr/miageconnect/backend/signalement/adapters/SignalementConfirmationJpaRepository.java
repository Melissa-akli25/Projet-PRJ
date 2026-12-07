package fr.miageconnect.backend.signalement.adapters;

import fr.miageconnect.backend.entity.SignalementConfirmation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SignalementConfirmationJpaRepository
        extends JpaRepository<SignalementConfirmation, Long> {

    boolean existsBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(Long signalementId, Long etudiantId);

    long countBySignalement_IdAndDateRetraitIsNull(Long signalementId);

    Optional<SignalementConfirmation> findBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(
            Long signalementId,
            Long etudiantId);
}
