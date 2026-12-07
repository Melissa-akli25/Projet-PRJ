package fr.miageconnect.backend.service;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F4, relu et adapté par Hélios LOTT.
 */

import fr.miageconnect.backend.domain.entraide.DetecteurDemandesSimilaires;
import fr.miageconnect.backend.domain.entraide.DetecteurDemandesSimilaires.DemandeComparable;
import fr.miageconnect.backend.domain.entraide.LibelleCompetence;
import fr.miageconnect.backend.domain.entraide.RapprocheurCompetences;
import fr.miageconnect.backend.domain.entraide.RapprocheurCompetences.Resultat;
import fr.miageconnect.backend.domain.entraide.RapprocheurCompetences.TypeRapprochement;
import fr.miageconnect.backend.domain.entraide.StatutDemande;
import fr.miageconnect.backend.dto.entraide.ChangerStatutRequest;
import fr.miageconnect.backend.dto.entraide.DemandeResponse;
import fr.miageconnect.backend.dto.entraide.DemandeSimilaireResponse;
import fr.miageconnect.backend.dto.entraide.PublierDemandeRequest;
import fr.miageconnect.backend.dto.entraide.RapprochementResponse;
import fr.miageconnect.backend.dto.entraide.SimilairesRequest;
import fr.miageconnect.backend.entity.Competence;
import fr.miageconnect.backend.entity.DemandeEntraide;
import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Matiere;
import fr.miageconnect.backend.repository.DemandeEntraideRepository;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Cas d'utilisation de F5. Les règles et les algorithmes sont dans domain/entraide ;
 * ce service charge les données, appelle le domaine et enregistre le résultat.
 *
 * Etudiant, Matiere et Competence sont lus avec l'EntityManager (comme dans F4) pour ne pas
 * dupliquer les repositories de F1 tant que la branche F1 n'est pas fusionnée.
 */
@Service
@Transactional(readOnly = true)
public class DemandeEntraideService {

    static final int TAILLE_PAGE_MAX = 100;

    private final DemandeEntraideRepository demandeRepository;
    private final EntityManager entityManager;

    public DemandeEntraideService(DemandeEntraideRepository demandeRepository, EntityManager entityManager) {
        this.demandeRepository = demandeRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public DemandeResponse publier(Long auteurId, PublierDemandeRequest requete) {
        Etudiant auteur = trouver(Etudiant.class, auteurId, "L'étudiant");
        if (!Boolean.TRUE.equals(auteur.getActif())) {
            throw new EtudiantInactifException("L'étudiant " + auteurId + " est inactif et ne peut pas publier.");
        }
        Matiere matiere = trouver(Matiere.class, requete.matiereId(), "La matière");
        Set<Competence> competences = resoudreCompetences(requete.competences());

        DemandeEntraide demande = demandeRepository.save(new DemandeEntraide(
                auteur, matiere, requete.titre(), requete.description(), competences));
        return DemandeResponse.depuis(demande);
    }

    public List<DemandeResponse> rechercher(Long matiereId, Long competenceId, StatutDemande statut,
                                            int page, int taille) {
        if (page < 0 || taille < 1 || taille > TAILLE_PAGE_MAX) {
            throw new IllegalArgumentException("page doit être >= 0 et taille entre 1 et " + TAILLE_PAGE_MAX + ".");
        }
        return demandeRepository.rechercher(matiereId, statut, competenceId, PageRequest.of(page, taille))
                .stream()
                .map(DemandeResponse::depuis)
                .toList();
    }

    public DemandeResponse consulter(Long demandeId) {
        return DemandeResponse.depuis(trouverDemande(demandeId));
    }

    @Transactional
    public DemandeResponse changerStatut(Long demandeId, Long etudiantId, ChangerStatutRequest requete) {
        DemandeEntraide demande = trouverDemande(demandeId);
        if (!demande.estAuteur(etudiantId)) {
            throw new AuteurNonAutoriseException("Seul l'auteur de la demande peut changer son statut.");
        }
        demande.changerStatut(requete.statut());   // TransitionStatutInterditeException -> 409
        return DemandeResponse.depuis(demande);
    }

    /** Algorithme B : demandes OUVERTES de la même matière proches du brouillon. */
    public List<DemandeSimilaireResponse> similaires(SimilairesRequest requete) {
        trouver(Matiere.class, requete.matiereId(), "La matière");
        DemandeComparable brouillon = new DemandeComparable(null, requete.titre(), Set.copyOf(requete.competences()));
        List<DemandeComparable> candidates = demandeRepository
                .findByMatiereIdAndStatut(requete.matiereId(), StatutDemande.OUVERTE).stream()
                .map(DemandeEntraideService::versComparable)
                .toList();
        return DetecteurDemandesSimilaires.detecter(brouillon, candidates).stream()
                .map(DemandeSimilaireResponse::depuis)
                .toList();
    }

    /** Algorithme A : rapprochement d'un libellé saisi avec le référentiel de compétences. */
    public RapprochementResponse rapprocher(String libelle) {
        return RapprochementResponse.depuis(RapprocheurCompetences.rapprocher(libelle, referentiel().keySet()));
    }

    // ------------------------------------------------------------------ outils

    /**
     * Pour chaque libellé saisi : compétence existante si correspondance EXACTE, sinon nouvelle compétence.
     * Une suggestion (SUGGESTIONS) a déjà été proposée à l'étudiant avant l'envoi : s'il garde sa saisie,
     * c'est qu'il veut une nouvelle compétence. Les doublons (« Java » / « JAVA ») ne comptent qu'une fois.
     */
    private Set<Competence> resoudreCompetences(List<String> saisies) {
        Map<String, Competence> referentiel = referentiel();
        Set<LibelleCompetence> dejaVus = new HashSet<>();
        Set<Competence> resultat = new LinkedHashSet<>();
        for (String saisie : saisies) {
            LibelleCompetence libelle = new LibelleCompetence(saisie);
            if (!dejaVus.add(libelle)) {
                continue;
            }
            Resultat rapprochement = RapprocheurCompetences.rapprocher(saisie, referentiel.keySet());
            Competence competence = rapprochement.type() == TypeRapprochement.EXACTE
                    ? referentiel.get(rapprochement.competence())
                    : creerCompetence(libelle.affiche());
            referentiel.put(competence.getNom(), competence);
            resultat.add(competence);
        }
        return resultat;
    }

    private Map<String, Competence> referentiel() {
        return entityManager.createQuery("select c from Competence c", Competence.class).getResultList().stream()
                .collect(Collectors.toMap(Competence::getNom, c -> c, (a, b) -> a, LinkedHashMap::new));
    }

    private Competence creerCompetence(String nom) {
        Competence competence = new Competence();
        competence.setNom(nom);
        entityManager.persist(competence);
        return competence;
    }

    private static DemandeComparable versComparable(DemandeEntraide demande) {
        return new DemandeComparable(demande.getId(), demande.getTitre(),
                demande.getCompetences().stream().map(Competence::getNom).collect(Collectors.toSet()));
    }

    private DemandeEntraide trouverDemande(Long id) {
        return demandeRepository.findById(id)
                .orElseThrow(() -> new EntraideIntrouvableException("La demande " + id + " est introuvable."));
    }

    private <T> T trouver(Class<T> type, Long id, String libelle) {
        T entite = entityManager.find(type, id);
        if (entite == null) {
            throw new EntraideIntrouvableException(libelle + " " + id + " est introuvable.");
        }
        return entite;
    }
}
