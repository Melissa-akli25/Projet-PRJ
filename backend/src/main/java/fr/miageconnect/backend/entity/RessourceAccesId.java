package fr.miageconnect.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class RessourceAccesId implements Serializable {

    @Column(name = "ressource_id")
    private Long ressourceId;

    @Column(name = "etudiant_id")
    private Long etudiantId;

    public RessourceAccesId() {
    }

    public RessourceAccesId(Long ressourceId, Long etudiantId) {
        this.ressourceId = ressourceId;
        this.etudiantId = etudiantId;
    }

    public Long getRessourceId() {
        return ressourceId;
    }

    public Long getEtudiantId() {
        return etudiantId;
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof RessourceAccesId that)) {
            return false;
        }
        return Objects.equals(ressourceId, that.ressourceId)
                && Objects.equals(etudiantId, that.etudiantId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ressourceId, etudiantId);
    }
}
