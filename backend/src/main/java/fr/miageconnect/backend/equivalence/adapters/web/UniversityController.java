package fr.miageconnect.backend.equivalence.adapters.web;

import fr.miageconnect.backend.equivalence.adapters.UniversiteJpaRepository;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/universities")
public class UniversityController {

    private final UniversiteJpaRepository repository;

    public UniversityController(UniversiteJpaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<UniversityResponse> list() {
        return repository.findAll().stream()
                .map(UniversityResponse::from)
                .toList();
    }
}