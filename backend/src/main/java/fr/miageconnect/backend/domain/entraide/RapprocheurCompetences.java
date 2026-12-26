package fr.miageconnect.backend.domain.entraide;

/*
 * Usage de l'IA : algorithme écrit par Hélios LOTT (prototype Rapprochement.java, corrigé après revue de l'IA) ;
 * découpage en classe et adaptation au squelette par l'IA (Claude). Niveau : intégration / refactorisation.
 */

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/** Algorithme A : rapprochement d'une saisie avec le référentiel de compétences (Levenshtein). */
public final class RapprocheurCompetences {

    public static final double SEUIL_SIM = 0.8;
    public static final int MAX_SUGGESTIONS = 3;

    public enum TypeRapprochement { EXACTE, SUGGESTIONS, NOUVELLE }

    /** competence = libellé affiché (celui du référentiel pour EXACTE, la saisie nettoyée sinon). */
    public record Resultat(TypeRapprochement type, String competence, List<Suggestion> suggestions) {}

    /** competence = libellé affiché du référentiel, pas sa forme normalisée. */
    public record Suggestion(String competence, double sim) {}

    private RapprocheurCompetences() {
    }

    /**
     * @param saisie            texte saisi par l'étudiant
     * @param libellesExistants noms des compétences en base (table competence), tels qu'affichés
     */
    public static Resultat rapprocher(String saisie, Collection<String> libellesExistants) {
        String x = NormalisateurCompetence.normaliser(saisie);
        if (x.isEmpty()) {
            throw new IllegalArgumentException("Le libellé de compétence est vide.");
        }

        // 1. Correspondance exacte : on réutilise la compétence existante (libellé affiché)
        for (String libelle : libellesExistants) {
            if (NormalisateurCompetence.normaliser(libelle).equals(x)) {
                return new Resultat(TypeRapprochement.EXACTE, libelle, List.of());
            }
        }

        // 2. Recherche des compétences proches
        List<Suggestion> proches = new ArrayList<>();
        for (String libelle : libellesExistants) {
            String c = NormalisateurCompetence.normaliser(libelle);
            int longueurMax = Math.max(x.length(), c.length());
            int tolerance = distanceToleree(longueurMax);
            // Élagage : lev >= différence de longueur, inutile de calculer si elle dépasse déjà la tolérance
            if (Math.abs(x.length() - c.length()) > tolerance) {
                continue;
            }
            int lev = levenshtein(x, c);
            if (lev <= tolerance) {                                // test en entiers : pas d'erreur d'arrondi
                proches.add(new Suggestion(libelle, 1.0 - (double) lev / longueurMax));
            }
        }

        // 3. Aucune proche : nouvelle compétence ; sinon les 3 meilleures (égalité : ordre alphabétique)
        String saisieNettoyee = saisie.strip();
        if (proches.isEmpty()) {
            return new Resultat(TypeRapprochement.NOUVELLE, saisieNettoyee, List.of());
        }
        proches.sort(Comparator.comparingDouble(Suggestion::sim).reversed()
                               .thenComparing(Suggestion::competence));
        return new Resultat(TypeRapprochement.SUGGESTIONS, saisieNettoyee,
                List.copyOf(proches.subList(0, Math.min(MAX_SUGGESTIONS, proches.size()))));
    }

    /** Distance de Levenshtein sur deux lignes : O(|a|·|b|) en temps, O(min(|a|,|b|)) en mémoire. */
    static int levenshtein(String a, String b) {
        if (a.length() < b.length()) { String t = a; a = b; b = t; }   // b = la plus courte : moins de mémoire
        int[] prec = new int[b.length() + 1];
        int[] cour = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prec[j] = j;      // "" -> b[0..j] : j insertions

        for (int i = 1; i <= a.length(); i++) {
            cour[0] = i;                                         // a[0..i] -> "" : i suppressions
            for (int j = 1; j <= b.length(); j++) {
                int cout = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                cour[j] = Math.min(Math.min(
                        prec[j] + 1,          // suppression
                        cour[j - 1] + 1),     // insertion
                        prec[j - 1] + cout);  // substitution (ou rien si identiques)
            }
            int[] tmp = prec; prec = cour; cour = tmp;           // la ligne courante devient la précédente
        }
        return prec[b.length()];
    }

    /**
     * Nombre maximal d'éditions pour que sim >= SEUIL_SIM, c'est-à-dire floor(0,2 × longueurMax).
     * Le 1e-9 compense l'arrondi des doubles : (1 - 0.8) vaut 0.19999999999999996 en Java.
     */
    static int distanceToleree(int longueurMax) {
        return (int) Math.floor((1 - SEUIL_SIM) * longueurMax + 1e-9);
    }
}
