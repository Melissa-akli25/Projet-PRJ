package fr.miageconnect.backend.matching;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.EtudiantMatiere;
import fr.miageconnect.backend.entity.EtudiantCompetence;

import java.util.HashSet;
import java.util.Set;

public class MatchingAlgorithm {

    private static final double POIDS_FORMATION = 0.30;
    private static final double POIDS_MATIERE = 0.40;
    private static final double POIDS_COMPETENCE = 0.30;

    public double calculerScore(Etudiant demandeur, Etudiant candidat) {

        double score = 0.0;
        double poidsTotal = 0.0;

        // Comparaison des formations
        if (demandeur.getFormation() != null
                && candidat.getFormation() != null) {

            score += comparerFormation(demandeur, candidat)
                    * POIDS_FORMATION;

            poidsTotal += POIDS_FORMATION;
        }

        // Comparaison des matières
        Set<Long> matieres1 = extraireMatieres(demandeur);
        Set<Long> matieres2 = extraireMatieres(candidat);

        if (!matieres1.isEmpty() && !matieres2.isEmpty()) {

            score += calculerSimilarite(matieres1, matieres2)
                    * POIDS_MATIERE;

            poidsTotal += POIDS_MATIERE;
        }

        // Comparaison des compétences
        Set<Long> competences1 = extraireCompetences(demandeur);
        Set<Long> competences2 = extraireCompetences(candidat);

        if (!competences1.isEmpty() && !competences2.isEmpty()) {

            score += calculerSimilarite(competences1, competences2)
                    * POIDS_COMPETENCE;

            poidsTotal += POIDS_COMPETENCE;
        }

        // Aucun critère exploitable
        if (poidsTotal == 0) {
            return 0.0;
        }

        return score / poidsTotal;
    }

    private double comparerFormation(Etudiant e1, Etudiant e2) {

        String nom1 = e1.getFormation().getNom();
        String nom2 = e2.getFormation().getNom();

        String niveau1 = e1.getFormation().getNiveau();
        String niveau2 = e2.getFormation().getNiveau();

        if (nom1 == null || nom2 == null
                || niveau1 == null || niveau2 == null) {
            return 0.0;
        }

        return nom1.trim().equalsIgnoreCase(nom2.trim())
                && niveau1.trim().equalsIgnoreCase(niveau2.trim())
                ? 1.0 : 0.0;
    }

    private Set<Long> extraireMatieres(Etudiant etudiant) {

        Set<Long> matieres = new HashSet<>();

        for (EtudiantMatiere em : etudiant.getMatieres()) {
            matieres.add(em.getMatiere().getId());
        }

        return matieres;
    }

    private Set<Long> extraireCompetences(Etudiant etudiant) {

        Set<Long> competences = new HashSet<>();

        for (EtudiantCompetence ec : etudiant.getCompetences()) {
            competences.add(ec.getCompetence().getId());
        }

        return competences;
    }

    private double calculerSimilarite(
            Set<Long> ensemble1,
            Set<Long> ensemble2) {

        Set<Long> intersection = new HashSet<>(ensemble1);
        intersection.retainAll(ensemble2);

        Set<Long> union = new HashSet<>(ensemble1);
        union.addAll(ensemble2);

        if (union.isEmpty()) {
            return 0.0;
        }

        return (double) intersection.size() / union.size();
    }
}