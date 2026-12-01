package fr.miageconnect.backend.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class EtudiantMatiereId implements Serializable {

    @Column(name = "etudiant_id")
    private Long etudiantId;

    @Column(name = "matiere_id")
    private Long matiereId;

    public EtudiantMatiereId() {
    }

    public EtudiantMatiereId(Long etudiantId, Long matiereId) {
        this.etudiantId = etudiantId;
        this.matiereId = matiereId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EtudiantMatiereId)) return false;
        EtudiantMatiereId that = (EtudiantMatiereId) o;
        return Objects.equals(etudiantId, that.etudiantId)
                && Objects.equals(matiereId, that.matiereId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(etudiantId, matiereId);
    }
}