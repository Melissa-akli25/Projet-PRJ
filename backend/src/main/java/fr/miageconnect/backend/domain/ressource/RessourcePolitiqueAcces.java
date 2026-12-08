package fr.miageconnect.backend.domain.ressource;

import java.util.Set;

public final class RessourcePolitiqueAcces {

    private RessourcePolitiqueAcces() {
    }

    public static boolean peutConsulter(StatutRessource statut,
                                        Visibilite visibilite,
                                        Long auteurId,
                                        Long professeurValidateurId,
                                        Set<Long> etudiantsApprouves,
                                        Lecteur lecteur) {
        if (lecteur.estEtudiant(auteurId) || lecteur.estProfesseur(professeurValidateurId)) {
            return true;
        }
        if (statut != StatutRessource.PUBLIEE) {
            return false;
        }
        return switch (visibilite) {
            case PUBLIC -> true;
            case PRIVE -> false;
            case RESTREINT -> lecteur.estEtudiantParmi(etudiantsApprouves);
        };
    }
}
