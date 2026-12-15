package fr.miageconnect.backend.repository;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F4, relu et adapté par Hélios LOTT.
 */

import fr.miageconnect.backend.domain.entraide.StatutDemande;
import fr.miageconnect.backend.entity.DemandeEntraide;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DemandeEntraideRepository extends JpaRepository<DemandeEntraide, Long> {

    /** Candidates de l'algorithme B : demandes d'une matière dans un statut donné (index matiere_id, statut). */
    List<DemandeEntraide> findByMatiereIdAndStatut(Long matiereId, StatutDemande statut);

    /** Recherche avec filtres facultatifs : un paramètre null n'est pas appliqué. */
    @Query("""
            select distinct d from DemandeEntraide d
            left join d.competences c
            where (:matiereId is null or d.matiere.id = :matiereId)
              and (:statut is null or d.statut = :statut)
              and (:competenceId is null or c.id = :competenceId)
            order by d.dateCreation desc, d.id desc
            """)
    List<DemandeEntraide> rechercher(@Param("matiereId") Long matiereId,
                                     @Param("statut") StatutDemande statut,
                                     @Param("competenceId") Long competenceId,
                                     Pageable pagination);
}
