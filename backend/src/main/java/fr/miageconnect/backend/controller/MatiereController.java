package fr.miageconnect.backend.controller;

import fr.miageconnect.backend.entity.Matiere;
import fr.miageconnect.backend.repository.MatiereRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/matieres")
@CrossOrigin(origins = "http://localhost:5173")
public class MatiereController {

    private final MatiereRepository matiereRepository;

    public MatiereController(MatiereRepository matiereRepository) {
        this.matiereRepository = matiereRepository;
    }

    @GetMapping
    public List<Matiere> obtenirToutesLesMatieres() {
        return matiereRepository.findAll();
    }
}