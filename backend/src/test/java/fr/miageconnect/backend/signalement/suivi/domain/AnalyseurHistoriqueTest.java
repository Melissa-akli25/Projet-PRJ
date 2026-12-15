package fr.miageconnect.backend.signalement.suivi.domain;

/*
 * Usage de l'IA : tests écrits par l'IA (Claude) à partir des exemples et des critères de la fiche F10,
 * adaptés au code de Hélios LOTT ; relus et validés par Hélios LOTT.
 */

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.EN_TRAITEMENT;
import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.PRIS_EN_CHARGE;
import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.REJETE;
import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.RESOLU;
import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.SIGNALE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalyseurHistoriqueTest {

    private final AnalyseurHistorique analyseur = new AnalyseurHistorique();

    private static Instant le(int jour, int heure) {
        return LocalDateTime.of(2026, 12, jour, heure, 0).toInstant(ZoneOffset.UTC);
    }

    private static ChangementStatut entree(long id, StatutSuivi ancien, StatutSuivi nouveau, Instant date) {
        return new ChangementStatut(id, ancien, nouveau, date);
    }

    /** L'exemple de la fiche : SIGNALE 01/12 9h, PRIS_EN_CHARGE 02/12 9h, EN_TRAITEMENT 03/12 15h, RESOLU 05/12 15h. */
    private static List<ChangementStatut> exempleFiche() {
        return List.of(
                entree(1, null, SIGNALE, le(1, 9)),
                entree(2, SIGNALE, PRIS_EN_CHARGE, le(2, 9)),
                entree(3, PRIS_EN_CHARGE, EN_TRAITEMENT, le(3, 15)),
                entree(4, EN_TRAITEMENT, RESOLU, le(5, 15)));
    }

    @Test
    @DisplayName("Exemple de la fiche : 24 h / 30 h / 48 h, prise en charge 24 h, résolution 102 h, 0 réouverture")
    void exempleDeLaFiche() {
        AnalyseHistorique r = analyseur.analyser(exempleFiche(), le(10, 0));
        assertEquals(RESOLU, r.statutCourant());
        assertEquals(Duration.ofHours(24), r.tempsParStatut().get(SIGNALE));
        assertEquals(Duration.ofHours(30), r.tempsParStatut().get(PRIS_EN_CHARGE));
        assertEquals(Duration.ofHours(48), r.tempsParStatut().get(EN_TRAITEMENT));
        assertEquals(Duration.ZERO, r.tempsParStatut().get(RESOLU), "un statut terminé ne compte pas jusqu'à maintenant");
        assertEquals(Duration.ZERO, r.tempsParStatut().get(REJETE));
        assertEquals(Duration.ofHours(24), r.delaiPriseEnCharge().orElseThrow());
        assertEquals(Duration.ofHours(102), r.delaiResolution().orElseThrow());
        assertEquals(0, r.nombreReouvertures());
    }

    @Test
    @DisplayName("PRIS_EN_CHARGE -> RESOLU (autorisé par la fiche) est accepté")
    void resolutionDepuisPriseEnCharge() {
        AnalyseHistorique r = analyseur.analyser(List.of(
                entree(1, null, SIGNALE, le(1, 9)),
                entree(2, SIGNALE, PRIS_EN_CHARGE, le(1, 12)),
                entree(3, PRIS_EN_CHARGE, RESOLU, le(2, 12))), le(9, 0));
        assertEquals(Duration.ofHours(27), r.delaiResolution().orElseThrow());
    }

    @Test
    @DisplayName("Signalement jamais pris en charge : SIGNALE compte jusqu'à maintenant, pas de délai")
    void jamaisPrisEnCharge() {
        AnalyseHistorique r = analyseur.analyser(List.of(entree(1, null, SIGNALE, le(1, 9))), le(3, 9));
        assertEquals(SIGNALE, r.statutCourant());
        assertEquals(Duration.ofHours(48), r.tempsParStatut().get(SIGNALE));
        assertTrue(r.delaiPriseEnCharge().isEmpty());
        assertTrue(r.delaiResolution().isEmpty());
    }

    @Test
    @DisplayName("Statut courant en cours : il compte jusqu'à maintenant")
    void statutEnCoursCompteJusquaMaintenant() {
        AnalyseHistorique r = analyseur.analyser(List.of(
                entree(1, null, SIGNALE, le(1, 9)),
                entree(2, SIGNALE, PRIS_EN_CHARGE, le(1, 21))), le(2, 21));
        assertEquals(Duration.ofHours(12), r.tempsParStatut().get(SIGNALE));
        assertEquals(Duration.ofHours(24), r.tempsParStatut().get(PRIS_EN_CHARGE));
        assertEquals(Duration.ofHours(12), r.delaiPriseEnCharge().orElseThrow());
    }

    @Test
    @DisplayName("Rejet direct : la prise en charge compte la 1re sortie de SIGNALE, même vers REJETE")
    void rejetDirect() {
        AnalyseHistorique r = analyseur.analyser(List.of(
                entree(1, null, SIGNALE, le(1, 9)),
                entree(2, SIGNALE, REJETE, le(1, 15))), le(9, 0));
        assertEquals(REJETE, r.statutCourant());
        assertEquals(Duration.ofHours(6), r.delaiPriseEnCharge().orElseThrow());
        assertTrue(r.delaiResolution().isEmpty());
        assertEquals(Duration.ZERO, r.tempsParStatut().get(REJETE));
    }

    @Test
    @DisplayName("Réouverture : comptée, et pas de délai de résolution tant que le signalement n'est pas re-résolu")
    void reouvertureSansNouvelleResolution() {
        List<ChangementStatut> h = new ArrayList<>(exempleFiche());
        h.add(entree(5, RESOLU, SIGNALE, le(6, 15)));
        AnalyseHistorique r = analyseur.analyser(h, le(7, 15));
        assertEquals(SIGNALE, r.statutCourant());
        assertEquals(1, r.nombreReouvertures());
        assertTrue(r.delaiResolution().isEmpty());
        assertEquals(Duration.ofHours(24), r.delaiPriseEnCharge().orElseThrow(), "c'est la PREMIÈRE sortie de SIGNALE qui compte");
        assertEquals(Duration.ofHours(48), r.tempsParStatut().get(SIGNALE), "24 h au début + 24 h depuis la réouverture");
        assertEquals(Duration.ofHours(24), r.tempsParStatut().get(RESOLU), "RESOLU a duré du 05/12 15h au 06/12 15h");
    }

    @Test
    @DisplayName("Réouverture puis nouvelle résolution : délai jusqu'au DERNIER passage à RESOLU")
    void reouverturePuisNouvelleResolution() {
        List<ChangementStatut> h = new ArrayList<>(exempleFiche());
        h.add(entree(5, RESOLU, SIGNALE, le(6, 15)));
        h.add(entree(6, SIGNALE, PRIS_EN_CHARGE, le(7, 15)));
        h.add(entree(7, PRIS_EN_CHARGE, RESOLU, le(8, 9)));
        AnalyseHistorique r = analyseur.analyser(h, le(20, 0));
        assertEquals(1, r.nombreReouvertures());
        assertEquals(Duration.between(le(1, 9), le(8, 9)), r.delaiResolution().orElseThrow());
        assertEquals(Duration.ofHours(24), r.delaiPriseEnCharge().orElseThrow(), "la 2e sortie de SIGNALE ne remplace pas la 1re");
    }

    @Test
    @DisplayName("Propriété : la somme des temps = de la 1re entrée à maintenant (ou au dernier changement si terminé)")
    void sommeDesTemps() {
        List<ChangementStatut> enCours = List.of(
                entree(1, null, SIGNALE, le(1, 9)),
                entree(2, SIGNALE, PRIS_EN_CHARGE, le(2, 10)),
                entree(3, PRIS_EN_CHARGE, EN_TRAITEMENT, le(4, 18)));
        Duration totalEnCours = analyseur.analyser(enCours, le(9, 7)).tempsParStatut().values().stream()
                .reduce(Duration.ZERO, Duration::plus);
        assertEquals(Duration.between(le(1, 9), le(9, 7)), totalEnCours);

        Duration totalTermine = analyseur.analyser(exempleFiche(), le(20, 0)).tempsParStatut().values().stream()
                .reduce(Duration.ZERO, Duration::plus);
        assertEquals(Duration.between(le(1, 9), le(5, 15)), totalTermine);
    }

    @Test
    @DisplayName("« maintenant » antérieur au dernier changement : toléré, le statut courant ne gagne pas de temps")
    void maintenantAvantDernierChangement() {
        AnalyseHistorique r = analyseur.analyser(List.of(
                entree(1, null, SIGNALE, le(1, 9)),
                entree(2, SIGNALE, PRIS_EN_CHARGE, le(2, 9))), le(1, 0));
        assertEquals(Duration.ZERO, r.tempsParStatut().get(PRIS_EN_CHARGE));
    }

    // ---------------------------------------------------------------- incohérences

    @Test
    @DisplayName("Historique vide : incohérent")
    void historiqueVide() {
        assertThrows(HistoriqueIncoherentException.class, () -> analyseur.analyser(List.of(), le(1, 9)));
    }

    @Test
    @DisplayName("1re entrée qui ne va pas de « vide » à SIGNALE : incohérent, à la position 0")
    void premiereEntreeInvalide() {
        HistoriqueIncoherentException e = assertThrows(HistoriqueIncoherentException.class, () -> analyseur.analyser(
                List.of(entree(1, SIGNALE, PRIS_EN_CHARGE, le(1, 9))), le(2, 9)));
        assertEquals(0, e.position());
        assertThrows(HistoriqueIncoherentException.class, () -> analyseur.analyser(
                List.of(entree(1, null, PRIS_EN_CHARGE, le(1, 9))), le(2, 9)));
    }

    @Test
    @DisplayName("Chaîne cassée : l'ancien statut n'est pas le nouveau statut précédent (position 1)")
    void chaineCassee() {
        HistoriqueIncoherentException e = assertThrows(HistoriqueIncoherentException.class, () -> analyseur.analyser(List.of(
                entree(1, null, SIGNALE, le(1, 9)),
                entree(2, PRIS_EN_CHARGE, EN_TRAITEMENT, le(2, 9))), le(3, 9)));
        assertEquals(1, e.position());
    }

    @Test
    @DisplayName("Transition interdite dans le journal (SIGNALE -> RESOLU) : incohérent")
    void transitionInterditeDansLeJournal() {
        assertThrows(HistoriqueIncoherentException.class, () -> analyseur.analyser(List.of(
                entree(1, null, SIGNALE, le(1, 9)),
                entree(2, SIGNALE, RESOLU, le(2, 9))), le(3, 9)));
    }

    @Test
    @DisplayName("Date qui recule : incohérent ; deux dates égales sont acceptées")
    void dateQuiRecule() {
        assertThrows(HistoriqueIncoherentException.class, () -> analyseur.analyser(List.of(
                entree(1, null, SIGNALE, le(2, 9)),
                entree(2, SIGNALE, PRIS_EN_CHARGE, le(1, 9))), le(3, 9)));
        AnalyseHistorique r = analyseur.analyser(List.of(
                entree(1, null, SIGNALE, le(2, 9)),
                entree(2, SIGNALE, PRIS_EN_CHARGE, le(2, 9))), le(3, 9));
        assertEquals(Duration.ZERO, r.delaiPriseEnCharge().orElseThrow());
    }
}
