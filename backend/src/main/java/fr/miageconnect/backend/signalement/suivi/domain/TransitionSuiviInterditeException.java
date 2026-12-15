package fr.miageconnect.backend.signalement.suivi.domain;

/** Transition absente du tableau (traduite en 409 par l'API). */
public class TransitionSuiviInterditeException extends RuntimeException {

    public TransitionSuiviInterditeException(StatutSuivi depuis, StatutSuivi vers) {
        super("Transition interdite : " + depuis + " -> " + vers + ".");
    }
}
