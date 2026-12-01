package fr.miageconnect.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "etudiant_competence")
public class EtudiantCompetence {

    @EmbeddedId
    private EtudiantCompetenceId id;

    @ManyToOne
    @MapsId("etudiantId")
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;

    @ManyToOne
    @MapsId("competenceId")
    @JoinColumn(name = "competence_id")
    private Competence competence;

    @Column(length = 30)
    private String niveau;

    public EtudiantCompetence() {
    }

    public EtudiantCompetenceId getId() {
        return id;
    }

    public void setId(EtudiantCompetenceId id) {
        this.id = id;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public Competence getCompetence() {
        return competence;
    }

    public void setCompetence(Competence competence) {
        this.competence = competence;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }
}