package fr.miageconnect.backend.signalement.application;

public class SignalementNonPublieException extends RuntimeException {

    public SignalementNonPublieException(Long signalementId) {
        super("Le signalement " + signalementId + " n'est pas publié");
    }
}
