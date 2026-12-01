package fr.miageconnect.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.miageconnect.backend.entity.EspaceEquipement;
import fr.miageconnect.backend.entity.EspaceEquipementId;

@Repository
public interface EspaceEquipementRepository extends JpaRepository<EspaceEquipement, EspaceEquipementId> {
}