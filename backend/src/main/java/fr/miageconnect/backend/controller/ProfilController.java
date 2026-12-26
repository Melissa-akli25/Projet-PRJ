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

    // Consulter le profil d'un étudiant
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<?> consulterProfil(@PathVariable Long id) {
        try {
            Etudiant etudiant = profilService.consulterProfil(id);
            return ResponseEntity.ok(convertir(etudiant));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Modifier les informations du profil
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
                    request.formationId()
            );

            return ResponseEntity.ok(convertir(etudiant));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Changer le mot de passe
    @PutMapping("/{id}/mot-de-passe")
    public ResponseEntity<?> modifierMotDePasse(
            @PathVariable Long id,
            @RequestBody MotDePasseRequest request) {

        try {
            profilService.modifierMotDePasse(
                    id,
                    request.ancienMotDePasse(),
                    request.nouveauMotDePasse(),
                    request.confirmationMotDePasse()
            );

            return ResponseEntity.ok(
                    new MessageResponse(
                            "Votre mot de passe a été modifié avec succès."
                    )
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    // Conversion de l'entité en réponse API
    private ProfilResponse convertir(Etudiant etudiant) {
        return new ProfilResponse(
                etudiant.getId(),
                etudiant.getPrenom(),
                etudiant.getNom(),
                etudiant.getEmail(),
                etudiant.getPresentation(),
                etudiant.getFormation().getId(),
                etudiant.getFormation().getNom()
        );
    }

    // Données reçues pour modifier le profil
    public record ProfilRequest(
            String prenom,
            String nom,
            String email,
            String presentation,
            Long formationId
    ) {}

    // Données renvoyées pour consulter le profil
    public record ProfilResponse(
            Long id,
            String prenom,
            String nom,
            String email,
            String presentation,
            Long formationId,
            String formation
    ) {}

    // Données reçues pour changer le mot de passe
    public record MotDePasseRequest(
            String ancienMotDePasse,
            String nouveauMotDePasse,
            String confirmationMotDePasse
    ) {}

    public record MessageResponse(String message) {}

    public record ErrorResponse(String message) {}
}