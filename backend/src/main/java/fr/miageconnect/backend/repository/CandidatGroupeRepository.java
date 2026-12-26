package fr.miageconnect.backend.repository;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.EtudiantMatiere;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import fr.miageconnect.backend.entity.EtudiantMatiereId;
import java.util.List;
public interface CandidatGroupeRepository
        extends JpaRepository<EtudiantMatiere, Long> {

    @Query("""
        SELECT em.etudiant
        FROM EtudiantMatiere em
        WHERE em.matiere.id = :matiereId
        AND em.etudiant.actif = true
        """)
    List<Etudiant> trouverEtudiantsParMatiere(
            @Param("matiereId") Long matiereId);
}