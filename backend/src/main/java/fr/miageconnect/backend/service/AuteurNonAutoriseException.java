package fr.miageconnect.backend.service;

/** Levée quand un étudiant agit sur une demande dont il n'est pas l'auteur (403). */
public class AuteurNonAutoriseException extends RuntimeException {

    public AuteurNonAutoriseException(String message) {
        super(message);
    }
}
