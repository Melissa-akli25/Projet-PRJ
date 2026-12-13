package fr.miageconnect.backend.equivalence.domain;

public record SubjectMatch(Subject subject, SimilarityScore score) {
    public SubjectMatch {
        if (subject == null) {
            throw new IllegalArgumentException("La matière ne peut pas être nulle");
        }
        if (score == null) {
            throw new IllegalArgumentException("Le score ne peut pas être nul");
        }
    }
}