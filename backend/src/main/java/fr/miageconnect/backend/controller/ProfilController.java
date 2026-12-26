package fr.miageconnect.backend.controller;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.service.ProfilService;

import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profil")
@CrossOrigin(origins = "http://localhost:5173")
public class ProfilController {

    private final ProfilService profilService;

    public ProfilController(ProfilService profilService) {
        this.profilService = profilService;
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<?> consulterProfil(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(convertir(profilService.consulterProfil(id)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modifierProfil(
            @PathVariable Long id,
            @RequestBody ProfilRequest request) {
        try {
            Etudiant etudiant = profilService.modifierProfil(
                    id,
                    request.prenom(),
                    request.nom(),
                    request.email(),
                    request.presentation(),
                    request.formationId(),
                    request.ville(),
                    request.region(),
                    request.modeTravail(),
                    request.objectifsMatching());
            return ResponseEntity.ok(convertir(etudiant));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}/mot-de-passe")
    public ResponseEntity<?> modifierMotDePasse(
            @PathVariable Long id,
            @RequestBody MotDePasseRequest request) {
        try {
            profilService.modifierMotDePasse(
                    id,
                    request.ancienMotDePasse(),
                    request.nouveauMotDePasse(),
                    request.confirmationMotDePasse());
            return ResponseEntity.ok(new MessageResponse(
                    "Votre mot de passe a été modifié avec succès."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    private ProfilResponse convertir(Etudiant etudiant) {
        return new ProfilResponse(
                etudiant.getId(),
                etudiant.getPrenom(),
                etudiant.getNom(),
                etudiant.getEmail(),
                etudiant.getPresentation(),
                etudiant.getFormation().getId(),
                etudiant.getFormation().getNom(),
                etudiant.getVille(),
                etudiant.getRegion(),
                etudiant.getModeTravail(),
                etudiant.getObjectifsMatching());
    }

    public record ProfilRequest(
            String prenom,
            String nom,
            String email,
            String presentation,
            Long formationId,
            String ville,
            String region,
            String modeTravail,
            String objectifsMatching) {}

    public record ProfilResponse(
            Long id,
            String prenom,
            String nom,
            String email,
            String presentation,
            Long formationId,
            String formation,
            String ville,
            String region,
            String modeTravail,
            String objectifsMatching) {}

    public record MotDePasseRequest(
            String ancienMotDePasse,
            String nouveauMotDePasse,
            String confirmationMotDePasse) {}

    public record MessageResponse(String message) {}
    public record ErrorResponse(String message) {}
}
