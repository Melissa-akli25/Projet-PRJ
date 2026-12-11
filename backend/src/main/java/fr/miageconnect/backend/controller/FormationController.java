package fr.miageconnect.backend.controller;

import fr.miageconnect.backend.repository.FormationRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RestController
@RequestMapping("/api/formations")
@CrossOrigin(origins = "http://localhost:5173")
public class FormationController {

    private final FormationRepository formationRepository;

    public FormationController(FormationRepository formationRepository) {
        this.formationRepository = formationRepository;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<FormationResponse> getFormations() {
        return formationRepository.findAll().stream()
            .map(f -> new FormationResponse(
                f.getId(),
                f.getNom(),
                f.getNiveau(),
                f.getUniversite().getNom()
            ))
            .toList();
    }

    public record FormationResponse(
        Long id,
        String nom,
        String niveau,
        String universite
    ) {}
}