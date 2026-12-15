package fr.miageconnect.backend.service;

/** Levée quand un étudiant, une matière ou une demande n'existe pas (404). */
public class EntraideIntrouvableException extends RuntimeException {

    public EntraideIntrouvableException(String message) {
        super(message);
    }
}
