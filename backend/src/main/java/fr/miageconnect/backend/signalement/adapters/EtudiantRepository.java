package fr.miageconnect.backend.signalement.adapters;

import fr.miageconnect.backend.entity.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("signalementEtudiantRepository")
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
}
