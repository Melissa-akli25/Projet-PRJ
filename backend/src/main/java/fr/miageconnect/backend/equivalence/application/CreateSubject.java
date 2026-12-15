package fr.miageconnect.backend.equivalence.application;

import fr.miageconnect.backend.equivalence.domain.Subject;

public class CreateSubject {

    private final SubjectWriter writer;

    public CreateSubject(SubjectWriter writer) {
        this.writer = writer;
    }

    public Subject execute(String title, String content, int ects, Long universityId) {
        if(!writer.universityExists(universityId)) {
            throw new UniversityNotFoundException(universityId);
        }
        return writer.create(title, content, ects, universityId);
    }
}