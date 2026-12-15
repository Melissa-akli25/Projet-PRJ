package fr.miageconnect.backend.dto;

public class MatchingResponse {

    private Long id;
    private String nom;
    private String prenom;
    private String presentation;

    private String formation;
    private String niveau;
    private String universite;
    private String ville;

    private double score;

    public MatchingResponse(
            Long id,
            String nom,
            String prenom,
            String presentation,
            String formation,
            String niveau,
            String universite,
            String ville,
            double score) {

        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.presentation = presentation;
        this.formation = formation;
        this.niveau = niveau;
        this.universite = universite;
        this.ville = ville;
        this.score = score;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getPresentation() { return presentation; }
    public String getFormation() { return formation; }
    public String getNiveau() { return niveau; }
    public String getUniversite() { return universite; }
    public String getVille() { return ville; }
    public double getScore() { return score; }
}