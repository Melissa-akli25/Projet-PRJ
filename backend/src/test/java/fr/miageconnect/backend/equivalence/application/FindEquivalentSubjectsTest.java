package fr.miageconnect.backend.equivalence.application;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.miageconnect.backend.equivalence.domain.Subject;
import fr.miageconnect.backend.equivalence.domain.SubjectMatch;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

public class FindEquivalentSubjectsTest {

    // Faux repository : il garde les matières en mémoire, sans base de données
    private static class FakeSubjectRepository implements SubjectRepository {
        private final List<Subject> subjects;

        FakeSubjectRepository(List<Subject> subjects) {
            this.subjects = subjects;
        }

        @Override
        public Optional<Subject> findById(Long id) {
            return subjects.stream().filter(s -> s.id().equals(id)).findFirst();
        }

        @Override
        public List<Subject> findAll() {
            return subjects;
        }
    }

    private static final Subject SOURCE = new Subject(1L, "Bases de données", "SQL modèle relationnel normalisation", 6, 10L);

    private static final Subject MEME_UNIVERSITE = new Subject(2L, "Bases de données", "SQL modèle relationnel normalisation", 6, 10L);

    private static final Subject AUTRE_UNIVERSITE = new Subject(3L, "Base de donnees", "SQL modèle relationnel jointures", 6, 20L);

    private final FindEquivalentSubjects service = new FindEquivalentSubjects(new FakeSubjectRepository(List.of(SOURCE, MEME_UNIVERSITE, AUTRE_UNIVERSITE)));

    @Test
    void matiereInconnueLeveUneException() {
        assertThrows(SubjectNotFoundException.class, () -> service.execute(99L, 0.3, 10));
    }

    @Test
    void exclutLesMatieresDeLaMemeUniversite() {
        List<SubjectMatch> resultats = service.execute(1L, 0.0, 10);

        assertEquals(1, resultats.size());
        assertEquals(AUTRE_UNIVERSITE, resultats.get(0).subject());
    }
}