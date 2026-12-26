package fr.miageconnect.backend.service;

/** Levée quand un étudiant inactif tente de publier (422). */
public class EtudiantInactifException extends RuntimeException {

    public EtudiantInactifException(String message) {
        super(message);
    }
}
