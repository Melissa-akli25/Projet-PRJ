package fr.miageconnect.backend.equivalence.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class SubjectMatchTest {

    private static final Subject SUBJECT = new Subject(1L, "Bases de données", "SQL modèle relationnel", 6, 10L);

    @Test
    void conserveLaMatiereEtLeScore() {
        SubjectMatch match = new SubjectMatch(SUBJECT, new SimilarityScore(0.8));

        assertEquals(SUBJECT, match.subject());
        assertEquals(0.8, match.score().value(), 0.0001);
    }

    @Test
    void refuseUneMatiereNulle() {
        assertThrows(IllegalArgumentException.class, () -> new SubjectMatch(null, SimilarityScore.ONE));
    }

    @Test
    void refuseUnScoreNul() {
        assertThrows(IllegalArgumentException.class, () -> new SubjectMatch(SUBJECT, null));
    }
}