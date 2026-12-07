package fr.miageconnect.backend.domain.entraide;

/** Normalisation des textes saisis (compétences, mots des titres). Commune aux algorithmes A et B. */
public final class NormalisateurCompetence {

    private NormalisateurCompetence() {
    }

    /** strip, minuscules, sans accents, ponctuation -> espace (sauf + et #), espaces réduits. */
    public static String normaliser(String texte) {
        // TODO (Hélios) : reprendre normaliser() de ton prototype, avec le requireNonNull.
        throw new UnsupportedOperationException("À écrire");
    }
}
