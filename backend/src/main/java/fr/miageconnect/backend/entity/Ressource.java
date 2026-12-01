package fr.miageconnect.backend.entity;

import fr.miageconnect.backend.domain.ressource.StatutRessource;
import fr.miageconnect.backend.domain.ressource.TypeOrigine;
import fr.miageconnect.backend.domain.ressource.Visibilite;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "ressource")
public class Ressource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 500)
    private String lien;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_origine", nullable = false, length = 30)
    private TypeOrigine typeOrigine;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutRessource statut;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Visibilite visibilite;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Etudiant auteur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professeur_validateur_id")
    private Professeur professeurValidateur;

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    protected Ressource() {
    }

    public Ressource(String titre, String description, String lien,
                     TypeOrigine typeOrigine, StatutRessource statut, Visibilite visibilite,
                     Etudiant auteur, Professeur professeurValidateur) {
        this.titre = titre;
        this.description = description;
        this.lien = lien;
        this.typeOrigine = typeOrigine;
        this.statut = statut;
        this.visibilite = visibilite;
        this.auteur = auteur;
        this.professeurValidateur = professeurValidateur;
    }

    @PrePersist
    void initialiserDateCreation() {
        this.dateCreation = LocalDateTime.now();
    }

    public void changerStatut(StatutRessource nouveauStatut) {
        this.statut = nouveauStatut;
    }

    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public String getLien() {
        return lien;
    }

    public TypeOrigine getTypeOrigine() {
        return typeOrigine;
    }

    public StatutRessource getStatut() {
        return statut;
    }

    public Visibilite getVisibilite() {
        return visibilite;
    }

    public Etudiant getAuteur() {
        return auteur;
    }

    public Professeur getProfesseurValidateur() {
        return professeurValidateur;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
}
