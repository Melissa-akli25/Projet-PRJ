package fr.miageconnect.backend.signalement.suivi.adapters.web;

/*
 * Usage de l'IA : code technique généré par l'IA (Claude) sur le modèle de F7, relu par Hélios LOTT.
 */

import fr.miageconnect.backend.signalement.suivi.application.SuiviSignalementService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API REST de F10. Comme dans F7, l'étudiant qui agit est identifié par le paramètre etudiantId. */
@RestController
@RequestMapping("/api/v1/signalements")
public class SuiviSignalementController {

    private final SuiviSignalementService service;

    public SuiviSignalementController(SuiviSignalementService service) {
        this.service = service;
    }

    @GetMapping("/{id}/suivi")
    public SuiviResponse consulter(@PathVariable Long id) {
        return SuiviResponse.depuis(service.consulter(id));
    }

    @PatchMapping("/{id}/suivi")
    public SuiviResponse changerStatut(@PathVariable Long id,
                                       @RequestParam Long etudiantId,
                                       @Valid @RequestBody ChangerStatutSuiviRequest requete) {
        return SuiviResponse.depuis(service.changerStatut(id, etudiantId, requete.statut(), requete.motif()));
    }

    @GetMapping("/stagnants")
    public List<StagnationResponse> stagnants() {
        return service.stagnants().stream().map(StagnationResponse::depuis).toList();
    }
}
