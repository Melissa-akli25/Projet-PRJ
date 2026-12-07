package fr.miageconnect.backend.equivalence.application;

import fr.miageconnect.backend.equivalence.domain.SimilarityCalculator;
import fr.miageconnect.backend.equivalence.domain.SimilarityScore;
import fr.miageconnect.backend.equivalence.domain.Subject;
import fr.miageconnect.backend.equivalence.domain.SubjectMatch;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SearchEquivalentSubjectsByText {

    private final SubjectRepository repository;

    public SearchEquivalentSubjectsByText(SubjectRepository repository) {
        this.repository = repository;
    }

    public List<SubjectMatch> execute(String title, String content, Long sourceUniversityId, double minScore, int limit) {
        List<Subject> toutes = repository.findAll();

        List<String> corpus = new ArrayList<>(toutes.stream().map(Subject::content).toList());
        corpus.add(content);

        return toutes.stream()
                .filter(candidate -> candidate.universityId() != null
                        && !candidate.universityId().equals(sourceUniversityId))
                .map(candidate -> new SubjectMatch(candidate, score(title, content, candidate, corpus)))
                .filter(match -> match.score().value() >= minScore)
                .sorted(Comparator.comparingDouble((SubjectMatch m) -> m.score().value()).reversed())
                .limit(limit)
                .toList();
    }

    private SimilarityScore score(String title, String content, Subject candidate, List<String> corpus) {
        SimilarityScore titre = SimilarityCalculator.dice(title, candidate.title());
        SimilarityScore contenu = SimilarityCalculator.cosine(content, candidate.content(), corpus);
        return SimilarityCalculator.combine(contenu, titre);
    }
}
