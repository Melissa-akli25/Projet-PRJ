package fr.miageconnect.backend.controller;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F4, relu et adapté par Hélios LOTT.
 */

import fr.miageconnect.backend.domain.entraide.StatutDemande;
import fr.miageconnect.backend.dto.entraide.ChangerStatutRequest;
import fr.miageconnect.backend.dto.entraide.DemandeResponse;
import fr.miageconnect.backend.dto.entraide.DemandeSimilaireResponse;
import fr.miageconnect.backend.dto.entraide.PublierDemandeRequest;
import fr.miageconnect.backend.dto.entraide.RapprochementResponse;
import fr.miageconnect.backend.dto.entraide.SimilairesRequest;
import fr.miageconnect.backend.service.DemandeEntraideService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * API REST de F5. Pas d'authentification en v0.1.0 : comme dans F4, l'étudiant qui agit
 * est identifié par l'en-tête X-Utilisateur-Id.
 */
@RestController
@RequestMapping("/api/v1")
public class DemandeEntraideController {

    static final String URL_DEMANDES = "/api/v1/demandes-entraide";
    private static final String EN_TETE_ID = "X-Utilisateur-Id";

    private final DemandeEntraideService service;

    public DemandeEntraideController(DemandeEntraideService service) {
        this.service = service;
    }

    @PostMapping("/demandes-entraide")
    public ResponseEntity<DemandeResponse> publier(@RequestHeader(EN_TETE_ID) Long etudiantId,
                                                   @Valid @RequestBody PublierDemandeRequest requete) {
        DemandeResponse creee = service.publier(etudiantId, requete);
        return ResponseEntity.created(URI.create(URL_DEMANDES + "/" + creee.id())).body(creee);
    }

    @GetMapping("/demandes-entraide")
    public List<DemandeResponse> rechercher(@RequestParam(required = false) Long matiereId,
                                            @RequestParam(required = false) Long competenceId,
                                            @RequestParam(required = false) StatutDemande statut,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int taille) {
        return service.rechercher(matiereId, competenceId, statut, page, taille);
    }

    @GetMapping("/demandes-entraide/{id}")
    public DemandeResponse consulter(@PathVariable Long id) {
        return service.consulter(id);
    }

    @PatchMapping("/demandes-entraide/{id}/statut")
    public DemandeResponse changerStatut(@PathVariable Long id,
                                         @RequestHeader(EN_TETE_ID) Long etudiantId,
                                         @Valid @RequestBody ChangerStatutRequest requete) {
        return service.changerStatut(id, etudiantId, requete);
    }

    @PostMapping("/demandes-entraide/similaires")
    public List<DemandeSimilaireResponse> similaires(@Valid @RequestBody SimilairesRequest requete) {
        return service.similaires(requete);
    }

    @GetMapping("/competences/rapprochement")
    public RapprochementResponse rapprocher(@RequestParam String libelle) {
        return service.rapprocher(libelle);
    }
}
