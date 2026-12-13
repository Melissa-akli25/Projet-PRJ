package fr.miageconnect.backend.equivalence.adapters.web;

import fr.miageconnect.backend.equivalence.application.FindEquivalentSubjects;
import fr.miageconnect.backend.equivalence.application.SearchEquivalentSubjectsByText;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/subjects")
public class EquivalenceController {

    private static final double MIN_SCORE_PAR_DEFAUT = 0.30;
    private static final int LIMITE_PAR_DEFAUT = 10;

    private final FindEquivalentSubjects findEquivalentSubjects;
    private final SearchEquivalentSubjectsByText searchEquivalentSubjectsByText;

    public EquivalenceController(FindEquivalentSubjects findEquivalentSubjects, SearchEquivalentSubjectsByText searchEquivalentSubjectsByText) {
        this.findEquivalentSubjects = findEquivalentSubjects;
        this.searchEquivalentSubjectsByText = searchEquivalentSubjectsByText;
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

    @PostMapping("/equivalents/search")
    public List<EquivalentSubjectResponse> search(@Valid @RequestBody SearchEquivalentsRequest request) {
        double minScore = request.minScore() != null ? request.minScore() : MIN_SCORE_PAR_DEFAUT;
        int limit = request.limit() != null ? request.limit() : LIMITE_PAR_DEFAUT;

        return searchEquivalentSubjectsByText.execute(
                        request.title(), request.content(), request.sourceUniversityId(), minScore, limit).stream()
                .map(EquivalentSubjectResponse::from)
                .toList();
    }
}
