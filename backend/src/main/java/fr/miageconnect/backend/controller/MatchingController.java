package fr.miageconnect.backend.controller;

import fr.miageconnect.backend.matching.MatchingService;
import fr.miageconnect.backend.matching.MatchingResult;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/matching")
public class MatchingController {

    private final MatchingService matchingService;

    public MatchingController(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @GetMapping("/{etudiantId}")
    public List<MatchingResult> trouverMatchs(
            @PathVariable Long etudiantId) {

        return matchingService.trouverMeilleursMatchs(etudiantId);
    }
}