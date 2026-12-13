package fr.miageconnect.backend.equivalence.domain;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class SimilarityScoreTest {

    @Test //indique que c'est un test a java
    void accepteZero() { 
        assertDoesNotThrow(() -> new SimilarityScore(0));
    }

    @Test
    void accepteUneValeurIntermediaire() { 
        assertDoesNotThrow(() -> new SimilarityScore(0.5));
    }

    @Test
    void accepteUn() { 
        assertDoesNotThrow(() -> new SimilarityScore(1));
    }

    @Test
    void refuseUneValeurNegative() { 
        assertThrows(IllegalArgumentException.class, () -> new SimilarityScore(-0.1));
    }

    @Test
    void refuseUneValeurSuperieureAUn() { 
        assertThrows(IllegalArgumentException.class, () -> new SimilarityScore(1.1));
    }

    @Test
    void refuseNaN() {
        assertThrows(IllegalArgumentException.class, () -> new SimilarityScore(Double.NaN));
     }

    @Test
    void lesConstantesZeroEtOneOntLesBonnesValeurs() { 
        assertEquals(0.0, SimilarityScore.ZERO.value());
        assertEquals(1.0, SimilarityScore.ONE.value());
    }
}