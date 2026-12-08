package fr.miageconnect.backend.equivalence.application;

import fr.miageconnect.backend.equivalence.domain.Subject;

import java.util.List;
import java.util.Optional;

public interface SubjectRepository {
    List<Subject> findAll();
    
    Optional<Subject> findById(Long id);

}