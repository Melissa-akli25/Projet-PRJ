package fr.miageconnect.backend.domain.entraide;

/**
 * Cycle de vie d'une demande d'entraide (pattern State sous forme d'énumération).
 *
 *   OUVERTE  -> EN_COURS, FERMEE
 *   EN_COURS -> OUVERTE, RESOLUE, FERMEE
 *   RESOLUE, FERMEE : états finaux
 */
public enum StatutDemande {
    OUVERTE,
    EN_COURS,
    RESOLUE,
    FERMEE;

    /** Vrai si la transition de ce statut vers la cible est autorisée par le tableau ci-dessus. */
    public boolean peutPasserA(StatutDemande cible) {
        // TODO (Hélios) : traduire le tableau des transitions, par exemple avec un switch sur this.
        throw new UnsupportedOperationException("À écrire");
    }

    /** Renvoie la cible si la transition est autorisée, sinon lève TransitionStatutInterditeException. */
    public StatutDemande passerA(StatutDemande cible) {
        // TODO (Hélios) : utiliser peutPasserA ; refuser aussi une cible null.
        throw new UnsupportedOperationException("À écrire");
    }
}
