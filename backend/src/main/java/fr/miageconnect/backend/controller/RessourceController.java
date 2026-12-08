package fr.miageconnect.backend.controller;

import fr.miageconnect.backend.domain.ressource.Lecteur;
import fr.miageconnect.backend.domain.ressource.TypeUtilisateur;
import fr.miageconnect.backend.dto.ressource.CreerRessourceRequest;
import fr.miageconnect.backend.dto.ressource.RessourceResponse;
import fr.miageconnect.backend.dto.ressource.ValiderRessourceRequest;
import fr.miageconnect.backend.service.RessourceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/ressources")
public class RessourceController {

    private static final String EN_TETE_TYPE = "X-Utilisateur-Type";
    private static final String EN_TETE_ID = "X-Utilisateur-Id";

    private final RessourceService ressourceService;

    public RessourceController(RessourceService ressourceService) {
        this.ressourceService = ressourceService;
    }

    @PostMapping
    public ResponseEntity<RessourceResponse> creer(@RequestHeader(EN_TETE_TYPE) TypeUtilisateur type,
                                                   @RequestHeader(EN_TETE_ID) Long utilisateurId,
                                                   @Valid @RequestBody CreerRessourceRequest requete) {
        RessourceResponse creee = ressourceService.creer(new Lecteur(type, utilisateurId), requete);
        return ResponseEntity.created(URI.create("/api/v1/ressources/" + creee.id())).body(creee);
    }

    @GetMapping
    public List<RessourceResponse> lister(@RequestHeader(EN_TETE_TYPE) TypeUtilisateur type,
                                          @RequestHeader(EN_TETE_ID) Long utilisateurId) {
        return ressourceService.listerConsultables(new Lecteur(type, utilisateurId));
    }

    @GetMapping("/en-attente")
    public List<RessourceResponse> listerEnAttente(@RequestHeader(EN_TETE_TYPE) TypeUtilisateur type,
                                                   @RequestHeader(EN_TETE_ID) Long utilisateurId) {
        return ressourceService.listerEnAttente(new Lecteur(type, utilisateurId));
    }

    @GetMapping("/{id}")
    public RessourceResponse consulter(@PathVariable Long id,
                                       @RequestHeader(EN_TETE_TYPE) TypeUtilisateur type,
                                       @RequestHeader(EN_TETE_ID) Long utilisateurId) {
        return ressourceService.consulter(id, new Lecteur(type, utilisateurId));
    }

    @PatchMapping("/{id}/validation")
    public RessourceResponse valider(@PathVariable Long id,
                                     @RequestHeader(EN_TETE_TYPE) TypeUtilisateur type,
                                     @RequestHeader(EN_TETE_ID) Long utilisateurId,
                                     @Valid @RequestBody ValiderRessourceRequest requete) {
        return ressourceService.valider(id, new Lecteur(type, utilisateurId), requete);
    }
}