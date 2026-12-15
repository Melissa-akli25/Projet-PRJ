package fr.miageconnect.backend.signalement.suivi.domain;

/** Rejet ou réouverture sans motif (traduite en 400 par l'API). */
public class MotifObligatoireException extends RuntimeException {

    public MotifObligatoireException(StatutSuivi depuis, StatutSuivi vers) {
        super("Un motif est obligatoire pour passer de " + depuis + " à " + vers + ".");
    }
}
