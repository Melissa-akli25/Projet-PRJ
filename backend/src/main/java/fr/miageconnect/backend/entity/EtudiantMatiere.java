package fr.miageconnect.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "etudiant_matiere")
public class EtudiantMatiere {

    @EmbeddedId
    private EtudiantMatiereId id;

    @ManyToOne
    @MapsId("etudiantId")
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;

    @ManyToOne
    @MapsId("matiereId")
    @JoinColumn(name = "matiere_id")
    private Matiere matiere;

    @Column(length = 30)
    private String niveau;

    public EtudiantMatiere() {
    }

    public EtudiantMatiereId getId() {
        return id;
    }

    public void setId(EtudiantMatiereId id) {
        this.id = id;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public Matiere getMatiere() {
        return matiere;
    }

    public void setMatiere(Matiere matiere) {
        this.matiere = matiere;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }
}