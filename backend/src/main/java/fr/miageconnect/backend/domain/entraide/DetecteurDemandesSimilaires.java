package fr.miageconnect.backend.domain.entraide;

import java.util.List;
import java.util.Set;

/**
 * Algorithme B : détection des demandes similaires (Jaccard).
 * Le filtrage « même matière » et « statut OUVERTE » est fait AVANT, par la requête en base :
 * cette classe ne reçoit que des demandes déjà filtrées.
 */
public final class DetecteurDemandesSimilaires {

    public static final double POIDS_COMP = 0.7, POIDS_TITRE = 0.3, SEUIL_SCORE = 0.5;
    public static final int MAX_RESULTATS = 3;

    // TODO (Hélios) : reprendre MOTS_VIDES du prototype.
    static final Set<String> MOTS_VIDES = Set.of();

    /**
     * Vue d'une demande pour la comparaison. id est null pour une demande pas encore enregistrée.
     * Les compétences sont normalisées dans le constructeur.
     */
    public record DemandeComparable(Long id, String titre, Set<String> competences) {
        public DemandeComparable {
            // TODO (Hélios) : titre obligatoire ; remplacer competences par une copie immuable
            //                 de leurs formes normalisées (NormalisateurCompetence.normaliser).
        }
    }

    public record Similaire(DemandeComparable demande, double score) {}

    private DetecteurDemandesSimilaires() {
    }

    /** Au plus 3 demandes avec score >= 0,5, par score décroissant (égalité : la plus ancienne d'abord). */
    public static List<Similaire> detecter(DemandeComparable nouvelle, List<DemandeComparable> candidates) {
        // TODO (Hélios) : reprendre demandesSimilaires() du prototype corrigé, sans le test
        //   ouverte/matiere (déjà fait en base). Garder l'exclusion de la demande elle-même
        //   (attention : id peut être null -> Objects.equals).
        throw new UnsupportedOperationException("À écrire");
    }

    /** Score = 0,7 × J(compétences) + 0,3 × J(mots du titre). */
    public static double score(DemandeComparable a, DemandeComparable b) {
        // TODO (Hélios) : reprendre score() du prototype corrigé.
        throw new UnsupportedOperationException("À écrire");
    }

    static double jaccard(Set<String> a, Set<String> b) {
        // TODO (Hélios) : reprendre jaccard() du prototype.
        throw new UnsupportedOperationException("À écrire");
    }

    static Set<String> motsDuTitre(String titre) {
        // TODO (Hélios) : reprendre motsDuTitre() du prototype.
        throw new UnsupportedOperationException("À écrire");
    }
}
