package fr.miageconnect.backend.equivalence.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;

import org.junit.jupiter.api.Test;

public class SimilarityCalculatorTest {
    private static final List<String> CORPUS = List.of(
        "SQL modèle relationnel normalisation",
        "algèbre linéaire matrices vecteurs",
        "SQL requêtes jointures index",
        "réseaux protocoles TCP routage"
    );

    @Test
    void titresIdentiquesDonnentUn() {
        SimilarityScore s = SimilarityCalculator.dice("Bases de données", "Bases de données");
        assertEquals(1.0, s.value(), 0.0001);
    }

    @Test
    void titresSansRienEnCommunDonnentZero() {
        SimilarityScore s = SimilarityCalculator.dice("Algèbre", "Python");
        assertEquals(0.0, s.value(), 0.0001);
    }

    @Test
    void titresProchesDonnentUnScoreEleveMaisInferieurAUn() {
        SimilarityScore s = SimilarityCalculator.dice("Bases de données", "Base de donnees");
        assertTrue(s.value() > 0.8);
        assertTrue(s.value() < 1.0);
    }

    @Test
    void ignoreLaCasseEtLesAccents() {
        SimilarityScore s = SimilarityCalculator.dice("BASES DE DONNÉES", "bases de donnees");
        assertEquals(1.0, s.value(), 0.0001);
    }

    @Test
    void titreNullDonneZero() {
        assertEquals(0.0, SimilarityCalculator.dice(null, "Bases de données").value(), 0.0001);
        assertEquals(0.0, SimilarityCalculator.dice("Bases de données", null).value(), 0.0001);
    }

    @Test
    void titreVideDonneZero() {
        assertEquals(0.0, SimilarityCalculator.dice("   ", "Bases de données").value(), 0.0001);
    }

    @Test
    void contenusIdentiquesDonnentUn() {
        SimilarityScore s = SimilarityCalculator.cosine("SQL modèle relationnel", "SQL modèle relationnel", CORPUS);

        assertEquals(1.0, s.value(), 0.0001);
    }

    @Test
    void contenusSansMotCommunDonnentZero() {
        SimilarityScore s = SimilarityCalculator.cosine("algèbre matrices", "réseaux protocoles", CORPUS);

        assertEquals(0.0, s.value(), 0.0001);
    }

    @Test
    void contenusQuiPartagentDesMotsDonnentUnScoreIntermediaire() {
        SimilarityScore s = SimilarityCalculator.cosine("SQL modèle relationnel", "SQL requêtes jointures", CORPUS);

        assertTrue(s.value() > 0.0);
        assertTrue(s.value() < 1.0);
    }

    @Test
    void contenuNullOuVideDonneZero() {
        assertEquals(0.0, SimilarityCalculator.cosine(null, "SQL", CORPUS).value(), 0.0001);
        assertEquals(0.0, SimilarityCalculator.cosine("SQL", null, CORPUS).value(), 0.0001);
        assertEquals(0.0, SimilarityCalculator.cosine("   ", "SQL", CORPUS).value(), 0.0001);
    }

    @Test
    void corpusNullNePlantePas() {
        SimilarityScore s = SimilarityCalculator.cosine("SQL modèle", "SQL requêtes", null);

        assertTrue(s.value() >= 0.0 && s.value() <= 1.0);
    }   

    @Test
    void unMotRarePesePlusQuUnMotFrequent() {
        SimilarityScore partageMotFrequent = SimilarityCalculator.cosine("sql algèbre", "sql réseaux", CORPUS);

        SimilarityScore partageMotRare = SimilarityCalculator.cosine("relationnel algèbre", "relationnel réseaux", CORPUS);

        assertTrue(partageMotRare.value() > partageMotFrequent.value());
    }

    @Test
    void unMotAbsentDuCorpusNePlantePas() {
        SimilarityScore s = SimilarityCalculator.cosine("kubernetes sql", "kubernetes sql",CORPUS);

        assertEquals(1.0, s.value(), 0.0001);
    }

    @Test
    void combineDeuxScoresAvecLaBonnePonderation() {
        SimilarityScore contentScore = new SimilarityScore(0.8);
        SimilarityScore titleScore = new SimilarityScore(0.6);

        SimilarityScore resultat = SimilarityCalculator.combine(contentScore, titleScore);

        assertEquals(0.74, resultat.value(), 0.0001);
    }

    @Test
    void combineDonne70PourcentAuContenu() {
        SimilarityScore resultat = SimilarityCalculator.combine(SimilarityScore.ONE, SimilarityScore.ZERO);

        assertEquals(0.7, resultat.value(), 0.0001);
    }

    @Test
    void combineDonne30PourcentAuTitre() {
        SimilarityScore resultat = SimilarityCalculator.combine(SimilarityScore.ZERO, SimilarityScore.ONE);

        assertEquals(0.3, resultat.value(), 0.0001);
    }

    @Test
    void combineDeuxScoresParfaitsDonneUn() {
        SimilarityScore resultat = SimilarityCalculator.combine(SimilarityScore.ONE, SimilarityScore.ONE);

        assertEquals(1.0, resultat.value(), 0.0001);
    }

}