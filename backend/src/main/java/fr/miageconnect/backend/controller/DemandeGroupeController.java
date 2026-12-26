package fr.miageconnect.backend.controller;

import fr.miageconnect.backend.dto.DemandeGroupeRequest;
import fr.miageconnect.backend.dto.DemandeGroupeResponse;
import fr.miageconnect.backend.entity.DemandeGroupe;
import fr.miageconnect.backend.matching.MatchingResult;
import fr.miageconnect.backend.service.DemandeGroupeService;
import fr.miageconnect.backend.service.ConstitutionGroupeService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/demandes-groupe")
public class DemandeGroupeController {

    private final DemandeGroupeService demandeService;
    private final ConstitutionGroupeService constitutionService;

    public DemandeGroupeController(
            DemandeGroupeService demandeService,
            ConstitutionGroupeService constitutionService) {
        this.demandeService = demandeService;
        this.constitutionService = constitutionService;
    }

    @GetMapping("/partenaires/{etudiantId}/{matiereId}")
    public List<MatchingResult> trouverPartenaires(
            @PathVariable Long etudiantId,
            @PathVariable Long matiereId) {

        return constitutionService.trouverPartenaires(
                etudiantId, matiereId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DemandeGroupeResponse envoyerDemande(
            @RequestBody DemandeGroupeRequest request) {

        return new DemandeGroupeResponse(
                demandeService.envoyerDemande(request));
    }

    @GetMapping("/recues/{etudiantId}")
    public List<DemandeGroupeResponse> consulterDemandesRecues(
            @PathVariable Long etudiantId) {

        return demandeService.consulterDemandesRecues(etudiantId)
                .stream()
                .map(DemandeGroupeResponse::new)
                .toList();
    }

    @GetMapping("/envoyees/{etudiantId}")
    public List<DemandeGroupeResponse> consulterDemandesEnvoyees(
            @PathVariable Long etudiantId) {

        return demandeService.consulterDemandesEnvoyees(etudiantId)
                .stream()
                .map(DemandeGroupeResponse::new)
                .toList();
    }

    @PutMapping("/{demandeId}/accepter/{etudiantId}")
    public DemandeGroupeResponse accepterDemande(
            @PathVariable Long demandeId,
            @PathVariable Long etudiantId) {

        DemandeGroupe demande =
                demandeService.accepterDemande(demandeId, etudiantId);

        return new DemandeGroupeResponse(demande);
    }

    @PutMapping("/{demandeId}/refuser/{etudiantId}")
    public DemandeGroupeResponse refuserDemande(
            @PathVariable Long demandeId,
            @PathVariable Long etudiantId) {

        DemandeGroupe demande =
                demandeService.refuserDemande(demandeId, etudiantId);

        return new DemandeGroupeResponse(demande);
    }
}