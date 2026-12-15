package fr.miageconnect.backend.signalement.application;

public class SignalementDejaPublieException extends RuntimeException {

    public SignalementDejaPublieException(Long signalementId) {
        super("Le signalement " + signalementId + " est déjà publié");
    }
}
