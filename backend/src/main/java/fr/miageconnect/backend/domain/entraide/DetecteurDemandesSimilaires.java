package fr.miageconnect.backend.domain.entraide;

/*
 * Usage de l'IA : algorithme écrit par Hélios LOTT (prototype Rapprochement.java, corrigé après revue de l'IA) ;
 * découpage en classe et adaptation au squelette par l'IA (Claude). Niveau : intégration / refactorisation.
 */

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Algorithme B : détection des demandes similaires (Jaccard).
 * Le filtrage « même matière » et « statut OUVERTE » est fait AVANT, par la requête en base :
 * cette classe ne reçoit que des demandes déjà filtrées.
 */
public final class DetecteurDemandesSimilaires {

    public static final double POIDS_COMP = 0.7, POIDS_TITRE = 0.3, SEUIL_SCORE = 0.5;
    public static final int MAX_RESULTATS = 3;
    private static final double EPSILON = 1e-9;

    static final Set<String> MOTS_VIDES = Set.of(
            "le", "la", "les", "l", "un", "une", "des", "de", "du", "d", "et", "ou",
            "en", "a", "au", "aux", "avec", "pour", "par", "sur", "dans", "sans",
            "je", "j", "tu", "il", "on", "nous", "vous", "ce", "cette", "ces",
            "mon", "ma", "mes", "qu", "que", "qui", "est", "sont", "n", "ne", "pas");

    /**
     * Vue d'une demande pour la comparaison. id est null pour une demande pas encore enregistrée.
     * Les compétences sont normalisées dans le constructeur.
     */
    public record DemandeComparable(Long id, String titre, Set<String> competences) {
        public DemandeComparable {
            Objects.requireNonNull(titre, "Le titre est obligatoire.");
            competences = competences.stream()
                    .map(NormalisateurCompetence::normaliser)
                    .collect(Collectors.toUnmodifiableSet());
        }
    }

    public record Similaire(DemandeComparable demande, double score) {}

    /** Du moins bon au meilleur : score croissant ; à score égal, la plus récente (id le plus grand) passe derrière. */
    private static final Comparator<Similaire> DU_MOINS_BON_AU_MEILLEUR =
            Comparator.comparingDouble(Similaire::score)
                      .thenComparing(s -> s.demande().id(), Comparator.nullsLast(Comparator.<Long>reverseOrder()));

    private DetecteurDemandesSimilaires() {
    }

    /** Au plus 3 demandes avec score >= 0,5, par score décroissant (égalité : la plus ancienne d'abord). */
    public static List<Similaire> detecter(DemandeComparable nouvelle, List<DemandeComparable> candidates) {
        Set<String> motsNouvelle = motsDuTitre(nouvelle.titre());   // calculé une seule fois

        // Tas min de taille 3 : garde les 3 meilleurs en O(d) au lieu de trier en O(d log d)
        PriorityQueue<Similaire> top = new PriorityQueue<>(DU_MOINS_BON_AU_MEILLEUR);
        for (DemandeComparable d : candidates) {
            if (nouvelle.id() != null && Objects.equals(d.id(), nouvelle.id())) {
                continue;                                           // pas de comparaison avec elle-même
            }
            double s = score(nouvelle.competences(), motsNouvelle, d);
            if (s + EPSILON < SEUIL_SCORE) {                         // tolère l'arrondi : 0.4999999 compte comme 0,5
                continue;
            }
            top.add(new Similaire(d, s));
            if (top.size() > MAX_RESULTATS) {
                top.poll();                                         // éjecte le moins bon
            }
        }

        List<Similaire> resultats = new ArrayList<>(top);
        resultats.sort(DU_MOINS_BON_AU_MEILLEUR.reversed());
        return resultats;
    }

    /** Score = 0,7 × J(compétences) + 0,3 × J(mots du titre). */
    public static double score(DemandeComparable a, DemandeComparable b) {
        return score(a.competences(), motsDuTitre(a.titre()), b);
    }

    /** Variante qui réutilise les mots de la nouvelle demande, calculés une seule fois. */
    private static double score(Set<String> competences, Set<String> mots, DemandeComparable d) {
        return POIDS_COMP * jaccard(competences, d.competences())
             + POIDS_TITRE * jaccard(mots, motsDuTitre(d.titre()));
    }

    /** Similarité de Jaccard |A∩B| / |A∪B| ; vaut 0 si les deux ensembles sont vides. */
    static double jaccard(Set<String> a, Set<String> b) {
        if (a.isEmpty() && b.isEmpty()) {
            return 0.0;
        }
        Set<String> petit = a.size() <= b.size() ? a : b;
        Set<String> grand = (petit == a) ? b : a;
        int inter = 0;
        for (String e : petit) {
            if (grand.contains(e)) inter++;                          // O(min(|A|,|B|)) avec des HashSet
        }
        int union = a.size() + b.size() - inter;
        return (double) inter / union;
    }

    /** Mots significatifs d'un titre : normalisation (l'héritage -> l heritage), puis retrait des mots vides. */
    static Set<String> motsDuTitre(String titre) {
        Set<String> mots = new HashSet<>();
        for (String m : NormalisateurCompetence.normaliser(titre).split(" ")) {
            if (!m.isEmpty() && !MOTS_VIDES.contains(m)) mots.add(m);
        }
        return mots;
    }
}
