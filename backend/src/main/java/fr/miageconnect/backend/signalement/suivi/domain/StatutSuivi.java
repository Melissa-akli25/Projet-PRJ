package fr.miageconnect.backend.signalement.suivi.domain;

/*
 * Usage de l'IA : classe générée par l'IA (Claude) à partir de la fiche F10, relue par Hélios LOTT.
 */

/**
 * Cycle de vie du traitement d'un signalement publié (algorithme A, pattern State).
 *
 *   SIGNALE        -> PRIS_EN_CHARGE, REJETE (motif)
 *   PRIS_EN_CHARGE -> EN_TRAITEMENT, RESOLU, REJETE (motif)
 *   EN_TRAITEMENT  -> RESOLU, REJETE (motif)
 *   RESOLU         -> SIGNALE (réouverture, motif)
 *   REJETE         : état final
 */
public enum StatutSuivi {
    SIGNALE,
    PRIS_EN_CHARGE,
    EN_TRAITEMENT,
    RESOLU,
    REJETE;

    public boolean peutPasserA(StatutSuivi cible) {
        if (cible == null) {
            return false;
        }
        return switch (this) {
            case SIGNALE -> cible == PRIS_EN_CHARGE || cible == REJETE;
            case PRIS_EN_CHARGE -> cible == EN_TRAITEMENT || cible == RESOLU || cible == REJETE;
            case EN_TRAITEMENT -> cible == RESOLU || cible == REJETE;
            case RESOLU -> cible == SIGNALE;
            case REJETE -> false;
        };
    }

    /** Un rejet ou une réouverture doit être justifié. */
    public boolean exigeMotif(StatutSuivi cible) {
        return cible == REJETE || (this == RESOLU && cible == SIGNALE);
    }

    /** Terminé : plus rien n'est attendu (RESOLU peut cependant être rouvert). */
    public boolean estTermine() {
        return this == RESOLU || this == REJETE;
    }

    /**
     * Vérifie la transition et le motif ; renvoie le nouveau statut.
     * @param motif null si aucun motif n'est fourni
     */
    public StatutSuivi passerA(StatutSuivi cible, Motif motif) {
        if (!peutPasserA(cible)) {
            throw new TransitionSuiviInterditeException(this, cible);
        }
        if (exigeMotif(cible) && motif == null) {
            throw new MotifObligatoireException(this, cible);
        }
        return cible;
    }
}
