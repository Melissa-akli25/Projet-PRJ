package fr.miageconnect.backend.signalement.suivi.domain;

/*
 * Usage de l'IA : classe générée par l'IA (Claude) à partir de la fiche F10, relue par Hélios LOTT.
 */

import java.util.Objects;

/** Objet valeur : justification d'un rejet ou d'une réouverture (10 à 500 caractères). */
public record Motif(String texte) {

    public static final int LONGUEUR_MIN = 10;
    public static final int LONGUEUR_MAX = 500;

    public Motif {
        Objects.requireNonNull(texte, "Le motif est obligatoire.");
        texte = texte.strip();
        if (texte.length() < LONGUEUR_MIN || texte.length() > LONGUEUR_MAX) {
            throw new IllegalArgumentException("Le motif doit contenir entre " + LONGUEUR_MIN
                    + " et " + LONGUEUR_MAX + " caractères.");
        }
    }

    /** Motif facultatif : une saisie vide ou absente donne null. */
    public static Motif depuis(String saisie) {
        return saisie == null || saisie.isBlank() ? null : new Motif(saisie);
    }
}
