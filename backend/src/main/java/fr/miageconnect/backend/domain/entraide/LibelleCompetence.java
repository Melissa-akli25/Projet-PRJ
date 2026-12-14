package fr.miageconnect.backend.domain.entraide;

/*
 * Usage de l'IA : classe écrite par l'IA (Claude) à partir des règles de la fiche F5, relue par Hélios LOTT.
 * Niveau : écriture complète.
 */

import java.util.Objects;

/**
 * Objet valeur immuable : un libellé de compétence tel qu'affiché, et sa forme normalisée.
 * Deux libellés sont égaux si leurs formes normalisées sont égales (« Java » = « JAVA »).
 */
public final class LibelleCompetence {

    public static final int LONGUEUR_MAX = 150;

    private final String affiche;
    private final String normalise;

    public LibelleCompetence(String affiche) {
        Objects.requireNonNull(affiche, "Le libellé de compétence est obligatoire.");
        String nettoye = affiche.strip();
        String forme = NormalisateurCompetence.normaliser(nettoye);
        if (forme.isEmpty()) {
            throw new IllegalArgumentException("Le libellé de compétence est vide.");
        }
        if (nettoye.length() > LONGUEUR_MAX) {
            throw new IllegalArgumentException("Le libellé de compétence dépasse " + LONGUEUR_MAX + " caractères.");
        }
        this.affiche = nettoye;
        this.normalise = forme;
    }

    public String affiche() { return affiche; }

    public String normalise() { return normalise; }

    @Override
    public boolean equals(Object o) {
        return o instanceof LibelleCompetence autre && normalise.equals(autre.normalise);
    }

    @Override
    public int hashCode() {
        return normalise.hashCode();
    }

    @Override
    public String toString() { return affiche; }
}
