package fr.miageconnect.backend.matching;

import fr.miageconnect.backend.entity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MatchingAlgorithmTest {

    private final MatchingAlgorithm algorithm = new MatchingAlgorithm();

    private Etudiant creerEtudiant(
            String formation,
            String niveau,
            Long[] matieres,
            Long[] competences) {

        Etudiant etudiant = new Etudiant();

        if (formation != null) {
            Formation f = mock(Formation.class);
            when(f.getNom()).thenReturn(formation);
            when(f.getNiveau()).thenReturn(niveau);
            etudiant.setFormation(f);
        }

        for (Long id : matieres) {
            Matiere matiere = mock(Matiere.class);
            when(matiere.getId()).thenReturn(id);

            EtudiantMatiere relation = mock(EtudiantMatiere.class);
            when(relation.getMatiere()).thenReturn(matiere);

            etudiant.getMatieres().add(relation);
        }

        for (Long id : competences) {
            Competence competence = mock(Competence.class);
            when(competence.getId()).thenReturn(id);

            EtudiantCompetence relation =
                    mock(EtudiantCompetence.class);

            when(relation.getCompetence()).thenReturn(competence);

            etudiant.getCompetences().add(relation);
        }

        return etudiant;
    }

    @Test
    void deuxProfilsIdentiquesDoiventAvoirUnScoreDe100() {

        Etudiant e1 = creerEtudiant(
                "MIAGE", "Master 1",
                new Long[]{1L, 2L},
                new Long[]{1L, 2L});

        Etudiant e2 = creerEtudiant(
                "MIAGE", "Master 1",
                new Long[]{1L, 2L},
                new Long[]{1L, 2L});

        assertEquals(1.0, algorithm.calculerScore(e1, e2), 0.001);
    }

    @Test
    void formationsIdentiquesDoiventAmeliorerLeScore() {

        Etudiant e1 = creerEtudiant(
                "MIAGE", "Master 1",
                new Long[]{},
                new Long[]{});

        Etudiant e2 = creerEtudiant(
                "MIAGE", "Master 1",
                new Long[]{},
                new Long[]{});

        assertEquals(1.0, algorithm.calculerScore(e1, e2), 0.001);
    }

    @Test
    void profilsSansSimilariteDoiventAvoirUnScoreNul() {

        Etudiant e1 = creerEtudiant(
                "MIAGE", "Master 1",
                new Long[]{1L},
                new Long[]{1L});

        Etudiant e2 = creerEtudiant(
                "Informatique", "Licence 3",
                new Long[]{2L},
                new Long[]{2L});

        assertEquals(0.0, algorithm.calculerScore(e1, e2), 0.001);
    }

    @Test
    void matieresCommunesDoiventEtrePrisesEnCompte() {

        Etudiant e1 = creerEtudiant(
                null, null,
                new Long[]{1L, 2L},
                new Long[]{});

        Etudiant e2 = creerEtudiant(
                null, null,
                new Long[]{2L, 3L},
                new Long[]{});

        assertEquals(1.0 / 3.0,
                algorithm.calculerScore(e1, e2), 0.001);
    }

    @Test
    void profilsVidesDoiventAvoirUnScoreNul() {

        Etudiant e1 = creerEtudiant(
                null, null, new Long[]{}, new Long[]{});

        Etudiant e2 = creerEtudiant(
                null, null, new Long[]{}, new Long[]{});

        assertEquals(0.0, algorithm.calculerScore(e1, e2), 0.001);
    }
}