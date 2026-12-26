package fr.miageconnect.backend.domain.entraide;

/*
 * Usage de l'IA : tests écrits par l'IA (Claude) à partir des propriétés et des scénarios T1/T2
 * définis par Hélios LOTT dans la fiche F5 ; relus et validés par Hélios LOTT.
 */

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NormalisateurCompetenceTest {

    @Test
    @DisplayName("Casse et espaces : « ␣␣JAVA␣ » devient « java »")
    void supprimeEspacesEtMajuscules() {
        assertEquals("java", NormalisateurCompetence.normaliser("  JAVA "));
    }

    @Test
    @DisplayName("Accents et tirets : « Modélisation-SQL » devient « modelisation sql »")
    void retireAccentsEtPonctuation() {
        assertEquals("modelisation sql", NormalisateurCompetence.normaliser("Modélisation-SQL"));
        assertEquals("electronique", NormalisateurCompetence.normaliser("Électronique!"));
    }

    @Test
    @DisplayName("Les caractères + et # sont conservés (C++, C#)")
    void conservePlusEtDiese() {
        assertEquals("c++", NormalisateurCompetence.normaliser("C++"));
        assertEquals("c#", NormalisateurCompetence.normaliser("C#"));
    }

    @Test
    @DisplayName("Les espaces multiples sont réduits à un seul")
    void reduitEspacesMultiples() {
        assertEquals("gestion de projet", NormalisateurCompetence.normaliser("Gestion   de,  projet !"));
    }

    @Test
    @DisplayName("Un texte sans lettre ni chiffre devient vide")
    void ponctuationSeuleDevientVide() {
        assertEquals("", NormalisateurCompetence.normaliser("  !!! ... "));
    }

    @Test
    @DisplayName("Propriété : la normalisation est idempotente")
    void normalisationIdempotente() {
        for (String texte : List.of("  JAVA ", "Modélisation-SQL", "C++", "Programmation orientée objet", "", "Ça marche ?")) {
            String une = NormalisateurCompetence.normaliser(texte);
            assertEquals(une, NormalisateurCompetence.normaliser(une), "pour « " + texte + " »");
        }
    }

    @Test
    @DisplayName("Un texte null est refusé")
    void texteNullRefuse() {
        assertThrows(NullPointerException.class, () -> NormalisateurCompetence.normaliser(null));
    }
}
