package fr.miageconnect.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.miageconnect.backend.dto.RechercheEspaceRequest;
import fr.miageconnect.backend.dto.RechercheEspaceResultat;
import fr.miageconnect.backend.entity.EspaceTravail;
import fr.miageconnect.backend.service.EspaceTravailService;

@RestController
@RequestMapping("/api/espaces")
@CrossOrigin(origins = "http://localhost:5173")
public class EspaceTravailController {

    private final EspaceTravailService espaceTravailService;

    public EspaceTravailController(EspaceTravailService espaceTravailService) {
        this.espaceTravailService = espaceTravailService;
    }

    // Récupérer tous les espaces actifs
    @GetMapping
    public ResponseEntity<List<EspaceTravail>> getAllEspaces() {
        return ResponseEntity.ok(espaceTravailService.getAllEspaces());
    }

    // Récupérer un espace par son identifiant
    @GetMapping("/{id}")
    public ResponseEntity<EspaceTravail> getEspaceById(@PathVariable Long id) {
        return ResponseEntity.ok(espaceTravailService.getEspaceById(id));
    }

    // Recherche multicritère
    @PostMapping("/recherche")
    public ResponseEntity<List<RechercheEspaceResultat>> rechercherEspaces(
            @RequestBody RechercheEspaceRequest demande) {

        return ResponseEntity.ok(
                espaceTravailService.rechercherEspaces(demande)
        );
    }
}