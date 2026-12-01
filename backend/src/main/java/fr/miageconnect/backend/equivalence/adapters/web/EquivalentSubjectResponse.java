package fr.miageconnect.backend.equivalence.adapters.web;

import fr.miageconnect.backend.equivalence.domain.SubjectMatch;

public record EquivalentSubjectResponse(
        Long id,
        String title,
        String content,
        int ects,
        Long universityId,
        double score) {

    public static EquivalentSubjectResponse from(SubjectMatch match) {
        return new EquivalentSubjectResponse(
                match.subject().id(),
                match.subject().title(),
                match.subject().content(),
                match.subject().ects(),
                match.subject().universityId(),
                match.score().value());
    }
}