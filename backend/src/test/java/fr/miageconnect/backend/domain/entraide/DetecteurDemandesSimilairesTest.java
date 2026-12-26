package fr.miageconnect.backend.domain.entraide;

/*
 * Usage de l'IA : tests écrits par l'IA (Claude) à partir des propriétés et des scénarios T1/T2
 * définis par Hélios LOTT dans la fiche F5 ; relus et validés par Hélios LOTT.
 */

import fr.miageconnect.backend.domain.entraide.DetecteurDemandesSimilaires.DemandeComparable;
import fr.miageconnect.backend.domain.entraide.DetecteurDemandesSimilaires.Similaire;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DetecteurDemandesSimilairesTest {

    private static DemandeComparable demande(Long id, String titre, String... competences) {
        return new DemandeComparable(id, titre, Set.of(competences));
    }

    private static List<Long> ids(List<Similaire> resultats) {
        return resultats.stream().map(s -> s.demande().id()).toList();
    }

    // ---------------------------------------------------------------- Jaccard

    @Test
    @DisplayName("Propriétés de Jaccard : J(A,A)=1, symétrie, 0 ≤ J ≤ 1, J(∅,∅)=0, disjoints = 0")
    void jaccardProprietes() {
        List<Set<String>> ensembles = List.of(Set.of(), Set.of("a"), Set.of("a", "b"), Set.of("b", "c", "d"), Set.of("x"));
        for (Set<String> a : ensembles) {
            if (!a.isEmpty()) assertEquals(1.0, DetecteurDemandesSimilaires.jaccard(a, a), 1e-9);
            for (Set<String> b : ensembles) {
                double j = DetecteurDemandesSimilaires.jaccard(a, b);
                assertEquals(j, DetecteurDemandesSimilaires.jaccard(b, a), 1e-9);
                assertTrue(j >= 0 && j <= 1);
            }
        }
        assertEquals(0.0, DetecteurDemandesSimilaires.jaccard(Set.of(), Set.of()), 1e-9);
        assertEquals(0.0, DetecteurDemandesSimilaires.jaccard(Set.of("a"), Set.of("x")), 1e-9);
        assertEquals(1.0 / 3, DetecteurDemandesSimilaires.jaccard(Set.of("a", "b"), Set.of("b", "c")), 1e-9);
    }

    // ---------------------------------------------------------------- mots du titre

    @Test
    @DisplayName("Mots du titre : accents retirés, mots vides et élisions supprimés")
    void motsDuTitre() {
        assertEquals(Set.of("comprendre", "heritage", "polymorphisme"),
                DetecteurDemandesSimilaires.motsDuTitre("Comprendre l'héritage et le polymorphisme"));
        assertEquals(Set.of("probleme", "polymorphisme", "java"),
                DetecteurDemandesSimilaires.motsDuTitre("Problème avec le polymorphisme en Java"));
    }

    // ---------------------------------------------------------------- score

    @Test
    @DisplayName("Exemple de la fiche : score(nouvelle, D1) = 0,7 × 1 + 0,3 × 1/5 = 0,76")
    void scoreExempleFiche() {
        DemandeComparable nouvelle = demande(null, "Comprendre l'héritage et le polymorphisme", "poo", "java");
        DemandeComparable d1 = demande(1L, "Problème avec le polymorphisme en Java", "poo", "java");
        assertEquals(0.76, DetecteurDemandesSimilaires.score(nouvelle, d1), 1e-9);
    }

    @Test
    @DisplayName("Les compétences sont normalisées : {« JAVA »} et {« java »} sont identiques")
    void competencesNormaliseesALaConstruction() {
        assertEquals(Set.of("java"), demande(1L, "Titre", "JAVA").competences());
        assertEquals(0.7 + 0.3, DetecteurDemandesSimilaires.score(demande(1L, "Boucles", "JAVA"),
                demande(2L, "Boucles", "java")), 1e-9);
    }

    @Test
    @DisplayName("Une demande sans titre est refusée")
    void titreObligatoire() {
        assertThrows(NullPointerException.class, () -> demande(1L, null, "java"));
    }

    // ---------------------------------------------------------------- detecter

    @Test
    @DisplayName("Exemple de la fiche : seule D1 (0,76) est signalée, D2 (0,23) et D3 (0,29) ne le sont pas")
    void detecterExempleFiche() {
        DemandeComparable nouvelle = demande(null, "Comprendre l'héritage et le polymorphisme", "poo", "java");
        List<DemandeComparable> candidates = List.of(
                demande(1L, "Problème avec le polymorphisme en Java", "poo", "java"),
                demande(2L, "Exceptions et try/catch", "java", "gestion des erreurs"),
                demande(3L, "Héritage multiple en C++", "poo", "c++"));
        List<Similaire> res = DetecteurDemandesSimilaires.detecter(nouvelle, candidates);
        assertEquals(List.of(1L), ids(res));
        assertEquals(0.76, res.get(0).score(), 1e-9);
    }

    @Test
    @DisplayName("Un score exactement égal au seuil 0,5 est retenu")
    void seuilInclusif() {
        // J(compétences) = 2/4 = 0,5 et J(titre) = 2/4 = 0,5 -> 0,35 + 0,15 = 0,5
        DemandeComparable nouvelle = demande(null, "alpha beta", "a", "b");
        DemandeComparable candidate = demande(1L, "alpha beta gamma delta", "a", "b", "c", "d");
        assertEquals(List.of(1L), ids(DetecteurDemandesSimilaires.detecter(nouvelle, List.of(candidate))));
    }

    @Test
    @DisplayName("Au plus 3 résultats, par score décroissant ; à score égal, la plus ancienne (id le plus petit) d'abord")
    void auPlusTroisResultatsTries() {
        DemandeComparable nouvelle = demande(null, "Aide sur les boucles", "java");
        List<DemandeComparable> candidates = new ArrayList<>();
        for (long id = 9; id >= 5; id--) candidates.add(demande(id, "Aide sur les boucles", "java"));  // score 1
        candidates.add(demande(2L, "Boucles for et while", "java"));                                   // score 0,775
        List<Similaire> res = DetecteurDemandesSimilaires.detecter(nouvelle, candidates);
        assertEquals(List.of(5L, 6L, 7L), ids(res));
        for (int i = 1; i < res.size(); i++) assertTrue(res.get(i - 1).score() >= res.get(i).score());
    }

    @Test
    @DisplayName("Une demande n'est jamais signalée comme similaire à elle-même")
    void exclutLaDemandeElleMeme() {
        DemandeComparable d = demande(4L, "Aide sur les boucles", "java");
        assertTrue(DetecteurDemandesSimilaires.detecter(d, List.of(d)).isEmpty());
    }

    @Test
    @DisplayName("Aucune candidate : liste vide")
    void aucuneCandidate() {
        assertTrue(DetecteurDemandesSimilaires.detecter(demande(null, "Titre", "java"), List.of()).isEmpty());
    }

    // ---------------------------------------------------------------- scénarios de la fiche

    @Test
    @DisplayName("T1 (partie B) : la demande « java » est signalée (≥ 0,7), celle en « programmation java » ne l'est pas (≈ 0,1)")
    void scenarioT1Demandes() {
        DemandeComparable nouvelle = demande(null, "Aide sur les boucles", "Java");
        DemandeComparable memeCompetence = demande(1L, "Boucles for et while", "java");
        DemandeComparable autreFormulation = demande(2L, "Problème de boucles", "programmation java");

        assertTrue(DetecteurDemandesSimilaires.score(nouvelle, memeCompetence) >= 0.7);
        assertEquals(0.1, DetecteurDemandesSimilaires.score(nouvelle, autreFormulation), 1e-9);
        assertEquals(List.of(1L), ids(DetecteurDemandesSimilaires.detecter(nouvelle, List.of(memeCompetence, autreFormulation))));
    }

    @Test
    @DisplayName("T2 (partie B) : « POO » vs « programmation orientée objet », même titre -> score 0,3, pas de signalement")
    void scenarioT2Demandes() {
        DemandeComparable nouvelle = demande(null, "Comprendre les classes", "POO");
        DemandeComparable autre = demande(1L, "Comprendre les classes", "Programmation orientée objet");
        assertEquals(0.3, DetecteurDemandesSimilaires.score(nouvelle, autre), 1e-9);
        assertTrue(DetecteurDemandesSimilaires.detecter(nouvelle, List.of(autre)).isEmpty());
    }
}
