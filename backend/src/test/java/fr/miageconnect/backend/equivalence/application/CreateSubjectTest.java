package fr.miageconnect.backend.equivalence.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.miageconnect.backend.equivalence.domain.Subject;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

public class CreateSubjectTest {

    
    private static class FakeSubjectWriter implements SubjectWriter {
        private final Set<Long> universites;
        private final List<Subject> creees = new ArrayList<>();

        FakeSubjectWriter(Set<Long> universites) {
            this.universites = universites;
        }

        @Override
        public boolean universityExists(Long universityId) {
            return universites.contains(universityId);
        }

        @Override
        public Subject create(String title, String content, int ects, Long universityId) {
            Subject subject = new Subject((long) (creees.size() + 1), title, content, ects, universityId);
            creees.add(subject);
            return subject;
        }
    }

    @Test
    void creeLaMatiereQuandLUniversiteExiste() {
        FakeSubjectWriter writer = new FakeSubjectWriter(Set.of(10L));
        CreateSubject useCase = new CreateSubject(writer);

        Subject resultat = useCase.execute("Bases de données", "SQL modèle relationnel", 6, 10L);

        assertEquals(1L, resultat.id());
        assertEquals("Bases de données", resultat.title());
        assertEquals("SQL modèle relationnel", resultat.content());
        assertEquals(6, resultat.ects());
        assertEquals(10L, resultat.universityId());
        assertEquals(1, writer.creees.size());
    }

    @Test
    void universiteInconnueLeveUneExceptionSansRienCreer() {
        FakeSubjectWriter writer = new FakeSubjectWriter(Set.of(10L));
        CreateSubject useCase = new CreateSubject(writer);

        assertThrows(UniversityNotFoundException.class, () -> useCase.execute("Bases de données", "SQL", 6, 99L));

        assertTrue(writer.creees.isEmpty());
    }
}