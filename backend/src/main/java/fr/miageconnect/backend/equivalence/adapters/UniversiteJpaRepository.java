package fr.miageconnect.backend.equivalence.adapters;

import fr.miageconnect.backend.entity.Universite;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UniversiteJpaRepository extends JpaRepository<Universite, Long> {
}