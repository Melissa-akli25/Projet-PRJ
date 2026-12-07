package fr.miageconnect.backend.domain.entraide;

/*
 * Usage de l'IA : tests écrits par l'IA (Claude) à partir des propriétés et des scénarios T1/T2
 * définis par Hélios LOTT dans la fiche F5 ; relus et validés par Hélios LOTT.
 */

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LibelleCompetenceTest {

    @Test
    @DisplayName("Garde le libellé affiché et calcule sa forme normalisée")
    void construction() {
        LibelleCompetence libelle = new LibelleCompetence("  Modélisation SQL ");
        assertEquals("Modélisation SQL", libelle.affiche());
        assertEquals("modelisation sql", libelle.normalise());
    }

    @Test
    @DisplayName("« Java » et « JAVA » sont égaux et ont le même hashCode")
    void egaliteSurFormeNormalisee() {
        LibelleCompetence a = new LibelleCompetence("Java");
        LibelleCompetence b = new LibelleCompetence("JAVA");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, new LibelleCompetence("Python"));
    }

    @Test
    @DisplayName("Dans un Set, deux libellés équivalents ne comptent qu'une fois")
    void dedoublonnageDansUnSet() {
        assertEquals(1, Set.of(new LibelleCompetence("Java")).size());
        assertEquals(2, new java.util.HashSet<>(java.util.List.of(
                new LibelleCompetence("Java"), new LibelleCompetence(" java "), new LibelleCompetence("POO"))).size());
    }

    @Test
    @DisplayName("Un libellé vide, fait de ponctuation ou de plus de 150 caractères est refusé")
    void libellesInvalides() {
        assertThrows(IllegalArgumentException.class, () -> new LibelleCompetence("   "));
        assertThrows(IllegalArgumentException.class, () -> new LibelleCompetence("!!!"));
        assertThrows(IllegalArgumentException.class, () -> new LibelleCompetence("a".repeat(151)));
        assertEquals(150, new LibelleCompetence("a".repeat(150)).affiche().length());
    }
}
