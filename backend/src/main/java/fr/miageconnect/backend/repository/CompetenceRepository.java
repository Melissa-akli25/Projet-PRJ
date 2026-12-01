package fr.miageconnect.backend.repository;

import fr.miageconnect.backend.entity.Competence;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompetenceRepository extends JpaRepository<Competence, Long> {
}