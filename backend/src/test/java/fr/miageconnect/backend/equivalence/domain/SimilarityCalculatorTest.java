package fr.miageconnect.backend.equivalence.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class SimilarityCalculatorTest {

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
}