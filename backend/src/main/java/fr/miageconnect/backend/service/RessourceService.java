package fr.miageconnect.backend.service;

import fr.miageconnect.backend.domain.ressource.AccesInterditException;
import fr.miageconnect.backend.domain.ressource.Lecteur;
import fr.miageconnect.backend.domain.ressource.RegleMetierException;
import fr.miageconnect.backend.domain.ressource.RessourcePolitiqueAcces;
import fr.miageconnect.backend.domain.ressource.RessourceWorkflow;
import fr.miageconnect.backend.domain.ressource.StatutRessource;
import fr.miageconnect.backend.domain.ressource.TypeUtilisateur;
import fr.miageconnect.backend.domain.ressource.Visibilite;
import fr.miageconnect.backend.dto.ressource.CreerRessourceRequest;
import fr.miageconnect.backend.dto.ressource.RessourceResponse;
import fr.miageconnect.backend.dto.ressource.ValiderRessourceRequest;
import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Professeur;
import fr.miageconnect.backend.entity.Ressource;
import fr.miageconnect.backend.entity.RessourceAcces;
import fr.miageconnect.backend.repository.ProfesseurRepository;
import fr.miageconnect.backend.repository.RessourceAccesRepository;
import fr.miageconnect.backend.repository.RessourceRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class RessourceService {

    private final RessourceRepository ressourceRepository;
    private final RessourceAccesRepository ressourceAccesRepository;
    private final ProfesseurRepository professeurRepository;
    private final EntityManager entityManager;

    public RessourceService(RessourceRepository ressourceRepository,
                            RessourceAccesRepository ressourceAccesRepository,
                            ProfesseurRepository professeurRepository,
                            EntityManager entityManager) {
        this.ressourceRepository = ressourceRepository;
        this.ressourceAccesRepository = ressourceAccesRepository;
        this.professeurRepository = professeurRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public RessourceResponse creer(Lecteur createur, CreerRessourceRequest requete) {
        if (createur.type() != TypeUtilisateur.ETUDIANT) {
            throw new AccesInterditException("Seul un étudiant peut partager une ressource.");
        }
        StatutRessource statut = RessourceWorkflow.determinerStatutInitial(
                requete.typeOrigine(), requete.professeurValidateurId());
        Etudiant auteur = trouverEtudiant(createur.id());
        Professeur validateur = requete.professeurValidateurId() == null
                ? null
                : trouverProfesseur(requete.professeurValidateurId());

        Ressource ressource = ressourceRepository.save(new Ressource(
                requete.titre(), requete.description(), requete.lien(),
                requete.typeOrigine(), statut, requete.visibilite(), auteur, validateur));

        if (requete.visibilite() == Visibilite.RESTREINT && requete.etudiantsAutorises() != null) {
            boolean approuve = RessourceWorkflow.accesApprouvesInitialement(requete.typeOrigine());
            requete.etudiantsAutorises().forEach(etudiantId -> ressourceAccesRepository.save(
                    new RessourceAcces(ressource, trouverEtudiant(etudiantId), approuve)));
        }
        return RessourceResponse.depuis(ressource);
    }

    public List<RessourceResponse> listerConsultables(Lecteur lecteur) {
        return ressourceRepository.findAllByOrderByDateCreationDesc().stream()
                .filter(ressource -> peutConsulter(ressource, lecteur))
                .map(RessourceResponse::depuis)
                .toList();
    }

    public RessourceResponse consulter(Long ressourceId, Lecteur lecteur) {
        Ressource ressource = trouverRessource(ressourceId);
        if (!peutConsulter(ressource, lecteur)) {
            throw new AccesInterditException("Vous n'avez pas accès à cette ressource.");
        }
        return RessourceResponse.depuis(ressource);
    }

    public List<RessourceResponse> listerEnAttente(Lecteur lecteur) {
        if (lecteur.type() != TypeUtilisateur.PROFESSEUR) {
            throw new AccesInterditException("Seul un professeur peut consulter les ressources à valider.");
        }
        return ressourceRepository
                .findByProfesseurValidateurIdAndStatut(lecteur.id(), StatutRessource.EN_ATTENTE_VALIDATION)
                .stream()
                .map(RessourceResponse::depuis)
                .toList();
    }

    @Transactional
    public RessourceResponse valider(Long ressourceId, Lecteur lecteur, ValiderRessourceRequest requete) {
        Ressource ressource = trouverRessource(ressourceId);
        Long professeurId = lecteur.type() == TypeUtilisateur.PROFESSEUR ? lecteur.id() : null;
        StatutRessource nouveauStatut = RessourceWorkflow.traiterValidation(
                ressource.getStatut(), idValidateur(ressource), professeurId, requete.acceptee());
        ressource.changerStatut(nouveauStatut);
        if (nouveauStatut == StatutRessource.PUBLIEE) {
            ressourceAccesRepository.findByRessourceId(ressourceId).forEach(RessourceAcces::approuver);
        }
        return RessourceResponse.depuis(ressource);
    }

    private boolean peutConsulter(Ressource ressource, Lecteur lecteur) {
        Set<Long> etudiantsApprouves = ressource.getVisibilite() == Visibilite.RESTREINT
                ? ressourceAccesRepository.findEtudiantsApprouves(ressource.getId())
                : Set.of();
        return RessourcePolitiqueAcces.peutConsulter(
                ressource.getStatut(), ressource.getVisibilite(),
                ressource.getAuteur().getId(), idValidateur(ressource),
                etudiantsApprouves, lecteur);
    }

    private Long idValidateur(Ressource ressource) {
        Professeur validateur = ressource.getProfesseurValidateur();
        return validateur == null ? null : validateur.getId();
    }

    private Ressource trouverRessource(Long id) {
        return ressourceRepository.findById(id)
                .orElseThrow(() -> new ElementIntrouvableException("Ressource " + id + " introuvable."));
    }

    private Etudiant trouverEtudiant(Long id) {
        Etudiant etudiant = entityManager.find(Etudiant.class, id);
        if (etudiant == null) {
            throw new RegleMetierException("L'étudiant " + id + " n'existe pas.");
        }
        return etudiant;
    }

    private Professeur trouverProfesseur(Long id) {
        return professeurRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Le professeur " + id + " n'existe pas."));
    }
}