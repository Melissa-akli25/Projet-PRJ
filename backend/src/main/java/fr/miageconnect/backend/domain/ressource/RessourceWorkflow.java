package fr.miageconnect.backend.domain.ressource;

public final class RessourceWorkflow {

    private RessourceWorkflow() {
    }

    public static StatutRessource determinerStatutInitial(TypeOrigine typeOrigine, Long professeurValidateurId) {
        if (typeOrigine == null) {
            throw new RegleMetierException("Le type d'origine est obligatoire.");
        }
        if (typeOrigine != TypeOrigine.COURS_PROFESSEUR) {
            return StatutRessource.PUBLIEE;
        }
        if (professeurValidateurId == null) {
            throw new RegleMetierException("Un professeur validateur est obligatoire pour une ressource issue d'un cours.");
        }
        return StatutRessource.EN_ATTENTE_VALIDATION;
    }

    public static boolean accesApprouvesInitialement(TypeOrigine typeOrigine) {
        return typeOrigine != TypeOrigine.COURS_PROFESSEUR;
    }

    public static StatutRessource traiterValidation(StatutRessource statutActuel,
                                                    Long professeurValidateurId,
                                                    Long professeurId,
                                                    boolean acceptee) {
        if (professeurId == null || !professeurId.equals(professeurValidateurId)) {
            throw new AccesInterditException("Seul le professeur validateur désigné peut traiter cette ressource.");
        }
        if (statutActuel != StatutRessource.EN_ATTENTE_VALIDATION) {
            throw new RegleMetierException("Seule une ressource en attente de validation peut être traitée.");
        }
        return acceptee ? StatutRessource.PUBLIEE : StatutRessource.REFUSEE;
    }
}
