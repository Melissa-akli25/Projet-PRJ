package fr.miageconnect.backend.signalement.adapters;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Formation;
import fr.miageconnect.backend.entity.Signalement;
import fr.miageconnect.backend.entity.StatutSignalement;
import fr.miageconnect.backend.entity.Universite;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class SignalementJpaRepositoryIntegrationTest {

    @Autowired
    private SignalementJpaRepository signalementRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void findVisiblesParEtudiantRetourneTousLesPubliesEtUniquementSesBrouillons() {
        Etudiant auteur = creerEtudiant("auteur.signalement@example.test");
        Etudiant autreEtudiant = creerEtudiant("autre.signalement@example.test");

        Signalement publieParAuteur = creerSignalement(auteur, "Publié auteur", StatutSignalement.PUBLIE);
        Signalement publieParAutre = creerSignalement(autreEtudiant, "Publié autre", StatutSignalement.PUBLIE);
        Signalement brouillonAuteur = creerSignalement(auteur, "Brouillon auteur", StatutSignalement.BROUILLON);
        creerSignalement(autreEtudiant, "Brouillon autre", StatutSignalement.BROUILLON);
        entityManager.flush();

        List<Signalement> visibles = signalementRepository.findVisiblesParEtudiant(auteur.getId());

        assertThat(visibles).extracting(Signalement::getId)
                .containsExactlyInAnyOrder(publieParAuteur.getId(), publieParAutre.getId(), brouillonAuteur.getId());
    }

    @Test
    void findByIdForUpdateRetrouveLeSignalementDansUneTransaction() {
        Etudiant auteur = creerEtudiant("verrou.signalement@example.test");
        Signalement signalement = creerSignalement(auteur, "Signalement verrouillé", StatutSignalement.PUBLIE);
        entityManager.flush();

        var resultat = signalementRepository.findByIdForUpdate(signalement.getId());

        assertThat(resultat).isPresent();
        assertThat(resultat.orElseThrow().getId()).isEqualTo(signalement.getId());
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

    private Signalement creerSignalement(Etudiant auteur, String titre, StatutSignalement statut) {
        Signalement signalement = new Signalement();
        signalement.setAuteur(auteur);
        signalement.setTitre(titre);
        signalement.setDescription("Description de test");
        signalement.setStatut(statut);
        signalement.setDateCreation(LocalDateTime.now());
        signalement.setDatePublication(statut == StatutSignalement.PUBLIE ? LocalDateTime.now() : null);
        entityManager.persist(signalement);
        return signalement;
    }
}
