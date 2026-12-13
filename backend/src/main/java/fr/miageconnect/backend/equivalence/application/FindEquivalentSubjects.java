package fr.miageconnect.backend.equivalence.application;

import fr.miageconnect.backend.equivalence.domain.SimilarityCalculator;
import fr.miageconnect.backend.equivalence.domain.SimilarityScore;
import fr.miageconnect.backend.equivalence.domain.Subject;
import fr.miageconnect.backend.equivalence.domain.SubjectMatch;

import java.util.Comparator;
import java.util.List;

public class FindEquivalentSubjects {

    private final SubjectRepository repository;

    public FindEquivalentSubjects(SubjectRepository repository) {
        this.repository = repository;
    }

    public List<SubjectMatch> execute(Long subjectId, double minScore, int limit) {
        Subject source = repository.findById(subjectId).orElseThrow(() -> new SubjectNotFoundException(subjectId));

        List<Subject> toutes = repository.findAll();
        List<String> corpus = toutes.stream().map(Subject::content).toList();

        return toutes.stream()
                .filter(candidate -> !candidate.id().equals(source.id()))
                .filter(candidate -> !candidate.universityId().equals(source.universityId()))
                .map(candidate -> new SubjectMatch(candidate, score(source, candidate, corpus)))
                .filter(match -> match.score().value() >= minScore)
                .sorted(Comparator.comparingDouble((SubjectMatch m) -> m.score().value()).reversed())
                .limit(limit)
                .toList();
    }

    private SimilarityScore score(Subject a, Subject b, List<String> corpus) {
        SimilarityScore titre = SimilarityCalculator.dice(a.title(), b.title());
        SimilarityScore contenu = SimilarityCalculator.cosine(a.content(), b.content(), corpus);
        return SimilarityCalculator.combine(contenu, titre);
    }
}