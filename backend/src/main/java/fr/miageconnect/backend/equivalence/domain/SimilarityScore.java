package fr.miageconnect.backend.equivalence.domain;

public record SimilarityScore(double value) {
    public static final SimilarityScore ZERO = new SimilarityScore(0.0);
    public static final SimilarityScore ONE = new SimilarityScore(1.0);

    public SimilarityScore {
        if(Double.isNaN(value) || value < 0 || value > 1) {
            throw new IllegalArgumentException("Le score doit être compris entre 0 et 1");
        }
    }


}