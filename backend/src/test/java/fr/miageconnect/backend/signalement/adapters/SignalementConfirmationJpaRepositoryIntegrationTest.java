package fr.miageconnect.backend.signalement.adapters;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Formation;
import fr.miageconnect.backend.entity.Signalement;
import fr.miageconnect.backend.entity.SignalementConfirmation;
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

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class SignalementConfirmationJpaRepositoryIntegrationTest {

    @Autowired
    private SignalementConfirmationJpaRepository confirmationRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void lesMethodesDeConfirmationNeRetiennentQueLesConfirmationsActives() {
        Etudiant auteur = creerEtudiant("auteur.confirmation@example.test");
        Etudiant confirmateur = creerEtudiant("confirmateur@example.test");
        Signalement signalement = creerSignalement(auteur);

        SignalementConfirmation active = creerConfirmation(signalement, confirmateur, null);
        creerConfirmation(signalement, auteur, LocalDateTime.now());
        entityManager.flush();

        assertThat(confirmationRepository.existsBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(
                signalement.getId(), confirmateur.getId())).isTrue();
        assertThat(confirmationRepository.existsBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(
                signalement.getId(), auteur.getId())).isFalse();
        assertThat(confirmationRepository.findBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(
                signalement.getId(), confirmateur.getId())).contains(active);
        assertThat(confirmationRepository.findBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(
                signalement.getId(), auteur.getId())).isEmpty();
        assertThat(confirmationRepository.countBySignalement_IdAndDateRetraitIsNull(signalement.getId()))
                .isEqualTo(1);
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

    private Signalement creerSignalement(Etudiant auteur) {
        Signalement signalement = new Signalement();
        signalement.setAuteur(auteur);
        signalement.setTitre("Blocage de test");
        signalement.setDescription("Description de test");
        signalement.setStatut(StatutSignalement.PUBLIE);
        signalement.setDateCreation(LocalDateTime.now());
        signalement.setDatePublication(LocalDateTime.now());
        entityManager.persist(signalement);
        return signalement;
    }

    private SignalementConfirmation creerConfirmation(
            Signalement signalement, Etudiant etudiant, LocalDateTime dateRetrait) {
        SignalementConfirmation confirmation = new SignalementConfirmation();
        confirmation.setSignalement(signalement);
        confirmation.setEtudiant(etudiant);
        confirmation.setDateConfirmation(LocalDateTime.now());
        confirmation.setDateRetrait(dateRetrait);
        entityManager.persist(confirmation);
        return confirmation;
    }
}
