package fr.miageconnect.backend.domain.entraide;

import java.util.Collection;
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
        // TODO (Hélios) : reprendre rapprocher() du prototype corrigé, avec une différence :
        //   le référentiel contient maintenant les libellés AFFICHÉS. Pour chacun, comparer
        //   NormalisateurCompetence.normaliser(libelle) à la saisie normalisée, mais renvoyer
        //   le libellé affiché (« Programmation objet » et non « programmation objet »).
        throw new UnsupportedOperationException("À écrire");
    }

    /** Distance de Levenshtein sur deux lignes (package-private pour être testable). */
    static int levenshtein(String a, String b) {
        // TODO (Hélios) : reprendre levenshtein() du prototype corrigé.
        throw new UnsupportedOperationException("À écrire");
    }

    /** floor(0,2 × longueurMax), avec la tolérance d'arrondi 1e-9. */
    static int distanceToleree(int longueurMax) {
        // TODO (Hélios) : reprendre distanceToleree() du prototype corrigé.
        throw new UnsupportedOperationException("À écrire");
    }
}
