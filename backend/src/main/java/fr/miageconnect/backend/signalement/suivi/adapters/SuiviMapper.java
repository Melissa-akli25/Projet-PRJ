package fr.miageconnect.backend.signalement.suivi.adapters;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F7, relu par Hélios LOTT.
 */

import fr.miageconnect.backend.entity.SignalementHistorique;
import fr.miageconnect.backend.entity.SignalementSuivi;
import fr.miageconnect.backend.signalement.suivi.domain.ChangementStatut;
import fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi;
import fr.miageconnect.backend.signalement.suivi.domain.SuiviCourant;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;

/**
 * Passage entre les entités JPA (dates LocalDateTime, comme dans F7) et le domaine (Instant).
 * Les LocalDateTime de F7 sont produites par LocalDateTime.now(), donc dans le fuseau de la JVM :
 * on convertit avec ce même fuseau.
 */
public final class SuiviMapper {

    static final ZoneId FUSEAU = ZoneId.systemDefault();

    private SuiviMapper() {
    }

    public static Instant versInstant(LocalDateTime date) {
        return date.atZone(FUSEAU).toInstant();
    }

    public static LocalDateTime versDate(Instant instant) {
        return LocalDateTime.ofInstant(instant, FUSEAU);
    }

    public static SuiviCourant versDomaine(SignalementSuivi suivi) {
        return new SuiviCourant(suivi.getSignalementId(), suivi.getStatut(), versInstant(suivi.getDateDernierChangement()));
    }

    public static ChangementStatut versDomaine(SignalementHistorique entree) {
        return new ChangementStatut(entree.getId(), entree.getAncienStatut(), entree.getNouveauStatut(),
                versInstant(entree.getDateChangement()));
    }

    /** Dates limites de l'algorithme C (Instant) converties pour la requête candidatsStagnation. */
    public static LocalDateTime limite(Map<StatutSuivi, Instant> limites, StatutSuivi statut) {
        return versDate(limites.get(statut));
    }
}
