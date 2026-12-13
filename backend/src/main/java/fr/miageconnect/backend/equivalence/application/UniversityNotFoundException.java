package fr.miageconnect.backend.equivalence.application;

public class UniversityNotFoundException extends RuntimeException {

    public UniversityNotFoundException(Long universityId) {
        super("Université introuvable : " + universityId);
    }
}