package fr.miageconnect.backend.repository;

import fr.miageconnect.backend.entity.GroupeTravail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupeTravailRepository
        extends JpaRepository<GroupeTravail, Long> {
}