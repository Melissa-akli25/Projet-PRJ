package fr.miageconnect.backend.equivalence.application;

import fr.miageconnect.backend.equivalence.domain.Subject;

public interface SubjectWriter {

    boolean universityExists(Long universityId);

    Subject create(String title, String content, int ects, Long universityId);
}