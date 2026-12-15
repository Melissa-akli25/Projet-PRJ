package fr.miageconnect.backend.entity;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F7, relu par Hélios LOTT.
 */

import fr.miageconnect.backend.signalement.suivi.domain.Motif;
import fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi;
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
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Une ligne du journal des changements (table signalement_historique).
 * {@code @Immutable} : Hibernate n'envoie jamais d'UPDATE pour cette entité, et la classe n'a pas de setter.
 */
@Entity
@Immutable
@Table(name = "signalement_historique")
public class SignalementHistorique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "signalement_id", nullable = false, updatable = false)
    private Signalement signalement;

    @Enumerated(EnumType.STRING)
    @Column(name = "ancien_statut", length = 20, updatable = false)
    private StatutSuivi ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(name = "nouveau_statut", nullable = false, length = 20, updatable = false)
    private StatutSuivi nouveauStatut;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "acteur_etudiant_id", nullable = false, updatable = false)
    private Etudiant acteur;

    @Column(name = "motif", length = 500, updatable = false)
    private String motif;

    @Column(name = "date_changement", nullable = false, updatable = false)
    private LocalDateTime dateChangement;

    protected SignalementHistorique() {
    }

    SignalementHistorique(Signalement signalement, StatutSuivi ancienStatut, StatutSuivi nouveauStatut,
                          Etudiant acteur, Motif motif, LocalDateTime dateChangement) {
        this.signalement = Objects.requireNonNull(signalement, "Le signalement est obligatoire.");
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = Objects.requireNonNull(nouveauStatut, "Le nouveau statut est obligatoire.");
        this.acteur = Objects.requireNonNull(acteur, "L'acteur est obligatoire.");
        this.motif = motif == null ? null : motif.texte();
        this.dateChangement = Objects.requireNonNull(dateChangement, "La date est obligatoire.");
    }

    /** Première entrée du journal : de « vide » à SIGNALE, attribuée à l'auteur, à la date de publication. */
    public static SignalementHistorique premiereEntree(Signalement signalement, Etudiant auteur, LocalDateTime date) {
        return new SignalementHistorique(signalement, null, StatutSuivi.SIGNALE, auteur, null, date);
    }

    public Long getId() {
        return id;
    }

    public Signalement getSignalement() {
        return signalement;
    }

    public StatutSuivi getAncienStatut() {
        return ancienStatut;
    }

    public StatutSuivi getNouveauStatut() {
        return nouveauStatut;
    }

    public Etudiant getActeur() {
        return acteur;
    }

    public String getMotif() {
        return motif;
    }

    public LocalDateTime getDateChangement() {
        return dateChangement;
    }
}
