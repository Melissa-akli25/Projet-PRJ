package fr.miageconnect.backend.signalement.suivi.application;

/** Un étudiant autre que l'auteur tente de changer le statut de suivi (traduite en 403 par l'API). */
public class ActionSuiviInterditeException extends RuntimeException {

    public ActionSuiviInterditeException(Long signalementId) {
        super("Seul l'auteur du signalement " + signalementId + " peut changer son statut de suivi.");
    }
}
