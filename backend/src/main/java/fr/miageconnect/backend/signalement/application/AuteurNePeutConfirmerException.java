package fr.miageconnect.backend.signalement.application;

public class AuteurNePeutConfirmerException extends RuntimeException {

    public AuteurNePeutConfirmerException(Long signalementId) {
        super("L'auteur ne peut pas confirmer son propre signalement " + signalementId);
    }
}
