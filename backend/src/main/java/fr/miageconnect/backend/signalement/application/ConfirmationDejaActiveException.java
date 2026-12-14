package fr.miageconnect.backend.signalement.application;

public class ConfirmationDejaActiveException extends RuntimeException {

    public ConfirmationDejaActiveException(Long signalementId, Long etudiantId) {
        super("L'étudiant " + etudiantId + " a déjà une confirmation active pour le signalement " + signalementId);
    }
}
