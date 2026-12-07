package fr.miageconnect.backend.signalement.application;

public class SignalementIntrouvableException extends RuntimeException {

    public SignalementIntrouvableException(Long signalementId) {
        super("Aucun signalement trouvé avec l'identifiant " + signalementId);
    }
}
