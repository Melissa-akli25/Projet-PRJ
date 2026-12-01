package fr.miageconnect.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.miageconnect.backend.entity.HoraireOuverture;

@Repository
public interface HoraireOuvertureRepository extends JpaRepository<HoraireOuverture, Long> {
}