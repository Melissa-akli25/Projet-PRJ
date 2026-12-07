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

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Deque;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class SignalementConfirmationUniciteIntegrationTest {

    @Autowired
    private SignalementConfirmationJpaRepository confirmationRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void refuseDeuxConfirmationsActivesPourLeMemeEtudiantEtSignalement() {
        Etudiant auteur = creerEtudiant("auteur.doublon@example.test");
        Etudiant confirmateur = creerEtudiant("confirmateur.doublon@example.test");
        Signalement signalement = creerSignalement(auteur);

        entityManager.persist(creerConfirmation(signalement, confirmateur, null));
        entityManager.flush();

        assertThatThrownBy(() -> {
            entityManager.persist(creerConfirmation(signalement, confirmateur, null));
            entityManager.flush();
        })
                .satisfies(this::verifierViolationIndexUniqueMySql);
    }

    @Test
    void autoriseUneNouvelleConfirmationApresRetraitEtConserveLHistorique() {
        Etudiant auteur = creerEtudiant("auteur.reconfirmation@example.test");
        Etudiant confirmateur = creerEtudiant("confirmateur.reconfirmation@example.test");
        Signalement signalement = creerSignalement(auteur);
        SignalementConfirmation ancienne = creerConfirmation(signalement, confirmateur, null);
        entityManager.persist(ancienne);
        entityManager.flush();

        ancienne.setDateRetrait(LocalDateTime.now());
        entityManager.flush();

        SignalementConfirmation nouvelle = creerConfirmation(signalement, confirmateur, null);
        entityManager.persist(nouvelle);
        entityManager.flush();

        assertThat(confirmationRepository.findAll())
                .filteredOn(confirmation -> confirmation.getSignalement().getId().equals(signalement.getId()))
                .hasSize(2);
        assertThat(ancienne.getDateRetrait()).isNotNull();
        assertThat(nouvelle.getDateRetrait()).isNull();
        assertThat(confirmationRepository.countBySignalement_IdAndDateRetraitIsNull(signalement.getId()))
                .isEqualTo(1);
    }

    @Test
    void autoriseDeuxEtudiantsDifferentsPourLeMemeSignalement() {
        Etudiant auteur = creerEtudiant("auteur.confirmations-distinctes@example.test");
        Etudiant premierConfirmateur = creerEtudiant("premier.confirmateur@example.test");
        Etudiant secondConfirmateur = creerEtudiant("second.confirmateur@example.test");
        Signalement signalement = creerSignalement(auteur);

        entityManager.persist(creerConfirmation(signalement, premierConfirmateur, null));
        entityManager.persist(creerConfirmation(signalement, secondConfirmateur, null));
        entityManager.flush();

        assertThat(confirmationRepository.countBySignalement_IdAndDateRetraitIsNull(signalement.getId()))
                .isEqualTo(2);
    }

    private void verifierViolationIndexUniqueMySql(Throwable exception) {
        Deque<Throwable> aVerifier = new ArrayDeque<>();
        aVerifier.add(exception);
        while (!aVerifier.isEmpty()) {
            Throwable courant = aVerifier.removeFirst();
            if (courant instanceof SQLException sqlException
                    && sqlException.getErrorCode() == 1062
                    && sqlException.getMessage().contains("uq_signalement_confirmation_active")) {
                return;
            }
            if (courant.getCause() != null && courant.getCause() != courant) {
                aVerifier.addLast(courant.getCause());
            }
            if (courant instanceof SQLException sqlException) {
                for (SQLException suivante = sqlException.getNextException();
                     suivante != null;
                     suivante = suivante.getNextException()) {
                    aVerifier.addLast(suivante);
                }
            }
        }
        throw new AssertionError("Le flush doit échouer sur l'index unique MySQL "
                + "uq_signalement_confirmation_active", exception);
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
        return confirmation;
    }
}
