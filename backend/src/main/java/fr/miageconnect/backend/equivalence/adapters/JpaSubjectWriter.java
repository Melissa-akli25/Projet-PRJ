package fr.miageconnect.backend.equivalence.adapters;

import fr.miageconnect.backend.entity.Cours;
import fr.miageconnect.backend.equivalence.application.SubjectWriter;
import fr.miageconnect.backend.equivalence.domain.Subject;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JpaSubjectWriter implements SubjectWriter {

    private final CoursJpaRepository coursRepository;
    private final UniversiteJpaRepository universiteRepository;

    public JpaSubjectWriter(CoursJpaRepository coursRepository, UniversiteJpaRepository universiteRepository) {
        this.coursRepository = coursRepository;
        this.universiteRepository = universiteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean universityExists(Long universityId) {
        return universiteRepository.existsById(universityId);
    }

    @Override
    @Transactional
    public Subject create(String title, String content, int ects, Long universityId) {
        Cours cours = new Cours();
        cours.setUniversite(universiteRepository.getReferenceById(universityId));
        cours.setTitre(title);
        cours.setContenu(content);
        cours.setEcts(ects);

        Cours saved = coursRepository.save(cours);
        return new Subject(saved.getId(), saved.getTitre(), saved.getContenu(), saved.getEcts(), universityId);
    }
}