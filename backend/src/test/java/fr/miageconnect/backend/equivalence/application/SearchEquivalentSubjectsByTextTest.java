package fr.miageconnect.backend.equivalence.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.miageconnect.backend.equivalence.domain.Subject;
import fr.miageconnect.backend.equivalence.domain.SubjectMatch;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

public class SearchEquivalentSubjectsByTextTest {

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

    private static final String TITRE_SAISI = "Bases de données";
    private static final String CONTENU_SAISI = "SQL modèle relationnel normalisation";

    private static final Subject PROCHE = new Subject(1L, "Bases de données", "SQL modèle relationnel normalisation", 6, 10L);

    private static final Subject LOIN = new Subject(2L, "Algèbre", "matrices vecteurs", 6, 20L);

    private static SearchEquivalentSubjectsByText serviceAvec(Subject... subjects) {
        return new SearchEquivalentSubjectsByText(new FakeSubjectRepository(List.of(subjects)));
    }

    @Test
    void trieLesResultatsParScoreDecroissant() {
        List<SubjectMatch> resultats = serviceAvec(LOIN, PROCHE).execute(TITRE_SAISI, CONTENU_SAISI, 99L, 0.0, 10);

        assertEquals(2, resultats.size());
        assertEquals(PROCHE, resultats.get(0).subject());
        assertEquals(LOIN, resultats.get(1).subject());
    }

    @Test
    void exclutLesMatieresDeLaMemeUniversiteEtCellesSansUniversite() {
        Subject universiteInconnue = new Subject(3L, "Bases de données", "SQL modèle relationnel normalisation", 6, null);

        List<SubjectMatch> resultats = serviceAvec(PROCHE, LOIN, universiteInconnue)
                .execute(TITRE_SAISI, CONTENU_SAISI, 10L, 0.0, 10);

        assertEquals(1, resultats.size());
        assertEquals(LOIN, resultats.get(0).subject());
    }

    @Test
    void exclutLesMatieresSousLeScoreMinimum() {
        SearchEquivalentSubjectsByText service = serviceAvec(PROCHE);
        double score = service.execute(TITRE_SAISI, CONTENU_SAISI, 99L, 0.0, 10).get(0).score().value();

        assertEquals(1, service.execute(TITRE_SAISI, CONTENU_SAISI, 99L, score, 10).size());
        assertEquals(0, service.execute(TITRE_SAISI, CONTENU_SAISI, 99L, score + 0.01, 10).size());
    }

    @Test
    void limiteLeNombreDeResultats() {
        SearchEquivalentSubjectsByText service = serviceAvec(PROCHE, LOIN);

        assertEquals(2, service.execute(TITRE_SAISI, CONTENU_SAISI, 99L, 0.0, 10).size());
        assertEquals(1, service.execute(TITRE_SAISI, CONTENU_SAISI, 99L, 0.0, 1).size());
    }

    @Test
    void retourneUneListeVideSiLaBaseEstVide() {
        assertEquals(0, serviceAvec().execute(TITRE_SAISI, CONTENU_SAISI, 99L, 0.0, 10).size());
    }
}
