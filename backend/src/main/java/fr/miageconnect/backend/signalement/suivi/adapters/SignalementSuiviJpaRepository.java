package fr.miageconnect.backend.signalement.suivi.adapters;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F7, relu par Hélios LOTT.
 */

import fr.miageconnect.backend.entity.Signalement;
import fr.miageconnect.backend.entity.SignalementSuivi;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SignalementSuiviJpaRepository extends JpaRepository<SignalementSuivi, Long> {

    /** Verrou en écriture : deux changements de statut simultanés sur le même signalement s'exécutent l'un après l'autre. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SignalementSuivi s where s.signalementId = :signalementId")
    Optional<SignalementSuivi> findByIdForUpdate(@Param("signalementId") Long signalementId);

    /**
     * Candidats de l'algorithme C : pour chaque statut non terminé, les suivis dont le dernier changement
     * est antérieur ou égal à la date limite (maintenant - seuil). S'appuie sur l'index (statut, date_dernier_changement).
     */
    @Query("""
            select s from SignalementSuivi s join fetch s.signalement
            where (s.statut = fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.SIGNALE
                   and s.dateDernierChangement <= :limiteSignale)
               or (s.statut = fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.PRIS_EN_CHARGE
                   and s.dateDernierChangement <= :limitePriseEnCharge)
               or (s.statut = fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.EN_TRAITEMENT
                   and s.dateDernierChangement <= :limiteEnTraitement)
            """)
    List<SignalementSuivi> candidatsStagnation(@Param("limiteSignale") LocalDateTime limiteSignale,
                                               @Param("limitePriseEnCharge") LocalDateTime limitePriseEnCharge,
                                               @Param("limiteEnTraitement") LocalDateTime limiteEnTraitement);

    /**
     * Signalements publiés dont le suivi n'a pas encore démarré (aucune consultation depuis la publication).
     * La détection de stagnation les initialise d'abord, sinon les signalements jamais regardés lui échapperaient.
     */
    @Query("""
            select s from Signalement s
            where s.statut = fr.miageconnect.backend.entity.StatutSignalement.PUBLIE
              and not exists (select su from SignalementSuivi su where su.signalementId = s.id)
            """)
    List<Signalement> signalementsPubliesSansSuivi();
}
