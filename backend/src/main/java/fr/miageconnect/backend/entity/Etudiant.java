package fr.miageconnect.backend.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "etudiant")
public class Etudiant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false, unique = true, length = 190)
    private String email;

    // Mot de passe haché pour l'authentification
    @Column(name = "password_hash", length = 255)
    private String passwordHash;

    @Column(columnDefinition = "TEXT")
    private String presentation;

    @Column(length = 100)
    private String ville;

    @Column(length = 100)
    private String region;

    @Column(name = "mode_travail", length = 30)
    private String modeTravail;

    @Column(name = "objectifs_matching", columnDefinition = "TEXT")
    private String objectifsMatching;

    @Column(nullable = false)
    private Boolean actif = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formation_id", nullable = false)
    private Formation formation;

    // Matières associées à l'étudiant
    @OneToMany(mappedBy = "etudiant")
    private List<EtudiantMatiere> matieres = new ArrayList<>();

    // Compétences associées à l'étudiant
    @OneToMany(mappedBy = "etudiant")
    private List<EtudiantCompetence> competences = new ArrayList<>();

    public Etudiant() {
    }

    public Long getId() {
        return id;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getPresentation() {
        return presentation;
    }

    public void setPresentation(String presentation) {
        this.presentation = presentation;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getModeTravail() {
        return modeTravail;
    }

    public void setModeTravail(String modeTravail) {
        this.modeTravail = modeTravail;
    }

    public String getObjectifsMatching() {
        return objectifsMatching;
    }

    public void setObjectifsMatching(String objectifsMatching) {
        this.objectifsMatching = objectifsMatching;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }

    public Formation getFormation() {
        return formation;
    }

    public void setFormation(Formation formation) {
        this.formation = formation;
    }

    public List<EtudiantMatiere> getMatieres() {
        return matieres;
    }

    public List<EtudiantCompetence> getCompetences() {
        return competences;
    }
}