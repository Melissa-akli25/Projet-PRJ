package fr.miageconnect.backend.gravite.application;

public class UniversiteIntrouvableException extends RuntimeException {

	public UniversiteIntrouvableException(long universiteId) {
		super("Université introuvable : " + universiteId);
	}
}