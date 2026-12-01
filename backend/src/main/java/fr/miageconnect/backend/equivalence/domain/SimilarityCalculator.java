
package fr.miageconnect.backend.equivalence.domain;

import java.util.ArrayList;
import java.util.List;

public final class SimilarityCalculator {

    private SimilarityCalculator() {
    }

    public static SimilarityScore dice(String title1, String title2) {
        if(title1 == null || title2 == null) {
            return SimilarityScore.ZERO;
        }

        String texte1 = String.join(" ", TextNormalizer.tokenize(title1));
        String texte2 = String.join(" ", TextNormalizer.tokenize(title2));

        if(texte1.isEmpty() || texte2.isEmpty()) {
            return SimilarityScore.ZERO;
        }

        if(texte1.equals(texte2)) {
            return SimilarityScore.ONE;
        }

        if(texte1.length() < 2 || texte2.length() < 2) {
            return SimilarityScore.ZERO;
        }

        List<String> liste1 = getBigrammes(texte1);
        List<String> liste2 = getBigrammes(texte2);

        List<String> liste2Copie = new ArrayList<>(liste2);
        int nombreCommuns = 0;

        for (String bigramme : liste1) {
            if (liste2Copie.contains(bigramme)) {
                nombreCommuns++;
                liste2Copie.remove(bigramme);
            }
        }

        double score = (2.0 * nombreCommuns) / (liste1.size() + liste2.size());

        return new SimilarityScore(score);
    }

    private static List<String> getBigrammes(String texte) {
        List<String> bigrammes = new ArrayList<>();

        for(int i = 0; i < texte.length() - 1; i++) {
            bigrammes.add(texte.substring(i, i + 2));
        }

        return bigrammes;
    }
}
