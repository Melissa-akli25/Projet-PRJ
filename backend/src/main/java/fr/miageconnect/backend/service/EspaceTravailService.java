
package fr.miageconnect.backend.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import fr.miageconnect.backend.dto.RechercheEspaceRequest;
import fr.miageconnect.backend.dto.RechercheEspaceResultat;
import fr.miageconnect.backend.entity.EspaceEquipement;
import fr.miageconnect.backend.entity.EspaceTravail;
import fr.miageconnect.backend.entity.HoraireOuverture;
import fr.miageconnect.backend.repository.EspaceEquipementRepository;
import fr.miageconnect.backend.repository.EspaceTravailRepository;
import fr.miageconnect.backend.repository.HoraireOuvertureRepository;
import fr.miageconnect.backend.utils.DistanceUtils;

@Service
public class EspaceTravailService {

    private final EspaceTravailRepository espaceTravailRepository;
    private final EspaceEquipementRepository espaceEquipementRepository;
    private final HoraireOuvertureRepository horaireOuvertureRepository;

    public EspaceTravailService(
            EspaceTravailRepository espaceTravailRepository,
            EspaceEquipementRepository espaceEquipementRepository,
            HoraireOuvertureRepository horaireOuvertureRepository) {

        this.espaceTravailRepository = espaceTravailRepository;
        this.espaceEquipementRepository = espaceEquipementRepository;
        this.horaireOuvertureRepository = horaireOuvertureRepository;
    }

    // Récupérer tous les espaces actifs
    public List<EspaceTravail> getAllEspaces() {
        return espaceTravailRepository.findAll()
                .stream()
                .filter(espace -> Boolean.TRUE.equals(espace.getActif()))
                .toList();
    }

    // Récupérer un espace par son identifiant
    public EspaceTravail getEspaceById(Long id) {
        return espaceTravailRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Espace de travail introuvable"));
    }

    // Recherche multicritère des espaces de travail
    public List<RechercheEspaceResultat> rechercherEspaces(
            RechercheEspaceRequest demande) {

        List<EspaceTravail> espaces = getAllEspaces();

        List<EspaceEquipement> equipements =
                espaceEquipementRepository.findAll();

        List<HoraireOuverture> horaires =
                horaireOuvertureRepository.findAll();

        List<RechercheEspaceResultat> resultats = new ArrayList<>();

        for (EspaceTravail espace : espaces) {

            // 1. Vérification de la distance
            double distance = 0;

            if (demande.getDistanceMaxKm() != null) {

                if (demande.getLatitude() == null
                        || demande.getLongitude() == null
                        || espace.getLatitude() == null
                        || espace.getLongitude() == null) {
                    continue;
                }

                distance = DistanceUtils.calculerDistance(
                        demande.getLatitude(),
                        demande.getLongitude(),
                        espace.getLatitude(),
                        espace.getLongitude()
                );

                if (distance > demande.getDistanceMaxKm()) {
                    continue;
                }
            }

            // 2. Vérification des équipements obligatoires
            boolean equipementsValides = true;

            if (demande.getEquipementsRequis() != null) {

                for (Long equipementId : demande.getEquipementsRequis()) {

                    boolean disponible = equipements.stream().anyMatch(e ->
                            e.getEspace().getId().equals(espace.getId())
                                    && e.getEquipement().getId().equals(equipementId)
                    );

                    if (!disponible) {
                        equipementsValides = false;
                        break;
                    }
                }
            }

            if (!equipementsValides) {
                continue;
            }

            // 3. Vérification des horaires
            if (demande.getJourSemaine() != null
                    && demande.getHeureDebut() != null
                    && demande.getHeureFin() != null) {

                boolean horaireValide = horaires.stream().anyMatch(h ->
                        h.getEspace().getId().equals(espace.getId())
                                && h.getJourSemaine().equals(demande.getJourSemaine())
                                && !Boolean.TRUE.equals(h.getFerme())
                                && h.getHeureOuverture() != null
                                && h.getHeureFermeture() != null
                                && !h.getHeureOuverture().isAfter(demande.getHeureDebut())
                                && !h.getHeureFermeture().isBefore(demande.getHeureFin())
                );

                if (!horaireValide) {
                    continue;
                }
            }

            // 4. Vérification du niveau de calme minimum
            if (demande.getNiveauCalmeMin() != null) {

                if (espace.getNiveauCalme() == null
                        || espace.getNiveauCalme() < demande.getNiveauCalmeMin()) {
                    continue;
                }
            }

            // 5. Calcul du score et des raisons
            double score = 0;
            List<String> raisons = new ArrayList<>();

            // Score lié à la distance
            if (demande.getDistanceMaxKm() != null) {

                double scoreDistance = 30 * (
                        1 - distance / demande.getDistanceMaxKm()
                );

                score += Math.max(0, scoreDistance);

                raisons.add(String.format(
                        "Situé à %.2f km de votre position", distance
                ));
            }

            // Score lié aux équipements
            if (demande.getEquipementsRequis() != null
                    && !demande.getEquipementsRequis().isEmpty()) {

                score += 40;
                raisons.add("Tous les équipements demandés sont disponibles");
            }

            // Score lié aux horaires
            if (demande.getJourSemaine() != null
                    && demande.getHeureDebut() != null
                    && demande.getHeureFin() != null) {

                score += 20;
                raisons.add("Ouvert pendant votre créneau souhaité");
            }

            // Score lié au niveau de calme
            if (demande.getNiveauCalmeMin() != null) {

                score += 10;
                raisons.add("Niveau de calme correspondant à votre préférence");
            }

            resultats.add(new RechercheEspaceResultat(
                    espace,
                    distance,
                    score,
                    raisons
            ));
        }

        // 6. Classement du meilleur résultat au moins bien classé
        resultats.sort((a, b) ->
                Double.compare(b.getScore(), a.getScore())
        );

        return resultats;
    }
}
