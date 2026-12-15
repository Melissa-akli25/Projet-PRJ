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
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.Objects;

/** Statut de traitement courant d'un signalement publié (table signalement_suivi). */
@Entity
@Table(name = "signalement_suivi")
public class SignalementSuivi {

    @Id
    @Column(name = "signalement_id")
    private Long signalementId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "signalement_id")
    private Signalement signalement;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private StatutSuivi statut;

    @Column(name = "date_dernier_changement", nullable = false)
    private LocalDateTime dateDernierChangement;

    protected SignalementSuivi() {
    }

    private SignalementSuivi(Signalement signalement, LocalDateTime dateDebut) {
        this.signalement = Objects.requireNonNull(signalement, "Le signalement est obligatoire.");
        this.statut = StatutSuivi.SIGNALE;
        this.dateDernierChangement = Objects.requireNonNull(dateDebut, "La date de début est obligatoire.");
    }

    /**
     * Démarre le suivi d'un signalement publié, au statut SIGNALE.
     * La première entrée de l'historique est créée par {@link SignalementHistorique#premiereEntree}.
     */
    public static SignalementSuivi demarrer(Signalement signalement, LocalDateTime dateDebut) {
        return new SignalementSuivi(signalement, dateDebut);
    }

    /**
     * Applique un changement de statut (règles de l'algorithme A) et renvoie la ligne d'historique
     * à enregistrer. La date ne peut pas reculer : si l'horloge est en retard sur le dernier
     * changement, on garde la date du dernier changement, pour que le journal reste cohérent (algorithme B).
     */
    public SignalementHistorique changerStatut(StatutSuivi cible, Motif motif, Etudiant acteur, LocalDateTime date) {
        StatutSuivi ancien = statut;
        statut = ancien.passerA(cible, motif);
        dateDernierChangement = date.isBefore(dateDernierChangement) ? dateDernierChangement : date;
        return new SignalementHistorique(signalement, ancien, cible, acteur, motif, dateDernierChangement);
    }

    public Long getSignalementId() {
        return signalementId;
    }

    public Signalement getSignalement() {
        return signalement;
    }

    public StatutSuivi getStatut() {
        return statut;
    }

    public LocalDateTime getDateDernierChangement() {
        return dateDernierChangement;
    }
}
