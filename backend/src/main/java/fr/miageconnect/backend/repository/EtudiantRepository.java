package fr.miageconnect.backend.repository;

import fr.miageconnect.backend.entity.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    List<Etudiant> findByActifTrue();

}