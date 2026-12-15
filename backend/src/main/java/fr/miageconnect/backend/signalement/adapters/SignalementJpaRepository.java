package fr.miageconnect.backend.signalement.adapters;

import fr.miageconnect.backend.entity.Signalement;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SignalementJpaRepository extends JpaRepository<Signalement, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Signalement s where s.id = :signalementId")
    Optional<Signalement> findByIdForUpdate(@Param("signalementId") Long signalementId);

    @Query("select s from Signalement s "
            + "where s.statut = fr.miageconnect.backend.entity.StatutSignalement.PUBLIE "
            + "or (s.auteur.id = :etudiantId "
            + "and s.statut = fr.miageconnect.backend.entity.StatutSignalement.BROUILLON)")
    List<Signalement> findVisiblesParEtudiant(@Param("etudiantId") Long etudiantId);
}
