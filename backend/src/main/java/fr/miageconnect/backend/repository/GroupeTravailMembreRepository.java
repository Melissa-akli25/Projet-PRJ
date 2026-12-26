package fr.miageconnect.backend.repository;

import fr.miageconnect.backend.entity.GroupeTravailMembre;
import fr.miageconnect.backend.entity.GroupeTravailMembreId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupeTravailMembreRepository
        extends JpaRepository<GroupeTravailMembre, GroupeTravailMembreId> {

    List<GroupeTravailMembre> findByGroupe_Id(Long groupeId);

    List<GroupeTravailMembre> findByEtudiant_Id(Long etudiantId);
}