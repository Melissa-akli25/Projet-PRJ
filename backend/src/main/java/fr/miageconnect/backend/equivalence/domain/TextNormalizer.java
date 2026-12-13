package fr.miageconnect.backend.equivalence.domain;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public final class TextNormalizer {

    private static final Set<String> STOP_WORDS = Set.of(
            "le", "la", "les", "un", "une", "des", "de", "du", "et", "en",
            "au", "aux", "pour", "sur", "dans", "par", "avec", "est", "sont",
            "ce", "cette", "ces", "qui", "que", "ou", "l", "d", "qu");

    private TextNormalizer() {
    }

    public static List<String> tokenize(String text) {
        if(text == null || text.isBlank()) {
            return List.of();
        }
        String withoutAccents = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return Arrays.stream(withoutAccents.toLowerCase().split("[^a-z0-9]+"))
                .filter(word -> !word.isBlank())
                .filter(word -> !STOP_WORDS.contains(word))
                .toList();
    }
}