package fr.miageconnect.backend.signalement.suivi.domain;

/*
 * Usage de l'IA : algorithme écrit par Hélios LOTT ; relecture et corrections signalées par l'IA (Claude).
 */

import java.time.Duration;
import java.time.Instant;
import java.util.*;

/**
 * Algorithme C : détection des signalements en stagnation.
 * Un signalement non terminé stagne si r = ancienneté / seuil(statut) >= 1.
 */
public class DetecteurStagnation {

    public static final Map<StatutSuivi, Duration> SEUILS_PAR_DEFAUT = Map.of(
            StatutSuivi.SIGNALE,        Duration.ofDays(3),
            StatutSuivi.PRIS_EN_CHARGE, Duration.ofDays(5),
            StatutSuivi.EN_TRAITEMENT,  Duration.ofDays(10));

    /** Tri : r décroissant, puis ancienneté décroissante, puis identifiant croissant. */
    public static final Comparator<Stagnation> ORDRE =
            Comparator.comparingDouble(Stagnation::retardRelatif).reversed()
                      .thenComparing(Stagnation::anciennete, Comparator.reverseOrder())
                      .thenComparingLong(Stagnation::signalementId);

    private final Map<StatutSuivi, Duration> seuils;

    public DetecteurStagnation() { this(SEUILS_PAR_DEFAUT); }

    public DetecteurStagnation(Map<StatutSuivi, Duration> seuils) {
        // Correction proposée par l'IA : un seuil manquant ferait ignorer un statut en silence,
        // et un seuil nul provoquerait une division par zéro dans le calcul de r.
        for (StatutSuivi statut : StatutSuivi.values()) {
            Duration seuil = seuils.get(statut);
            if (!statut.estTermine() && (seuil == null || seuil.isZero() || seuil.isNegative())) {
                throw new IllegalArgumentException("Seuil manquant ou non positif pour " + statut + ".");
            }
        }
        this.seuils = new EnumMap<>(StatutSuivi.class);
        this.seuils.putAll(seuils);
    }

    /** Seuil du statut, vide pour RESOLU et REJETE (jamais en stagnation). */
    public Optional<Duration> seuil(StatutSuivi statut) {
        return statut.estTermine() ? Optional.empty() : Optional.ofNullable(seuils.get(statut));
    }

    /**
     * Date limite à passer à la requête SQL pour un statut : un candidat a
     * date_dernier_changement <= maintenant - seuil. Utilisée avec l'index (statut, date_dernier_changement).
     */
    public Map<StatutSuivi, Instant> datesLimites(Instant maintenant) {
        Map<StatutSuivi, Instant> limites = new EnumMap<>(StatutSuivi.class);
        seuils.forEach((statut, s) -> { if (!statut.estTermine()) limites.put(statut, maintenant.minus(s)); });
        return limites;
    }

    /**
     * Filtre et trie les candidats. Les candidats viennent normalement de la requête indexée,
     * mais le filtre est refait ici pour que le domaine reste juste quelle que soit la source.
     * Temps O(s log s) pour s candidats.
     */
    public List<Stagnation> detecter(Collection<SuiviCourant> candidats, Instant maintenant) {
        List<Stagnation> resultat = new ArrayList<>();
        for (SuiviCourant c : candidats) {
            Optional<Duration> seuil = seuil(c.statut());
            if (seuil.isEmpty()) continue;                                   // RESOLU / REJETE

            Duration anciennete = Duration.between(c.dateDernierChangement(), maintenant);
            double r = (double) anciennete.toMillis() / seuil.get().toMillis();
            if (r >= 1.0)
                resultat.add(new Stagnation(c.signalementId(), c.statut(), anciennete, seuil.get(), r));
        }
        resultat.sort(ORDRE);
        return resultat;
    }
}
