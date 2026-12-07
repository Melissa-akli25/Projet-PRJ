package fr.miageconnect.backend.signalement.adapters.web;

import fr.miageconnect.backend.entity.Signalement;
import fr.miageconnect.backend.signalement.application.SignalementConfirmationService;
import fr.miageconnect.backend.signalement.application.SignalementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.List;

@RestController
@RequestMapping("/api/v1/signalements")
public class SignalementController {

    private final SignalementService signalementService;
    private final SignalementConfirmationService signalementConfirmationService;

    public SignalementController(
            SignalementService signalementService,
            SignalementConfirmationService signalementConfirmationService) {
        this.signalementService = signalementService;
        this.signalementConfirmationService = signalementConfirmationService;
    }

    @PostMapping
    public ResponseEntity<SignalementResponse> creerSignalement(
            @Valid @RequestBody CreerSignalementRequest request) {
        Signalement signalement = signalementService.creerSignalement(
                request.etudiantId(), request.titre(), request.description(), request.statut());

        return ResponseEntity.status(HttpStatus.CREATED).body(convertirEnResponse(signalement, 0, false));
    }

    @GetMapping
    public List<SignalementResponse> listerSignalementsVisibles(
            @RequestParam Long etudiantId) {
        return signalementService.listerSignalementsVisibles(etudiantId).stream()
                .map(signalement -> {
                    long nombreConfirmationsActives =
                            signalementConfirmationService.compterConfirmationsActives(signalement.getId());
                    boolean estAuteur = signalement.getAuteur().getId().equals(etudiantId);
                    boolean confirmationActiveParEtudiant = !estAuteur
                            && signalementConfirmationService.aConfirmationActive(signalement.getId(), etudiantId);
                    return convertirEnResponse(
                            signalement,
                            nombreConfirmationsActives,
                            confirmationActiveParEtudiant);
                })
                .toList();
    }

    @PatchMapping("/{id}/publication")
    public ResponseEntity<SignalementResponse> publierBrouillon(
            @PathVariable Long id,
            @RequestParam Long etudiantId) {
        Signalement signalement = signalementService.publierBrouillon(id, etudiantId);
        long nombreConfirmationsActives =
                signalementConfirmationService.compterConfirmationsActives(signalement.getId());

        return ResponseEntity.ok(convertirEnResponse(signalement, nombreConfirmationsActives, false));
    }

    @PostMapping("/{id}/confirmations")
    public ResponseEntity<Void> confirmer(
            @PathVariable Long id,
            @RequestParam Long etudiantId) {
        signalementConfirmationService.confirmer(id, etudiantId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{id}/confirmations")
    public ResponseEntity<Void> retirerConfirmation(
            @PathVariable Long id,
            @RequestParam Long etudiantId) {
        signalementConfirmationService.retirerConfirmation(id, etudiantId);
        return ResponseEntity.noContent().build();
    }

    private SignalementResponse convertirEnResponse(
            Signalement signalement,
            long nombreConfirmationsActives,
            boolean confirmationActiveParEtudiant) {
        return new SignalementResponse(
                signalement.getId(),
                signalement.getAuteur().getId(),
                signalement.getTitre(),
                signalement.getDescription(),
                signalement.getStatut(),
                signalement.getDateCreation(),
                signalement.getDatePublication(),
                nombreConfirmationsActives,
                confirmationActiveParEtudiant);
    }
}
