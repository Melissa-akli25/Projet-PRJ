package fr.miageconnect.backend.dto;

import fr.miageconnect.backend.entity.DemandeGroupe;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DemandeGroupeResponse {

    private Long id;
    private Long expediteurId;
    private String expediteurNom;
    private String expediteurPrenom;
    private Long destinataireId;
    private String destinataireNom;
    private String destinatairePrenom;
    private Long matiereId;
    private String matiereNom;
    private BigDecimal scoreCompatibilite;
    private String statut;
    private LocalDateTime createdAt;

    public DemandeGroupeResponse(DemandeGroupe demande) {
        this.id = demande.getId();

        this.expediteurId = demande.getExpediteur().getId();
        this.expediteurNom = demande.getExpediteur().getNom();
        this.expediteurPrenom = demande.getExpediteur().getPrenom();

        this.destinataireId = demande.getDestinataire().getId();
        this.destinataireNom = demande.getDestinataire().getNom();
        this.destinatairePrenom = demande.getDestinataire().getPrenom();

        this.matiereId = demande.getMatiere().getId();
        this.matiereNom = demande.getMatiere().getNom();

        this.scoreCompatibilite = demande.getScoreCompatibilite();
        this.statut = demande.getStatut();
        this.createdAt = demande.getCreatedAt();
    }

    public Long getId() { return id; }
    public Long getExpediteurId() { return expediteurId; }
    public String getExpediteurNom() { return expediteurNom; }
    public String getExpediteurPrenom() { return expediteurPrenom; }
    public Long getDestinataireId() { return destinataireId; }
    public String getDestinataireNom() { return destinataireNom; }
    public String getDestinatairePrenom() { return destinatairePrenom; }
    public Long getMatiereId() { return matiereId; }
    public String getMatiereNom() { return matiereNom; }
    public BigDecimal getScoreCompatibilite() { return scoreCompatibilite; }
    public String getStatut() { return statut; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}