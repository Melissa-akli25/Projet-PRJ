package fr.miageconnect.backend.signalement.application;

public class PublicationSignalementInterditeException extends RuntimeException {

    public PublicationSignalementInterditeException(Long signalementId) {
        super("Seul l'auteur peut publier le signalement " + signalementId);
    }
}
