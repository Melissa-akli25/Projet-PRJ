package fr.miageconnect.backend.domain.entraide;

/*
 * Usage de l'IA : algorithme écrit par Hélios LOTT (prototype Rapprochement.java, corrigé après revue de l'IA) ;
 * découpage en classe et adaptation au squelette par l'IA (Claude). Niveau : intégration / refactorisation.
 */

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;

/** Normalisation des textes saisis (compétences, mots des titres). Commune aux algorithmes A et B. */
public final class NormalisateurCompetence {

    private NormalisateurCompetence() {
    }

    /** strip, minuscules, sans accents, ponctuation -> espace (sauf + et #), espaces réduits. */
    public static String normaliser(String texte) {
        Objects.requireNonNull(texte, "le texte à normaliser est obligatoire");
        String s = texte.strip().toLowerCase(Locale.ROOT);
        s = Normalizer.normalize(s, Normalizer.Form.NFD)
                      .replaceAll("\\p{M}", "");           // retire les accents décomposés
        s = s.replaceAll("[^\\p{L}\\p{N}\\s+#]", " ");     // ponctuation -> espace
        return s.replaceAll("\\s+", " ").strip();           // réduit les espaces multiples
    }
}
