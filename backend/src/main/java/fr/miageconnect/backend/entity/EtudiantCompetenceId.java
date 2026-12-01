package fr.miageconnect.backend.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class EtudiantCompetenceId implements Serializable {

    @Column(name = "etudiant_id")
    private Long etudiantId;

    @Column(name = "competence_id")
    private Long competenceId;

    public EtudiantCompetenceId() {
    }

    public EtudiantCompetenceId(Long etudiantId, Long competenceId) {
        this.etudiantId = etudiantId;
        this.competenceId = competenceId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EtudiantCompetenceId)) return false;
        EtudiantCompetenceId that = (EtudiantCompetenceId) o;
        return Objects.equals(etudiantId, that.etudiantId)
                && Objects.equals(competenceId, that.competenceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(etudiantId, competenceId);
    }
}