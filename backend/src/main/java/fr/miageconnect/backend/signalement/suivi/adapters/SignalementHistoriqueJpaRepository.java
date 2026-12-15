package fr.miageconnect.backend.signalement.suivi.adapters;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F7, relu par Hélios LOTT.
 */

import fr.miageconnect.backend.entity.SignalementHistorique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SignalementHistoriqueJpaRepository extends JpaRepository<SignalementHistorique, Long> {

    /** Historique d'un signalement dans l'ordre attendu par l'algorithme B (index signalement_id, date_changement, id). */
    @Query("""
            select h from SignalementHistorique h
            where h.signalement.id = :signalementId
            order by h.dateChangement asc, h.id asc
            """)
    List<SignalementHistorique> historiqueDe(@Param("signalementId") Long signalementId);
}
