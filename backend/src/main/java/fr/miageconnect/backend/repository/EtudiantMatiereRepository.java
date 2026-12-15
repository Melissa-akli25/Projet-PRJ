package fr.miageconnect.backend.repository;

import fr.miageconnect.backend.entity.EtudiantMatiere;
import fr.miageconnect.backend.entity.EtudiantMatiereId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EtudiantMatiereRepository
        extends JpaRepository<EtudiantMatiere, EtudiantMatiereId> {

    List<EtudiantMatiere> findByEtudiantId(Long etudiantId);
}