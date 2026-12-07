package fr.miageconnect.backend.signalement.application;

public class EtudiantIntrouvableException extends RuntimeException {

    public EtudiantIntrouvableException(Long etudiantId) {
        super("Aucun étudiant trouvé avec l'identifiant " + etudiantId);
    }
}
