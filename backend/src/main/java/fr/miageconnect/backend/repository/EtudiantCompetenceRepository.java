package fr.miageconnect.backend.repository;

import fr.miageconnect.backend.entity.EtudiantCompetence;
import fr.miageconnect.backend.entity.EtudiantCompetenceId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EtudiantCompetenceRepository
        extends JpaRepository<EtudiantCompetence, EtudiantCompetenceId> {

    List<EtudiantCompetence> findByEtudiantId(Long etudiantId);
}