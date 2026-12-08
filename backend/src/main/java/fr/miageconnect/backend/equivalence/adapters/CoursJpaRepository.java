package fr.miageconnect.backend.equivalence.adapters;

import fr.miageconnect.backend.entity.Cours;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CoursJpaRepository extends JpaRepository<Cours, Long> {
}