package fr.miageconnect.backend.equivalence.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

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

    public static SimilarityScore cosine(String contentA, String contentB, List<String> corpus) {
        if(contentA == null || contentB == null) {
            return SimilarityScore.ZERO;
        }
    
        List<String> tokensA = TextNormalizer.tokenize(contentA);
        List<String> tokensB = TextNormalizer.tokenize(contentB);
        if(tokensA.isEmpty() || tokensB.isEmpty()) {
            return SimilarityScore.ZERO;
        }
    
        List<String> documents = (corpus == null) ? List.of(contentA, contentB) : corpus;
    
        Map<String, Integer> df = new HashMap<>();
        for(String document : documents) {
            List<String> mots = TextNormalizer.tokenize(document);
            List<String> motsUniques = new ArrayList<>(new HashSet<>(mots));
        
            for(String mot : motsUniques) {
                if(df.containsKey(mot)) {
                    df.put(mot, df.get(mot) + 1);
                }else {
                    df.put(mot, 1);
                }
            }
        }
        int n = documents.size();
    
        Map<String, Double> vecteurA = vecteur(tokensA, df, n);
        Map<String, Double> vecteurB = vecteur(tokensB, df, n);
    
        double produitScalaire = 0.0;
        for(Map.Entry<String, Double> entree : vecteurA.entrySet()) {
            Double valeurB = vecteurB.get(entree.getKey());
            if(valeurB != null) {
                produitScalaire += entree.getValue() * valeurB;
            }
        }
    
        double normeA = norme(vecteurA);
        double normeB = norme(vecteurB);
        if(normeA == 0 || normeB == 0) {
            return SimilarityScore.ZERO;
        }
    
        return new SimilarityScore(Math.min(1.0, produitScalaire / (normeA * normeB)));
    }

    public static SimilarityScore combine(SimilarityScore contenu, SimilarityScore titre) {
        double score = 0.7 * contenu.value() + 0.3 * titre.value();
        return new SimilarityScore(Math.min(1.0, score));
    }
    
    private static Map<String, Double> vecteur(List<String> tokens, Map<String, Integer> df, int n) {
        Map<String, Double> vecteur = new HashMap<>();
    
        for (String mot : tokens) {
            if (vecteur.containsKey(mot)) {
                vecteur.put(mot, vecteur.get(mot) + 1.0);
            } else {
                vecteur.put(mot, 1.0);
            }
        }
    
        // Calcule poids TF-IDF de chaque mot
        for (Map.Entry<String, Double> entree : vecteur.entrySet()) {
            int frequenceDocument = df.getOrDefault(entree.getKey(), 0);
            double idf = Math.log((1.0 + n) / (1.0 + frequenceDocument)) + 1.0;
            entree.setValue(entree.getValue() * idf);
        }
    
        return vecteur;
    }
    
    private static double norme(Map<String, Double> vecteur) {
        double somme = 0.0;
        for (double valeur : vecteur.values()) {
            somme += valeur * valeur;
        }
        return Math.sqrt(somme);
    }
}
