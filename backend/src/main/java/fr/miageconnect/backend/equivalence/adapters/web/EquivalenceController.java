package fr.miageconnect.backend.equivalence.adapters.web;

import fr.miageconnect.backend.equivalence.application.FindEquivalentSubjects;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/subjects")
public class EquivalenceController {

    private final FindEquivalentSubjects findEquivalentSubjects;

    public EquivalenceController(FindEquivalentSubjects findEquivalentSubjects) {
        this.findEquivalentSubjects = findEquivalentSubjects;
    }

    @GetMapping("/{id}/equivalents")
    public List<EquivalentSubjectResponse> equivalents(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0.30") double minScore,
            @RequestParam(defaultValue = "10") int limit) {
        return findEquivalentSubjects.execute(id, minScore, limit).stream()
                .map(EquivalentSubjectResponse::from)
                .toList();
    }
}