package fr.miageconnect.backend.signalement.adapters;

import fr.miageconnect.backend.entity.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
}
