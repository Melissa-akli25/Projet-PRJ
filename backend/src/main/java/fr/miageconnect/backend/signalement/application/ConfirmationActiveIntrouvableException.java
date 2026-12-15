package fr.miageconnect.backend.signalement.application;

public class ConfirmationActiveIntrouvableException extends RuntimeException {

    public ConfirmationActiveIntrouvableException(Long signalementId, Long etudiantId) {
        super("Aucune confirmation active trouvée pour l'étudiant " + etudiantId
                + " et le signalement " + signalementId);
    }
}
