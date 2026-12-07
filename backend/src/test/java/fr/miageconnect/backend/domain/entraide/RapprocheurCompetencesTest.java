package fr.miageconnect.backend.domain.entraide;

/*
 * Usage de l'IA : tests écrits par l'IA (Claude) à partir des propriétés et des scénarios T1/T2
 * définis par Hélios LOTT dans la fiche F5 ; relus et validés par Hélios LOTT.
 */

import fr.miageconnect.backend.domain.entraide.RapprocheurCompetences.Resultat;
import fr.miageconnect.backend.domain.entraide.RapprocheurCompetences.Suggestion;
import fr.miageconnect.backend.domain.entraide.RapprocheurCompetences.TypeRapprochement;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RapprocheurCompetencesTest {

    private static final List<String> REFERENTIEL = List.of(
            "Java", "Programmation objet", "Modélisation SQL", "C++", "C#", "POO");

    // ---------------------------------------------------------------- Levenshtein

    @Test
    @DisplayName("Exemple de la fiche : programation objet -> programmation objet = 1 édition")
    void levenshteinExempleFiche() {
        assertEquals(1, RapprocheurCompetences.levenshtein("programation objet", "programmation objet"));
    }

    @Test
    @DisplayName("Exemple classique : kitten -> sitting = 3 éditions")
    void levenshteinExempleClassique() {
        assertEquals(3, RapprocheurCompetences.levenshtein("kitten", "sitting"));
    }

    @Test
    @DisplayName("Propriétés : lev(a,a)=0, lev(a,\"\")=|a|, symétrie, inégalité triangulaire")
    void levenshteinProprietes() {
        List<String> mots = List.of("", "a", "java", "javascript", "poo", "programmation objet", "sql");
        for (String a : mots) {
            assertEquals(0, RapprocheurCompetences.levenshtein(a, a));
            assertEquals(a.length(), RapprocheurCompetences.levenshtein(a, ""));
            for (String b : mots) {
                int ab = RapprocheurCompetences.levenshtein(a, b);
                assertEquals(ab, RapprocheurCompetences.levenshtein(b, a), "symétrie " + a + "/" + b);
                assertTrue(ab >= Math.abs(a.length() - b.length()), "borne inférieure " + a + "/" + b);
                for (String c : mots) {
                    int ac = RapprocheurCompetences.levenshtein(a, c);
                    int cb = RapprocheurCompetences.levenshtein(c, b);
                    assertTrue(ab <= ac + cb, "triangle " + a + "/" + c + "/" + b);
                }
            }
        }
    }

    @Test
    @DisplayName("Distance tolérée = floor(0,2 × longueur), sans erreur d'arrondi")
    void distanceToleree() {
        assertEquals(0, RapprocheurCompetences.distanceToleree(4));
        assertEquals(1, RapprocheurCompetences.distanceToleree(5));   // piège : (1 - 0.8) * 5 = 0.999...
        assertEquals(2, RapprocheurCompetences.distanceToleree(10));
        assertEquals(3, RapprocheurCompetences.distanceToleree(19));
    }

    // ---------------------------------------------------------------- rapprocher

    @Test
    @DisplayName("« JAVA » retrouve la compétence existante « Java » (EXACTE)")
    void correspondanceExacteMalgreCasse() {
        Resultat r = RapprocheurCompetences.rapprocher("  JAVA ", REFERENTIEL);
        assertEquals(TypeRapprochement.EXACTE, r.type());
        assertEquals("Java", r.competence());
        assertTrue(r.suggestions().isEmpty());
    }

    @Test
    @DisplayName("« modelisation sql » retrouve « Modélisation SQL » (EXACTE)")
    void correspondanceExacteMalgreAccents() {
        Resultat r = RapprocheurCompetences.rapprocher("modelisation sql", REFERENTIEL);
        assertEquals(TypeRapprochement.EXACTE, r.type());
        assertEquals("Modélisation SQL", r.competence());
    }

    @Test
    @DisplayName("« Programation objet » propose « Programmation objet » avec sim ≈ 0,947")
    void suggestionFauteDeFrappe() {
        Resultat r = RapprocheurCompetences.rapprocher("Programation objet", REFERENTIEL);
        assertEquals(TypeRapprochement.SUGGESTIONS, r.type());
        assertEquals(1, r.suggestions().size());
        assertEquals("Programmation objet", r.suggestions().get(0).competence());
        assertEquals(1 - 1.0 / 19, r.suggestions().get(0).sim(), 1e-9);
    }

    @Test
    @DisplayName("Une saisie éloignée de tout le référentiel est une NOUVELLE compétence")
    void nouvelleCompetence() {
        Resultat r = RapprocheurCompetences.rapprocher("Python", REFERENTIEL);
        assertEquals(TypeRapprochement.NOUVELLE, r.type());
        assertTrue(r.suggestions().isEmpty());
    }

    @Test
    @DisplayName("Libellé de 3 caractères ou moins : jamais rapproché d'un autre (« C » ≠ « R », « SQK » ≠ « SQL »)")
    void libellesCourtsSansRapprochement() {
        assertEquals(TypeRapprochement.NOUVELLE, RapprocheurCompetences.rapprocher("C", List.of("R")).type());
        assertEquals(TypeRapprochement.NOUVELLE, RapprocheurCompetences.rapprocher("SQK", List.of("SQL")).type());
        assertEquals(TypeRapprochement.NOUVELLE, RapprocheurCompetences.rapprocher("C#", REFERENTIEL.subList(3, 4)).type());
    }

    @Test
    @DisplayName("Au plus 3 suggestions, par similarité décroissante puis ordre alphabétique")
    void auPlusTroisSuggestionsTriees() {
        List<String> referentiel = List.of("Javad", "Javab", "Javaxy", "Javac", "Javaa");
        Resultat r = RapprocheurCompetences.rapprocher("javax", referentiel);
        assertEquals(TypeRapprochement.SUGGESTIONS, r.type());
        List<String> noms = r.suggestions().stream().map(Suggestion::competence).toList();
        // « javaxy » : 1 insertion sur 6 -> 0,83 ; les autres : 1 substitution sur 5 -> 0,80
        assertEquals(List.of("Javaxy", "Javaa", "Javab"), noms);
    }

    @Test
    @DisplayName("Une saisie vide ou faite de ponctuation est refusée")
    void saisieVideRefusee() {
        assertThrows(IllegalArgumentException.class, () -> RapprocheurCompetences.rapprocher("   ", REFERENTIEL));
        assertThrows(IllegalArgumentException.class, () -> RapprocheurCompetences.rapprocher("!!!", REFERENTIEL));
    }

    @Test
    @DisplayName("Référentiel vide : toute saisie valide est une NOUVELLE compétence")
    void referentielVide() {
        assertEquals(TypeRapprochement.NOUVELLE, RapprocheurCompetences.rapprocher("Java", List.of()).type());
    }

    // ---------------------------------------------------------------- scénarios de la fiche

    @Test
    @DisplayName("T1 (partie A) : « Java » et « java » fusionnent, « Programmation Java » reste distincte")
    void scenarioT1Competences() {
        List<String> referentiel = List.of("Java");
        assertEquals(TypeRapprochement.EXACTE, RapprocheurCompetences.rapprocher("Java", referentiel).type());
        assertEquals(TypeRapprochement.EXACTE, RapprocheurCompetences.rapprocher("java", referentiel).type());
        assertEquals(TypeRapprochement.NOUVELLE, RapprocheurCompetences.rapprocher("Programmation Java", referentiel).type());
    }

    @Test
    @DisplayName("T2 (partie A) : « Programmation orientée objet » n'est pas rapprochée de « POO » (limite connue)")
    void scenarioT2Competences() {
        Resultat r = RapprocheurCompetences.rapprocher("Programmation orientée objet", List.of("POO"));
        assertEquals(TypeRapprochement.NOUVELLE, r.type());
    }
}
