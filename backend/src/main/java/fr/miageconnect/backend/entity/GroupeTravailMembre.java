package fr.miageconnect.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "groupe_travail_membre")
public class GroupeTravailMembre {

    @EmbeddedId
    private GroupeTravailMembreId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("groupeId")
    @JoinColumn(name = "groupe_id")
    private GroupeTravail groupe;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("etudiantId")
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;

    @Column(name = "score_compatibilite", precision = 5, scale = 2)
    private BigDecimal scoreCompatibilite;

    public GroupeTravailMembre() {
    }

    public GroupeTravailMembre(
            GroupeTravail groupe,
            Etudiant etudiant,
            BigDecimal scoreCompatibilite) {
        this.groupe = groupe;
        this.etudiant = etudiant;
        this.scoreCompatibilite = scoreCompatibilite;
        this.id = new GroupeTravailMembreId(
                groupe.getId(), etudiant.getId());
    }

    public GroupeTravailMembreId getId() {
        return id;
    }

    public GroupeTravail getGroupe() {
        return groupe;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public BigDecimal getScoreCompatibilite() {
        return scoreCompatibilite;
    }

    public void setScoreCompatibilite(BigDecimal scoreCompatibilite) {
        this.scoreCompatibilite = scoreCompatibilite;
    }
}