package fr.miageconnect.backend.domain.ressource;

import java.util.Objects;
import java.util.Set;

public record Lecteur(TypeUtilisateur type, Long id) {

    public Lecteur {
        Objects.requireNonNull(type, "Le type du lecteur est obligatoire.");
        Objects.requireNonNull(id, "L'identifiant du lecteur est obligatoire.");
    }

    public static Lecteur etudiant(Long id) {
        return new Lecteur(TypeUtilisateur.ETUDIANT, id);
    }

    public static Lecteur professeur(Long id) {
        return new Lecteur(TypeUtilisateur.PROFESSEUR, id);
    }

    public boolean estEtudiant(Long etudiantId) {
        return type == TypeUtilisateur.ETUDIANT && id.equals(etudiantId);
    }

    public boolean estProfesseur(Long professeurId) {
        return type == TypeUtilisateur.PROFESSEUR && id.equals(professeurId);
    }

    public boolean estEtudiantParmi(Set<Long> etudiantIds) {
        return type == TypeUtilisateur.ETUDIANT && etudiantIds.contains(id);
    }
}
