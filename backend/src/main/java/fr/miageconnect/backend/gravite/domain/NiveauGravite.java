package fr.miageconnect.backend.gravite.domain;

public enum NiveauGravite {
	FAIBLE, MODERE, ELEVE, CRITIQUE;

	public static NiveauGravite depuisScore(int score) {
		if (score < 0 || score > 100) {
			throw new IllegalArgumentException("Le score doit être compris entre 0 et 100");
		}
		if (score >= 75) {
			return CRITIQUE;
		}
		if (score >= 50) {
			return ELEVE;
		}
		if (score >= 25) {
			return MODERE;
		}
		return FAIBLE;
	}
}