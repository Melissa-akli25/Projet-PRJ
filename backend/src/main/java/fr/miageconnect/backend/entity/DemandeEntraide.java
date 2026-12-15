package fr.miageconnect.backend.entity;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F4, relu et adapté par Hélios LOTT.
 */

import fr.miageconnect.backend.domain.entraide.StatutDemande;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "demande_entraide")
public class DemandeEntraide {

    public static final int MIN_COMPETENCES = 1;
    public static final int MAX_COMPETENCES = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Etudiant auteur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "matiere_id", nullable = false)
    private Matiere matiere;

    @Column(nullable = false, length = 120)
    private String titre;

    @Column(nullable = false, length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutDemande statut;

    @ManyToMany
    @JoinTable(name = "demande_competence",
            joinColumns = @JoinColumn(name = "demande_id"),
            inverseJoinColumns = @JoinColumn(name = "competence_id"))
    private Set<Competence> competences = new LinkedHashSet<>();

    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_mise_a_jour", nullable = false)
    private LocalDateTime dateMiseAJour;

    protected DemandeEntraide() {
    }

    /** Une nouvelle demande est toujours OUVERTE. Les invariants de la fiche F5 sont vérifiés ici. */
    public DemandeEntraide(Etudiant auteur, Matiere matiere, String titre, String description,
                           Set<Competence> competences) {
        this.auteur = Objects.requireNonNull(auteur, "L'auteur est obligatoire.");
        this.matiere = Objects.requireNonNull(matiere, "La matière est obligatoire.");
        this.titre = verifierLongueur(titre, 5, 120, "Le titre");
        this.description = verifierLongueur(description, 20, 2000, "La description");
        if (competences == null || competences.size() < MIN_COMPETENCES || competences.size() > MAX_COMPETENCES) {
            throw new IllegalArgumentException("Une demande doit avoir entre "
                    + MIN_COMPETENCES + " et " + MAX_COMPETENCES + " compétences distinctes.");
        }
        this.competences = new LinkedHashSet<>(competences);
        this.statut = StatutDemande.OUVERTE;
    }

    private static String verifierLongueur(String valeur, int min, int max, String nom) {
        String nettoyee = valeur == null ? "" : valeur.strip();
        if (nettoyee.length() < min || nettoyee.length() > max) {
            throw new IllegalArgumentException(nom + " doit contenir entre " + min + " et " + max + " caractères.");
        }
        return nettoyee;
    }

    /** La règle des transitions est portée par le domaine (StatutDemande). */
    public void changerStatut(StatutDemande cible) {
        this.statut = this.statut.passerA(cible);
    }

    public boolean estAuteur(Long etudiantId) {
        return auteur.getId() != null && auteur.getId().equals(etudiantId);
    }

    @PrePersist
    void initialiserDates() {
        this.dateCreation = LocalDateTime.now();
        this.dateMiseAJour = this.dateCreation;
    }

    @PreUpdate
    void mettreAJourDate() {
        this.dateMiseAJour = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Etudiant getAuteur() {
        return auteur;
    }

    public Matiere getMatiere() {
        return matiere;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public StatutDemande getStatut() {
        return statut;
    }

    public Set<Competence> getCompetences() {
        return Collections.unmodifiableSet(competences);
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public LocalDateTime getDateMiseAJour() {
        return dateMiseAJour;
    }
}
