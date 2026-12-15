package fr.miageconnect.backend.repository;

import fr.miageconnect.backend.domain.ressource.StatutRessource;
import fr.miageconnect.backend.entity.Ressource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RessourceRepository extends JpaRepository<Ressource, Long> {

    List<Ressource> findAllByOrderByDateCreationDesc();

    List<Ressource> findByProfesseurValidateurIdAndStatut(Long professeurId, StatutRessource statut);
}