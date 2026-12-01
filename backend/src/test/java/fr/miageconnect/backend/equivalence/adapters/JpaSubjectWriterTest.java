package fr.miageconnect.backend.equivalence.adapters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.miageconnect.backend.entity.Cours;
import fr.miageconnect.backend.entity.Universite;
import fr.miageconnect.backend.equivalence.domain.Subject;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

@DataJpaTest(properties = "spring.flyway.enabled=false")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaSubjectWriter.class)
class JpaSubjectWriterTest {

    @Autowired
    private JpaSubjectWriter writer;

    @Autowired
    private TestEntityManager entityManager;

    private Universite universiteEnBase() {
        Universite universite = new Universite();
        universite.setNom("Université de test");
        universite.setVille("Nanterre");
        return entityManager.persistAndFlush(universite);
    }

    @Test
    void universityExistsRetourneTrueQuandElleExiste() {
        Universite universite = universiteEnBase();

        assertTrue(writer.universityExists(universite.getId()));
    }

    @Test
    void universityExistsRetourneFalseQuandElleNExistePas() {
        assertFalse(writer.universityExists(999_999L));
    }

    @Test
    void creeLeCoursRattacheALUniversite() {
        Universite universite = universiteEnBase();

        Subject subject = writer.create("Bases de données", "SQL modèle relationnel", 6, universite.getId());

        assertNotNull(subject.id());
        assertEquals(universite.getId(), subject.universityId());

        entityManager.flush();
        entityManager.clear();

        Cours cours = entityManager.find(Cours.class, subject.id());
        assertEquals("Bases de données", cours.getTitre());
        assertEquals("SQL modèle relationnel", cours.getContenu());
        assertEquals(6, cours.getEcts());
        assertEquals(universite.getId(), cours.getUniversite().getId());
    }
}