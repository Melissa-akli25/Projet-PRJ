package fr.miageconnect.backend.equivalence.adapters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.miageconnect.backend.entity.Cours;
import fr.miageconnect.backend.entity.Universite;
import fr.miageconnect.backend.equivalence.domain.Subject;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

@DataJpaTest(properties = "spring.flyway.enabled=false")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaSubjectRepository.class)
class JpaSubjectRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private JpaSubjectRepository repository;

    private Cours creerCours(String nomUniversite, String titre) {
        Universite universite = new Universite();
        universite.setNom(nomUniversite);
        em.persist(universite);

        Cours cours = new Cours();
        cours.setUniversite(universite);
        cours.setTitre(titre);
        cours.setContenu("SQL modèle relationnel");
        cours.setEcts(6);
        em.persist(cours);

        em.flush();
        em.clear();
        return cours;
    }

    @Test
    void findByIdConvertitLeCoursEnSubject() {
        Cours cours = creerCours("Université Test", "Bases de données");

        Optional<Subject> resultat = repository.findById(cours.getId());

        assertTrue(resultat.isPresent());
        assertEquals("Bases de données", resultat.get().title());
        assertEquals("SQL modèle relationnel", resultat.get().content());
        assertEquals(6, resultat.get().ects());
        assertEquals(cours.getUniversite().getId(), resultat.get().universityId());
    }

    @Test
    void findByIdInconnuRetourneVide() {
        assertTrue(repository.findById(999999L).isEmpty());
    }

    @Test
    void findAllRetourneLesCoursEnregistres() {
        Cours cours = creerCours("Université Test", "Bases de données");

        List<Subject> resultats = repository.findAll();

        assertTrue(resultats.stream().anyMatch(s -> s.id().equals(cours.getId())));
    }
}