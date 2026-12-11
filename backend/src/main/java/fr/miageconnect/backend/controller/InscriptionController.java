package fr.miageconnect.backend.controller;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.service.InscriptionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class InscriptionController {

    private final InscriptionService inscriptionService;

    public InscriptionController(InscriptionService inscriptionService) {
        this.inscriptionService = inscriptionService;
    }

    @PostMapping("/inscription")
    public ResponseEntity<?> inscrire(@RequestBody InscriptionRequest request) {

        try {
            Etudiant etudiant = inscriptionService.inscrire(
                    request.prenom(),
                    request.nom(),
                    request.email(),
                    request.motDePasse(),
                    request.formationId()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(
                    new InscriptionResponse(
                            etudiant.getId(),
                            etudiant.getPrenom(),
                            etudiant.getNom(),
                            etudiant.getEmail()
                    )
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    public record InscriptionRequest(
            String prenom,
            String nom,
            String email,
            String motDePasse,
            Long formationId
    ) {}

    public record InscriptionResponse(
            Long id,
            String prenom,
            String nom,
            String email
    ) {}
}