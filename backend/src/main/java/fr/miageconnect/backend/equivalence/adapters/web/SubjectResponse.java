package fr.miageconnect.backend.equivalence.adapters.web;

import fr.miageconnect.backend.equivalence.domain.Subject;

public record SubjectResponse(Long id, String title, String content, int ects, Long universityId) {

    public static SubjectResponse from(Subject subject) {
        return new SubjectResponse(subject.id(), subject.title(), subject.content(), subject.ects(), subject.universityId());
    }
}