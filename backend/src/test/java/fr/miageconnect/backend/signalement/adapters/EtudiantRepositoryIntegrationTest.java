package fr.miageconnect.backend.signalement.adapters;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Formation;
import fr.miageconnect.backend.entity.Universite;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class EtudiantRepositoryIntegrationTest {

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void findByIdRetrouveUnEtudiantExistant() {
        Etudiant etudiant = creerEtudiant("existant.etudiant@example.test");
        entityManager.flush();

        assertThat(etudiantRepository.findById(etudiant.getId()))
                .isPresent()
                .get()
                .extracting(Etudiant::getEmail)
                .isEqualTo("existant.etudiant@example.test");
    }

    @Test
    void findByIdRetourneUnResultatVidePourUnIdentifiantAbsent() {
        assertThat(etudiantRepository.findById(Long.MAX_VALUE)).isEmpty();
    }

    private Etudiant creerEtudiant(String email) {
        Universite universite = new Universite();
        universite.setNom("Université de test");
        universite.setVille("Paris");
        entityManager.persist(universite);

        Formation formation = new Formation();
        formation.setNom("MIAGE");
        formation.setNiveau("M1");
        formation.setUniversite(universite);
        entityManager.persist(formation);

        Etudiant etudiant = new Etudiant();
        etudiant.setPrenom("Test");
        etudiant.setNom("Étudiant");
        etudiant.setEmail(email);
        etudiant.setActif(true);
        etudiant.setFormation(formation);
        entityManager.persist(etudiant);
        return etudiant;
    }
}
