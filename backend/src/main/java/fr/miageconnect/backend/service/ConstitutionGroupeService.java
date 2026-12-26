
package fr.miageconnect.backend.service;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Universite;
import fr.miageconnect.backend.matching.MatchingAlgorithm;
import fr.miageconnect.backend.matching.MatchingResult;
import fr.miageconnect.backend.repository.EtudiantRepository;
import fr.miageconnect.backend.repository.CandidatGroupeRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ConstitutionGroupeService {

    private final EtudiantRepository etudiantRepository;
    private final CandidatGroupeRepository candidatGroupeRepository;
    private final MatchingAlgorithm matchingAlgorithm;

    // Correspondance des villes avec leurs régions
    private static final Map<String, String> REGIONS = Map.ofEntries(

            // Île-de-France
            Map.entry("nanterre", "ile-de-france"),
            Map.entry("paris", "ile-de-france"),
            Map.entry("cergy", "ile-de-france"),
            Map.entry("creteil", "ile-de-france"),
            Map.entry("villetaneuse", "ile-de-france"),
            Map.entry("champs-sur-marne", "ile-de-france"),
            Map.entry("evry-courcouronnes", "ile-de-france"),
            Map.entry("gif-sur-yvette", "ile-de-france"),
            Map.entry("guyancourt", "ile-de-france"),

            // Nouvelle-Aquitaine
            Map.entry("bordeaux", "nouvelle-aquitaine"),
            Map.entry("pessac", "nouvelle-aquitaine"),
            Map.entry("la rochelle", "nouvelle-aquitaine"),
            Map.entry("limoges", "nouvelle-aquitaine"),
            Map.entry("poitiers", "nouvelle-aquitaine"),
            Map.entry("pau", "nouvelle-aquitaine"),
            Map.entry("perpignan", "occitanie"),

            // Auvergne-Rhône-Alpes
            Map.entry("lyon", "auvergne-rhone-alpes"),
            Map.entry("villeurbanne", "auvergne-rhone-alpes"),
            Map.entry("clermont-ferrand", "auvergne-rhone-alpes"),
            Map.entry("chambery", "auvergne-rhone-alpes"),
            Map.entry("saint-etienne", "auvergne-rhone-alpes"),

            // Hauts-de-France
            Map.entry("lille", "hauts-de-france"),
            Map.entry("arras", "hauts-de-france"),
            Map.entry("amiens", "hauts-de-france"),
            Map.entry("valenciennes", "hauts-de-france"),
            Map.entry("dunkerque", "hauts-de-france"),
            Map.entry("compiegne", "hauts-de-france"),

            // Grand Est
            Map.entry("strasbourg", "grand-est"),
            Map.entry("nancy", "grand-est"),
            Map.entry("mulhouse", "grand-est"),
            Map.entry("reims", "grand-est"),
            Map.entry("troyes", "grand-est"),

            // Bretagne
            Map.entry("rennes", "bretagne"),
            Map.entry("brest", "bretagne"),
            Map.entry("lorient", "bretagne"),

            // Pays de la Loire
            Map.entry("nantes", "pays-de-la-loire"),
            Map.entry("angers", "pays-de-la-loire"),
            Map.entry("le mans", "pays-de-la-loire"),

            // Normandie
            Map.entry("caen", "normandie"),
            Map.entry("rouen", "normandie"),
            Map.entry("le havre", "normandie"),

            // Occitanie
            Map.entry("montpellier", "occitanie"),
            Map.entry("nimes", "occitanie"),
            Map.entry("toulouse", "occitanie"),

            // Provence-Alpes-Côte d'Azur
            Map.entry("marseille", "provence-alpes-cote-d-azur"),
            Map.entry("avignon", "provence-alpes-cote-d-azur"),
            Map.entry("toulon", "provence-alpes-cote-d-azur"),

            // Bourgogne-Franche-Comté
            Map.entry("dijon", "bourgogne-franche-comte"),
            Map.entry("besancon", "bourgogne-franche-comte"),
            Map.entry("belfort", "bourgogne-franche-comte"),

            // Centre-Val de Loire
            Map.entry("orleans", "centre-val-de-loire"),
            Map.entry("tours", "centre-val-de-loire"),

            // Corse
            Map.entry("corte", "corse"),

            // Outre-mer
            Map.entry("cayenne", "guyane"),
            Map.entry("pointe-a-pitre", "guadeloupe"),
            Map.entry("noumea", "nouvelle-caledonie"),
            Map.entry("punaauia", "polynesie-francaise"),
            Map.entry("dembeni", "mayotte")
    );

    // Certaines villes sont présentes dans plusieurs régions.
    // On identifie ces universités directement par leur nom.
    private static final Map<String, String> REGIONS_UNIVERSITES =
            Map.ofEntries(
                    Map.entry(
                            "universite paris 8 vincennes saint-denis",
                            "ile-de-france"),
                    Map.entry(
                            "universite de la reunion",
                            "la-reunion"),
                    Map.entry(
                            "universite paris nanterre",
                            "ile-de-france"),
                    Map.entry(
                            "universite de bordeaux",
                            "nouvelle-aquitaine"),
                    Map.entry(
                            "universite jean moulin lyon 3",
                            "auvergne-rhone-alpes")
            );

    public ConstitutionGroupeService(
            EtudiantRepository etudiantRepository,
            CandidatGroupeRepository candidatGroupeRepository) {

        this.etudiantRepository = etudiantRepository;
        this.candidatGroupeRepository = candidatGroupeRepository;
        this.matchingAlgorithm = new MatchingAlgorithm();
    }

    @Transactional(readOnly = true)
    public List<MatchingResult> trouverPartenaires(
            Long etudiantId, Long matiereId) {

        Etudiant demandeur = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Étudiant introuvable"));

        if (demandeur.getFormation() == null
                || demandeur.getFormation().getUniversite() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Université du demandeur non renseignée.");
        }

        String regionDemandeur = obtenirRegion(demandeur);

        if (regionDemandeur == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Région de l'université introuvable.");
        }

        List<Etudiant> candidats =
                candidatGroupeRepository
                        .trouverEtudiantsParMatiere(matiereId);

        return candidats.stream()

                // Exclure le demandeur
                .filter(c -> !c.getId().equals(etudiantId))

                // Exclure les étudiants sans université
                .filter(c -> c.getFormation() != null
                        && c.getFormation().getUniversite() != null)

                // Exclure la même université
                .filter(c -> !c.getFormation()
                        .getUniversite().getId()
                        .equals(demandeur.getFormation()
                                .getUniversite().getId()))

                // Garder uniquement la même région
                .filter(c -> regionDemandeur.equals(obtenirRegion(c)))

                // Réutiliser l'algorithme F1 sans modification
                .map(c -> new MatchingResult(
                        c,
                        matchingAlgorithm.calculerScore(demandeur, c)))

                // Classement décroissant
                .sorted(Comparator.comparingDouble(
                        (MatchingResult r) ->
                                r.getCandidat().getScore()
                ).reversed())

                .toList();
    }

    private String obtenirRegion(Etudiant etudiant) {

        if (etudiant == null
                || etudiant.getFormation() == null
                || etudiant.getFormation().getUniversite() == null) {
            return null;
        }

        Universite universite =
                etudiant.getFormation().getUniversite();

        // Priorité au nom de l'université pour les villes ambiguës
        if (universite.getNom() != null) {
            String nom = normaliser(universite.getNom());

            String region = REGIONS_UNIVERSITES.get(nom);

            if (region != null) {
                return region;
            }
        }

        if (universite.getVille() == null) {
            return null;
        }

        return REGIONS.get(normaliser(universite.getVille()));
    }

    private String normaliser(String valeur) {

        return Normalizer.normalize(
                valeur.trim().toLowerCase(Locale.ROOT),
                Normalizer.Form.NFD
        )
        .replaceAll("\\p{M}", "")
        .replaceAll("\\s+", " ");
    }
}
