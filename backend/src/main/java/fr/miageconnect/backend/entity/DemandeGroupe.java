package fr.miageconnect.backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "demande_groupe")
public class DemandeGroupe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expediteur_id", nullable = false)
    private Etudiant expediteur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinataire_id", nullable = false)
    private Etudiant destinataire;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matiere_id", nullable = false)
    private Matiere matiere;

    @Column(name = "score_compatibilite", precision = 5, scale = 2)
    private BigDecimal scoreCompatibilite;

    @Column(nullable = false, length = 30)
    private String statut = "EN_ATTENTE";

    @Column(name = "groupe_id")
    private Long groupeId;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public DemandeGroupe() {
    }

    public Long getId() {
        return id;
    }

    public Etudiant getExpediteur() {
        return expediteur;
    }

    public void setExpediteur(Etudiant expediteur) {
        this.expediteur = expediteur;
    }

    public Etudiant getDestinataire() {
        return destinataire;
    }

    public void setDestinataire(Etudiant destinataire) {
        this.destinataire = destinataire;
    }

    public Matiere getMatiere() {
        return matiere;
    }

    public void setMatiere(Matiere matiere) {
        this.matiere = matiere;
    }

    public BigDecimal getScoreCompatibilite() {
        return scoreCompatibilite;
    }

    public void setScoreCompatibilite(BigDecimal scoreCompatibilite) {
        this.scoreCompatibilite = scoreCompatibilite;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public Long getGroupeId() {
        return groupeId;
    }

    public void setGroupeId(Long groupeId) {
        this.groupeId = groupeId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}