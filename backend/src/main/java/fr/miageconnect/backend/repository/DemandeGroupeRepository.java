package fr.miageconnect.backend.repository;

import fr.miageconnect.backend.entity.DemandeGroupe;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DemandeGroupeRepository
        extends JpaRepository<DemandeGroupe, Long> {

    List<DemandeGroupe> findByDestinataire_Id(Long destinataireId);

    List<DemandeGroupe> findByExpediteur_Id(Long expediteurId);

    List<DemandeGroupe> findByStatut(String statut);
}