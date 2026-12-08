package fr.miageconnect.backend.service;

import fr.miageconnect.backend.dto.DemandeGroupeRequest;
import fr.miageconnect.backend.entity.DemandeGroupe;
import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.GroupeTravail;
import fr.miageconnect.backend.entity.GroupeTravailMembre;
import fr.miageconnect.backend.repository.DemandeGroupeRepository;
import fr.miageconnect.backend.repository.EtudiantRepository;
import fr.miageconnect.backend.repository.MatiereRepository;
import fr.miageconnect.backend.repository.GroupeTravailRepository;
import fr.miageconnect.backend.repository.GroupeTravailMembreRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DemandeGroupeService {

    private final DemandeGroupeRepository demandeRepository;
    private final EtudiantRepository etudiantRepository;
    private final MatiereRepository matiereRepository;
    private final GroupeTravailRepository groupeRepository;
    private final GroupeTravailMembreRepository membreRepository;
    private final ConstitutionGroupeService constitutionService;

    public DemandeGroupeService(
            DemandeGroupeRepository demandeRepository,
            EtudiantRepository etudiantRepository,
            MatiereRepository matiereRepository,
            GroupeTravailRepository groupeRepository,
            GroupeTravailMembreRepository membreRepository,
            ConstitutionGroupeService constitutionService) {

        this.demandeRepository = demandeRepository;
        this.etudiantRepository = etudiantRepository;
        this.matiereRepository = matiereRepository;
        this.groupeRepository = groupeRepository;
        this.membreRepository = membreRepository;
        this.constitutionService = constitutionService;
    }
@Transactional
public DemandeGroupe envoyerDemande(DemandeGroupeRequest request) {

    Etudiant expediteur = etudiantRepository.findById(request.getExpediteurId())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Étudiant expéditeur introuvable"));

    Etudiant destinataire = etudiantRepository.findById(request.getDestinataireId())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Étudiant destinataire introuvable"));

    if (expediteur.getId().equals(destinataire.getId())) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Impossible de s'envoyer une demande à soi-même");
    }

    var matiere = matiereRepository.findById(request.getMatiereId())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Matière introuvable"));

    boolean demandeExistante = demandeRepository
            .findByExpediteur_Id(expediteur.getId())
            .stream()
            .anyMatch(d -> d.getDestinataire().getId().equals(destinataire.getId())
                    && d.getMatiere().getId().equals(matiere.getId())
                    && "EN_ATTENTE".equals(d.getStatut()));

    if (demandeExistante) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Une demande est déjà en attente pour cet étudiant");
    }

    var partenaires = constitutionService.trouverPartenaires(
            expediteur.getId(), matiere.getId());

    var partenaire = partenaires.stream()
            .filter(p -> p.getCandidat().getId().equals(destinataire.getId()))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cet étudiant n'est pas un partenaire potentiel"));

    DemandeGroupe demande = new DemandeGroupe();
    demande.setExpediteur(expediteur);
    demande.setDestinataire(destinataire);
    demande.setMatiere(matiere);
    demande.setScoreCompatibilite(
            java.math.BigDecimal.valueOf(partenaire.getCandidat().getScore()));
    demande.setStatut("EN_ATTENTE");

    return demandeRepository.save(demande);
}

    @Transactional(readOnly = true)
    public List<DemandeGroupe> consulterDemandesRecues(Long etudiantId) {
        return demandeRepository.findByDestinataire_Id(etudiantId);
    }

    @Transactional(readOnly = true)
    public List<DemandeGroupe> consulterDemandesEnvoyees(Long etudiantId) {
        return demandeRepository.findByExpediteur_Id(etudiantId);
    }

    @Transactional
    public DemandeGroupe refuserDemande(Long demandeId, Long etudiantId) {

        DemandeGroupe demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Demande introuvable"));

        if (!demande.getDestinataire().getId().equals(etudiantId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Vous ne pouvez pas refuser cette demande");
        }

        if (!"EN_ATTENTE".equals(demande.getStatut())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cette demande a déjà été traitée");
        }

        demande.setStatut("REFUSEE");
        return demandeRepository.save(demande);
    }

    @Transactional
    public DemandeGroupe accepterDemande(Long demandeId, Long etudiantId) {

        DemandeGroupe demande = demandeRepository.findById(demandeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Demande introuvable"));

        if (!demande.getDestinataire().getId().equals(etudiantId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Vous ne pouvez pas accepter cette demande");
        }

        if (!"EN_ATTENTE".equals(demande.getStatut())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Cette demande a déjà été traitée");
        }

        GroupeTravail groupe = new GroupeTravail();
        groupe.setCreateur(demande.getExpediteur());
        groupe.setMatiere(demande.getMatiere());
        groupe.setNombreParticipants(2);
        groupe.setStatut("CONSTITUE");

        groupe = groupeRepository.save(groupe);

        GroupeTravailMembre membreExpediteur =
                new GroupeTravailMembre(
                        groupe, demande.getExpediteur(), null);

        GroupeTravailMembre membreDestinataire =
                new GroupeTravailMembre(
                        groupe,
                        demande.getDestinataire(),
                        demande.getScoreCompatibilite());

        membreRepository.save(membreExpediteur);
        membreRepository.save(membreDestinataire);

        demande.setStatut("ACCEPTEE");
        demande.setGroupeId(groupe.getId());

        return demandeRepository.save(demande);
    }
}