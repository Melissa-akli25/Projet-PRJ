package fr.miageconnect.backend.signalement.suivi.domain;

/*
 * Usage de l'IA : tests écrits par l'IA (Claude) à partir des exemples et des critères de la fiche F10,
 * adaptés au code de Hélios LOTT ; relus et validés par Hélios LOTT.
 */

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.EN_TRAITEMENT;
import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.PRIS_EN_CHARGE;
import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.REJETE;
import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.RESOLU;
import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.SIGNALE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DetecteurStagnationTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-14T12:00:00Z");
    private final DetecteurStagnation detecteur = new DetecteurStagnation();

    private static SuiviCourant suivi(long id, StatutSuivi statut, long joursSansChangement) {
        return new SuiviCourant(id, statut, MAINTENANT.minus(Duration.ofDays(joursSansChangement)));
    }

    private static List<Long> ids(List<Stagnation> resultats) {
        return resultats.stream().map(Stagnation::signalementId).toList();
    }

    @Test
    @DisplayName("Exemple de la fiche : S1 (r = 2,0) puis S2 (r = 1,2) ; S3 (r = 0,8) ne stagne pas")
    void exempleDeLaFiche() {
        List<Stagnation> res = detecteur.detecter(List.of(
                suivi(3, PRIS_EN_CHARGE, 4),
                suivi(2, EN_TRAITEMENT, 12),
                suivi(1, SIGNALE, 6)), MAINTENANT);
        assertEquals(List.of(1L, 2L), ids(res));
        assertEquals(2.0, res.get(0).retardRelatif(), 1e-9);
        assertEquals(1.2, res.get(1).retardRelatif(), 1e-9);
        assertEquals(Duration.ofDays(6), res.get(0).anciennete());
        assertEquals(Duration.ofDays(3), res.get(0).seuil());
    }

    @Test
    @DisplayName("Un retard relatif exactement égal à 1 est retenu ; juste en dessous, non")
    void seuilInclusif() {
        List<Stagnation> res = detecteur.detecter(List.of(
                suivi(1, SIGNALE, 3),
                new SuiviCourant(2, SIGNALE, MAINTENANT.minus(Duration.ofDays(3)).plus(Duration.ofMinutes(1)))),
                MAINTENANT);
        assertEquals(List.of(1L), ids(res));
    }

    @Test
    @DisplayName("RESOLU et REJETE ne sont jamais en stagnation, même très anciens")
    void statutsTerminesIgnores() {
        assertTrue(detecteur.detecter(List.of(suivi(1, RESOLU, 400), suivi(2, REJETE, 400)), MAINTENANT).isEmpty());
    }

    @Test
    @DisplayName("Tri : retard relatif décroissant, puis ancienneté décroissante, puis identifiant croissant")
    void ordreDeTri() {
        List<Stagnation> res = detecteur.detecter(List.of(
                suivi(7, SIGNALE, 6),          // r = 2,0 ; 6 jours ; id 7 -> après 5
                suivi(4, EN_TRAITEMENT, 20),   // r = 2,0 ; 20 jours -> avant 5 et 7
                suivi(9, SIGNALE, 9),          // r = 3,0 -> premier
                suivi(5, SIGNALE, 6),          // r = 2,0 ; 6 jours
                suivi(8, PRIS_EN_CHARGE, 5)),  // r = 1,0 -> dernier
                MAINTENANT);
        assertEquals(List.of(9L, 4L, 5L, 7L, 8L), ids(res));
    }

    @Test
    @DisplayName("Aucun candidat : liste vide")
    void aucunCandidat() {
        assertTrue(detecteur.detecter(List.of(), MAINTENANT).isEmpty());
    }

    @Test
    @DisplayName("Seuils manquants ou non positifs : refusés à la construction")
    void seuilsInvalides() {
        assertThrows(IllegalArgumentException.class, () -> new DetecteurStagnation(
                Map.of(SIGNALE, Duration.ofDays(3), PRIS_EN_CHARGE, Duration.ofDays(5))));
        assertThrows(IllegalArgumentException.class, () -> new DetecteurStagnation(
                Map.of(SIGNALE, Duration.ZERO, PRIS_EN_CHARGE, Duration.ofDays(5), EN_TRAITEMENT, Duration.ofDays(10))));
    }

    @Test
    @DisplayName("Seuils personnalisés et dates limites pour la requête SQL")
    void seuilsPersonnalisesEtDatesLimites() {
        DetecteurStagnation unJour = new DetecteurStagnation(Map.of(SIGNALE, Duration.ofDays(1),
                PRIS_EN_CHARGE, Duration.ofDays(1), EN_TRAITEMENT, Duration.ofDays(1)));
        assertEquals(List.of(1L), ids(unJour.detecter(List.of(suivi(1, EN_TRAITEMENT, 2)), MAINTENANT)));

        Map<StatutSuivi, Instant> limites = detecteur.datesLimites(MAINTENANT);
        assertEquals(MAINTENANT.minus(Duration.ofDays(3)), limites.get(SIGNALE));
        assertEquals(MAINTENANT.minus(Duration.ofDays(10)), limites.get(EN_TRAITEMENT));
        assertTrue(!limites.containsKey(RESOLU) && !limites.containsKey(REJETE));
    }
}
