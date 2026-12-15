package fr.miageconnect.backend.signalement.suivi.domain;

/*
 * Usage de l'IA : algorithme écrit par Hélios LOTT ; relecture et corrections signalées par l'IA (Claude).
 */

/** Levée par l'algorithme B dès qu'une incohérence est trouvée : l'analyse s'arrête. */
public class HistoriqueIncoherentException extends RuntimeException {
    private final int position;   // index (0-based) de l'entrée fautive dans l'historique

    public HistoriqueIncoherentException(int position, String raison) {
        super("Historique incohérent à l'entrée " + (position + 1) + " : " + raison);
        this.position = position;
    }

    public int position() { return position; }
}
