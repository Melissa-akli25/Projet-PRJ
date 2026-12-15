package fr.miageconnect.backend.repository;

import fr.miageconnect.backend.entity.RessourceAcces;
import fr.miageconnect.backend.entity.RessourceAccesId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface RessourceAccesRepository extends JpaRepository<RessourceAcces, RessourceAccesId> {

    List<RessourceAcces> findByRessourceId(Long ressourceId);

    @Query("""
            select a.etudiant.id from RessourceAcces a
            where a.ressource.id = :ressourceId and a.approuveParProf = true
            """)
    Set<Long> findEtudiantsApprouves(@Param("ressourceId") Long ressourceId);
}