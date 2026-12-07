package fr.miageconnect.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr.miageconnect.backend.entity.EspaceTravail;

@Repository
public interface EspaceTravailRepository extends JpaRepository<EspaceTravail, Long> {
}