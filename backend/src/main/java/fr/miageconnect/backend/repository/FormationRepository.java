package fr.miageconnect.backend.repository;

import fr.miageconnect.backend.entity.Formation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FormationRepository extends JpaRepository<Formation, Long> {

    List<Formation> findByUniversiteId(Long universiteId);
}