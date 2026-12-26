package fr.miageconnect.backend.domain.entraide;

/*
 * Usage de l'IA : classe écrite par l'IA (Claude) à partir des règles de la fiche F5, relue par Hélios LOTT.
 * Niveau : écriture complète.
 */

import java.util.Objects;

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
        return switch (this) {
            case OUVERTE -> cible == EN_COURS || cible == FERMEE;
            case EN_COURS -> cible == OUVERTE || cible == RESOLUE || cible == FERMEE;
            case RESOLUE, FERMEE -> false;
        };
    }

    /** Renvoie la cible si la transition est autorisée, sinon lève TransitionStatutInterditeException. */
    public StatutDemande passerA(StatutDemande cible) {
        Objects.requireNonNull(cible, "Le statut cible est obligatoire.");
        if (!peutPasserA(cible)) {
            throw new TransitionStatutInterditeException(this, cible);
        }
        return cible;
    }
}
