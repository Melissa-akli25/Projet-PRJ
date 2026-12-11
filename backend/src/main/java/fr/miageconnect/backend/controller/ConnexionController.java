package fr.miageconnect.backend.controller;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.service.ConnexionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class ConnexionController {

    private final ConnexionService connexionService;

    public ConnexionController(ConnexionService connexionService) {
        this.connexionService = connexionService;
    }

    @PostMapping("/connexion")
    public ResponseEntity<?> connecter(@RequestBody ConnexionRequest request) {
        try {
            Etudiant etudiant = connexionService.connecter(
                    request.email(),
                    request.motDePasse()
            );

            return ResponseEntity.ok(
                    new ConnexionResponse(
                            etudiant.getId(),
                            etudiant.getPrenom(),
                            etudiant.getNom(),
                            etudiant.getEmail()
                    )
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    public record ConnexionRequest(String email, String motDePasse) {}

    public record ConnexionResponse(
            Long id,
            String prenom,
            String nom,
            String email
    ) {}

    public record ErrorResponse(String message) {}
}