package fr.miageconnect.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.miageconnect.backend.entity.Equipement;

@Repository
public interface EquipementRepository extends JpaRepository<Equipement, Long> {
}