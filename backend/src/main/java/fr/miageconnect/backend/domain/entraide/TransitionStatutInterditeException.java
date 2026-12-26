package fr.miageconnect.backend.domain.entraide;

/** Levée quand on tente une transition de statut non autorisée (traduite en 409 par l'API). */
public class TransitionStatutInterditeException extends RuntimeException {

    public TransitionStatutInterditeException(StatutDemande depuis, StatutDemande vers) {
        super("Transition interdite : " + depuis + " -> " + vers + ".");
    }
}
