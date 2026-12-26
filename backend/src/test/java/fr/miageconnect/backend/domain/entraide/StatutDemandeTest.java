package fr.miageconnect.backend.domain.entraide;

/*
 * Usage de l'IA : tests écrits par l'IA (Claude) à partir des propriétés et des scénarios T1/T2
 * définis par Hélios LOTT dans la fiche F5 ; relus et validés par Hélios LOTT.
 */

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static fr.miageconnect.backend.domain.entraide.StatutDemande.EN_COURS;
import static fr.miageconnect.backend.domain.entraide.StatutDemande.FERMEE;
import static fr.miageconnect.backend.domain.entraide.StatutDemande.OUVERTE;
import static fr.miageconnect.backend.domain.entraide.StatutDemande.RESOLUE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StatutDemandeTest {

    /** Le tableau des transitions de la fiche F5, écrit une seconde fois pour le vérifier. */
    private static final Map<StatutDemande, Set<StatutDemande>> AUTORISEES = Map.of(
            OUVERTE, Set.of(EN_COURS, FERMEE),
            EN_COURS, Set.of(OUVERTE, RESOLUE, FERMEE),
            RESOLUE, Set.of(),
            FERMEE, Set.of());

    @Test
    @DisplayName("Les 16 couples (depuis, vers) respectent le tableau des transitions")
    void tableauDesTransitions() {
        for (StatutDemande depuis : StatutDemande.values()) {
            for (StatutDemande vers : StatutDemande.values()) {
                assertEquals(AUTORISEES.get(depuis).contains(vers), depuis.peutPasserA(vers),
                        depuis + " -> " + vers);
            }
        }
    }

    @Test
    @DisplayName("passerA renvoie la cible quand la transition est autorisée")
    void transitionAutorisee() {
        assertEquals(EN_COURS, OUVERTE.passerA(EN_COURS));
        assertEquals(RESOLUE, EN_COURS.passerA(RESOLUE));
        assertEquals(OUVERTE, EN_COURS.passerA(OUVERTE));
    }

    @Test
    @DisplayName("Une demande RESOLUE ou FERMEE ne change plus de statut")
    void etatsFinaux() {
        for (StatutDemande vers : StatutDemande.values()) {
            assertThrows(TransitionStatutInterditeException.class, () -> RESOLUE.passerA(vers));
            assertThrows(TransitionStatutInterditeException.class, () -> FERMEE.passerA(vers));
        }
    }

    @Test
    @DisplayName("OUVERTE -> RESOLUE est interdit (il faut passer par EN_COURS)")
    void ouverteVersResolueInterdit() {
        assertThrows(TransitionStatutInterditeException.class, () -> OUVERTE.passerA(RESOLUE));
    }

    @Test
    @DisplayName("Une cible null est refusée")
    void cibleNullRefusee() {
        assertThrows(NullPointerException.class, () -> OUVERTE.passerA(null));
    }
}
