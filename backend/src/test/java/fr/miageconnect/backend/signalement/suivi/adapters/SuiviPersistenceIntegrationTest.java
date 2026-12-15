package fr.miageconnect.backend.signalement.suivi.adapters;

/*
 * Usage de l'IA : tests d'intégration générés par l'IA (Claude) sur le modèle de F7, relus par Hélios LOTT.
 */

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Formation;
import fr.miageconnect.backend.entity.Signalement;
import fr.miageconnect.backend.entity.SignalementHistorique;
import fr.miageconnect.backend.entity.SignalementSuivi;
import fr.miageconnect.backend.entity.StatutSignalement;
import fr.miageconnect.backend.entity.Universite;
import fr.miageconnect.backend.signalement.suivi.domain.AnalyseHistorique;
import fr.miageconnect.backend.signalement.suivi.domain.AnalyseurHistorique;
import fr.miageconnect.backend.signalement.suivi.domain.Motif;
import fr.miageconnect.backend.signalement.suivi.domain.MotifObligatoireException;
import fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class SuiviPersistenceIntegrationTest {

    private static final LocalDateTime DEBUT = LocalDateTime.of(2026, 12, 1, 9, 0);

    @Autowired
    private SignalementSuiviJpaRepository suiviRepository;

    @Autowired
    private SignalementHistoriqueJpaRepository historiqueRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void demarrerPuisChangerDeStatutEnregistreLeSuiviEtUnHistoriqueCoherent() {
        Etudiant auteur = creerEtudiant("suivi.auteur@example.test");
        Signalement signalement = creerSignalementPublie(auteur);
        SignalementSuivi suivi = demarrer(signalement, auteur);

        historiqueRepository.save(suivi.changerStatut(StatutSuivi.PRIS_EN_CHARGE, null, auteur, DEBUT.plusHours(24)));
        historiqueRepository.save(suivi.changerStatut(StatutSuivi.EN_TRAITEMENT, null, auteur, DEBUT.plusHours(54)));
        entityManager.flush();
        entityManager.clear();

        SignalementSuivi relu = suiviRepository.findById(signalement.getId()).orElseThrow();
        assertThat(relu.getStatut()).isEqualTo(StatutSuivi.EN_TRAITEMENT);
        assertThat(relu.getDateDernierChangement()).isEqualTo(DEBUT.plusHours(54));

        List<SignalementHistorique> historique = historiqueRepository.historiqueDe(signalement.getId());
        assertThat(historique).extracting(SignalementHistorique::getNouveauStatut)
                .containsExactly(StatutSuivi.SIGNALE, StatutSuivi.PRIS_EN_CHARGE, StatutSuivi.EN_TRAITEMENT);

        // Le journal relu depuis la base passe l'algorithme B sans incohérence
        AnalyseHistorique analyse = new AnalyseurHistorique().analyser(
                historique.stream().map(SuiviMapper::versDomaine).toList(),
                SuiviMapper.versInstant(DEBUT.plusHours(60)));
        assertThat(analyse.tempsParStatut().get(StatutSuivi.SIGNALE)).isEqualTo(Duration.ofHours(24));
        assertThat(analyse.tempsParStatut().get(StatutSuivi.PRIS_EN_CHARGE)).isEqualTo(Duration.ofHours(30));
    }

    @Test
    void historiqueTrieParDatePuisParIdentifiant() {
        Etudiant auteur = creerEtudiant("suivi.ordre@example.test");
        Signalement signalement = creerSignalementPublie(auteur);
        SignalementSuivi suivi = demarrer(signalement, auteur);
        historiqueRepository.save(suivi.changerStatut(StatutSuivi.PRIS_EN_CHARGE, null, auteur, DEBUT));
        historiqueRepository.save(suivi.changerStatut(StatutSuivi.RESOLU, null, auteur, DEBUT));
        entityManager.flush();

        assertThat(historiqueRepository.historiqueDe(signalement.getId()))
                .extracting(SignalementHistorique::getNouveauStatut)
                .containsExactly(StatutSuivi.SIGNALE, StatutSuivi.PRIS_EN_CHARGE, StatutSuivi.RESOLU);
    }

    @Test
    void uneDateQuiReculeEstRemplaceeParLaDateDuDernierChangement() {
        Etudiant auteur = creerEtudiant("suivi.horloge@example.test");
        SignalementSuivi suivi = demarrer(creerSignalementPublie(auteur), auteur);

        SignalementHistorique entree = suivi.changerStatut(StatutSuivi.PRIS_EN_CHARGE, null, auteur, DEBUT.minusHours(1));

        assertThat(entree.getDateChangement()).isEqualTo(DEBUT);
        assertThat(suivi.getDateDernierChangement()).isEqualTo(DEBUT);
    }

    @Test
    void unRejetSansMotifEstRefuseAvantToutEnregistrement() {
        Etudiant auteur = creerEtudiant("suivi.motif@example.test");
        SignalementSuivi suivi = demarrer(creerSignalementPublie(auteur), auteur);

        assertThatThrownBy(() -> suivi.changerStatut(StatutSuivi.REJETE, null, auteur, DEBUT.plusHours(1)))
                .isInstanceOf(MotifObligatoireException.class);
        SignalementHistorique rejet = suivi.changerStatut(StatutSuivi.REJETE,
                new Motif("Doublon du signalement 4"), auteur, DEBUT.plusHours(1));
        assertThat(rejet.getMotif()).isEqualTo("Doublon du signalement 4");
    }

    @Test
    void candidatsStagnationRespecteLaDateLimiteDeChaqueStatut() {
        Etudiant auteur = creerEtudiant("suivi.stagnation@example.test");
        LocalDateTime maintenant = LocalDateTime.of(2026, 12, 14, 12, 0);

        SignalementSuivi signaleAncien = demarrerLe(creerSignalementPublie(auteur), auteur, maintenant.minusDays(6));
        SignalementSuivi signaleRecent = demarrerLe(creerSignalementPublie(auteur), auteur, maintenant.minusDays(1));
        SignalementSuivi enTraitement = demarrerLe(creerSignalementPublie(auteur), auteur, maintenant.minusDays(20));
        historiqueRepository.save(enTraitement.changerStatut(StatutSuivi.PRIS_EN_CHARGE, null, auteur, maintenant.minusDays(19)));
        historiqueRepository.save(enTraitement.changerStatut(StatutSuivi.EN_TRAITEMENT, null, auteur, maintenant.minusDays(12)));
        SignalementSuivi resolu = demarrerLe(creerSignalementPublie(auteur), auteur, maintenant.minusDays(40));
        historiqueRepository.save(resolu.changerStatut(StatutSuivi.PRIS_EN_CHARGE, null, auteur, maintenant.minusDays(39)));
        historiqueRepository.save(resolu.changerStatut(StatutSuivi.RESOLU, null, auteur, maintenant.minusDays(38)));
        entityManager.flush();

        List<SignalementSuivi> candidats = suiviRepository.candidatsStagnation(
                maintenant.minusDays(3), maintenant.minusDays(5), maintenant.minusDays(10));

        assertThat(candidats).extracting(SignalementSuivi::getSignalementId)
                .containsExactlyInAnyOrder(signaleAncien.getSignalementId(), enTraitement.getSignalementId())
                .doesNotContain(signaleRecent.getSignalementId(), resolu.getSignalementId());
    }

    @Test
    void findByIdForUpdateRetrouveLeSuivi() {
        Etudiant auteur = creerEtudiant("suivi.verrou@example.test");
        SignalementSuivi suivi = demarrer(creerSignalementPublie(auteur), auteur);
        entityManager.flush();

        assertThat(suiviRepository.findByIdForUpdate(suivi.getSignalementId())).isPresent();
    }

    // ------------------------------------------------------------------ outils

    private SignalementSuivi demarrer(Signalement signalement, Etudiant auteur) {
        return demarrerLe(signalement, auteur, DEBUT);
    }

    private SignalementSuivi demarrerLe(Signalement signalement, Etudiant auteur, LocalDateTime date) {
        SignalementSuivi suivi = suiviRepository.save(SignalementSuivi.demarrer(signalement, date));
        historiqueRepository.save(SignalementHistorique.premiereEntree(signalement, auteur, date));
        return suivi;
    }

    private Signalement creerSignalementPublie(Etudiant auteur) {
        Signalement signalement = new Signalement();
        signalement.setAuteur(auteur);
        signalement.setTitre("Salle de travail fermée");
        signalement.setDescription("La bibliothèque est fermée pendant le blocage.");
        signalement.setStatut(StatutSignalement.PUBLIE);
        signalement.setDateCreation(DEBUT.minusHours(1));
        signalement.setDatePublication(DEBUT);
        entityManager.persist(signalement);
        return signalement;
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
