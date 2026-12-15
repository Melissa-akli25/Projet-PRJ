package fr.miageconnect.backend.equivalence.application;

public class SubjectNotFoundException extends RuntimeException {
    public SubjectNotFoundException(Long id) {
        super("Matière introuvable : " + id);
    }
}