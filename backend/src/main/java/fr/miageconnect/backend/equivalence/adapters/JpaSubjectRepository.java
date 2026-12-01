package fr.miageconnect.backend.equivalence.adapters;

import fr.miageconnect.backend.entity.Cours;
import fr.miageconnect.backend.equivalence.application.SubjectRepository;
import fr.miageconnect.backend.equivalence.domain.Subject;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
public class JpaSubjectRepository implements SubjectRepository {

    private final CoursJpaRepository coursRepository;

    public JpaSubjectRepository(CoursJpaRepository coursRepository) {
        this.coursRepository = coursRepository;
    }

    @Override
    public Optional<Subject> findById(Long id) {
        return coursRepository.findById(id).map(this::toSubject);
    }

    @Override
    public List<Subject> findAll() {
        return coursRepository.findAll().stream().map(this::toSubject).toList();
    }

    private Subject toSubject(Cours cours) {
        return new Subject(cours.getId(), cours.getTitre(), cours.getContenu(), cours.getEcts(), cours.getUniversite().getId());
    }
}