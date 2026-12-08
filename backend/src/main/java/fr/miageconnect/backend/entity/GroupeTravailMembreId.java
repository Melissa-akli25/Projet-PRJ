package fr.miageconnect.backend.entity;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class GroupeTravailMembreId implements Serializable {

    private Long groupeId;
    private Long etudiantId;

    public GroupeTravailMembreId() {
    }

    public GroupeTravailMembreId(Long groupeId, Long etudiantId) {
        this.groupeId = groupeId;
        this.etudiantId = etudiantId;
    }

    public Long getGroupeId() {
        return groupeId;
    }

    public Long getEtudiantId() {
        return etudiantId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GroupeTravailMembreId)) return false;

        GroupeTravailMembreId that = (GroupeTravailMembreId) o;

        return Objects.equals(groupeId, that.groupeId)
                && Objects.equals(etudiantId, that.etudiantId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupeId, etudiantId);
    }
}