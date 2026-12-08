package fr.miageconnect.backend.repository;

import fr.miageconnect.backend.entity.Professeur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfesseurRepository extends JpaRepository<Professeur, Long> {
}