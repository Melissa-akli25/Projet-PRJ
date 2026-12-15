package fr.miageconnect.backend.signalement.suivi.domain;

/*
 * Usage de l'IA : tests écrits par l'IA (Claude) à partir des exemples et des critères de la fiche F10,
 * relus et validés par Hélios LOTT.
 */

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.EN_TRAITEMENT;
import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.PRIS_EN_CHARGE;
import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.REJETE;
import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.RESOLU;
import static fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi.SIGNALE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatutSuiviTest {

    /** Le tableau de la fiche F10, réécrit pour le vérifier. */
    private static final Map<StatutSuivi, Set<StatutSuivi>> AUTORISEES = Map.of(
            SIGNALE, Set.of(PRIS_EN_CHARGE, REJETE),
            PRIS_EN_CHARGE, Set.of(EN_TRAITEMENT, RESOLU, REJETE),
            EN_TRAITEMENT, Set.of(RESOLU, REJETE),
            RESOLU, Set.of(SIGNALE),
            REJETE, Set.of());

    @Test
    @DisplayName("Les 25 couples (depuis, vers) respectent le tableau de la fiche")
    void tableauDesTransitions() {
        for (StatutSuivi depuis : StatutSuivi.values()) {
            for (StatutSuivi vers : StatutSuivi.values()) {
                assertEquals(AUTORISEES.get(depuis).contains(vers), depuis.peutPasserA(vers), depuis + " -> " + vers);
            }
            assertFalse(depuis.peutPasserA(null));
        }
    }

    @Test
    @DisplayName("Motif exigé pour un rejet et une réouverture uniquement")
    void motifExige() {
        assertTrue(SIGNALE.exigeMotif(REJETE));
        assertTrue(EN_TRAITEMENT.exigeMotif(REJETE));
        assertTrue(RESOLU.exigeMotif(SIGNALE));
        assertFalse(SIGNALE.exigeMotif(PRIS_EN_CHARGE));
        assertFalse(PRIS_EN_CHARGE.exigeMotif(RESOLU));
    }

    @Test
    @DisplayName("passerA : transition interdite -> exception ; motif manquant -> exception ; sinon la cible")
    void passerA() {
        assertThrows(TransitionSuiviInterditeException.class, () -> SIGNALE.passerA(RESOLU, null));
        assertThrows(TransitionSuiviInterditeException.class, () -> REJETE.passerA(SIGNALE, new Motif("Une raison valable")));
        assertThrows(MotifObligatoireException.class, () -> SIGNALE.passerA(REJETE, null));
        assertThrows(MotifObligatoireException.class, () -> RESOLU.passerA(SIGNALE, null));
        assertEquals(PRIS_EN_CHARGE, SIGNALE.passerA(PRIS_EN_CHARGE, null));
        assertEquals(REJETE, SIGNALE.passerA(REJETE, new Motif("Doublon du signalement 4")));
    }

    @Test
    @DisplayName("Motif : 10 à 500 caractères après suppression des espaces ; vide -> pas de motif")
    void motif() {
        assertThrows(IllegalArgumentException.class, () -> new Motif("  court  "));
        assertThrows(IllegalArgumentException.class, () -> new Motif("x".repeat(501)));
        assertEquals("Doublon du signalement 4", new Motif("  Doublon du signalement 4 ").texte());
        assertEquals(null, Motif.depuis("   "));
    }
}
