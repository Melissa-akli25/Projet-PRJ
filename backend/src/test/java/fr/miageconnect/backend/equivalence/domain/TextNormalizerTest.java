package fr.miageconnect.backend.equivalence.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

public class TextNormalizerTest {

    @Test
    void retourneUneListeVideSiLeTexteEstNull() {
        assertEquals(List.of(), TextNormalizer.tokenize(null));
    }

    @Test
    void conserveLesDoublons() {
        assertEquals(List.of("sql", "sql"), TextNormalizer.tokenize("SQL sql"));
    }

    @Test
    void retireLesCedilles() {
        assertEquals(List.of("lecon"), TextNormalizer.tokenize("leçon"));
    }
    
    @Test
    void supprimeLesMotsVidesEtLesAccents() {
        assertEquals(List.of("bases", "donnees"), TextNormalizer.tokenize("Les Bases de Données"));
    }

    @Test
    void ignoreLaCasseEtLaPonctuation() {
        assertEquals(List.of("sql", "requetes"), TextNormalizer.tokenize("SQL, requêtes."));
    }

    @Test
    void separeLesMotsAuxApostrophes() {
        assertEquals(List.of("algebre"), TextNormalizer.tokenize("l'algèbre"));
    }

    @Test
    void retourneUneListeVideSiLeTexteEstVide() {
        assertEquals(List.of(), TextNormalizer.tokenize("   "));
    }
}