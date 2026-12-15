package fr.miageconnect.backend.signalement.suivi.application;

/*
 * Usage de l'IA : tests générés par l'IA (Claude) sur le modèle de SignalementServiceTest (F7), relus par Hélios LOTT.
 */

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Signalement;
import fr.miageconnect.backend.entity.SignalementHistorique;
import fr.miageconnect.backend.entity.SignalementSuivi;
import fr.miageconnect.backend.entity.StatutSignalement;
import fr.miageconnect.backend.signalement.adapters.EtudiantRepository;
import fr.miageconnect.backend.signalement.adapters.SignalementJpaRepository;
import fr.miageconnect.backend.signalement.application.EtudiantIntrouvableException;
import fr.miageconnect.backend.signalement.application.SignalementIntrouvableException;
import fr.miageconnect.backend.signalement.application.SignalementNonPublieException;
import fr.miageconnect.backend.signalement.suivi.adapters.SignalementHistoriqueJpaRepository;
import fr.miageconnect.backend.signalement.suivi.adapters.SignalementSuiviJpaRepository;
import fr.miageconnect.backend.signalement.suivi.domain.MotifObligatoireException;
import fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi;
import fr.miageconnect.backend.signalement.suivi.domain.TransitionSuiviInterditeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SuiviSignalementServiceTest {

    private static final ZoneId FUSEAU = ZoneId.systemDefault();
    private static final LocalDateTime PUBLICATION = LocalDateTime.of(2026, 12, 1, 9, 0);
    private static final LocalDateTime MAINTENANT = LocalDateTime.of(2026, 12, 3, 9, 0);

    @Mock
    private SignalementJpaRepository signalementRepository;
    @Mock
    private EtudiantRepository etudiantRepository;
    @Mock
    private SignalementSuiviJpaRepository suiviRepository;
    @Mock
    private SignalementHistoriqueJpaRepository historiqueRepository;

    private SuiviSignalementService service;
    private Etudiant auteur;
    private Signalement signalement;

    @BeforeEach
    void initialiser() {
        Clock horloge = Clock.fixed(MAINTENANT.atZone(FUSEAU).toInstant(), FUSEAU);
        service = new SuiviSignalementService(signalementRepository, etudiantRepository,
                suiviRepository, historiqueRepository, horloge);
        auteur = etudiant(10L);
        signalement = signalement(5L, auteur, StatutSignalement.PUBLIE);
    }

    // ------------------------------------------------------------------ consulter

    @Test
    void consulterUnSignalementInconnuLeveSignalementIntrouvable() {
        when(signalementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(SignalementIntrouvableException.class, () -> service.consulter(99L));
    }

    @Test
    void consulterUnBrouillonEstRefuseSansDemarrerDeSuivi() {
        Signalement brouillon = signalement(6L, auteur, StatutSignalement.BROUILLON);
        when(signalementRepository.findById(6L)).thenReturn(Optional.of(brouillon));

        assertThrows(SignalementNonPublieException.class, () -> service.consulter(6L));
        verify(suiviRepository, never()).save(any());
    }

    @Test
    void premiereConsultationDemarreLeSuiviALaDateDePublication() {
        when(signalementRepository.findById(5L)).thenReturn(Optional.of(signalement));
        when(signalementRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(signalement));
        when(suiviRepository.findById(5L)).thenReturn(Optional.empty());
        when(suiviRepository.save(any(SignalementSuivi.class))).thenAnswer(appel -> appel.getArgument(0));
        SignalementHistorique premiere = avecId(SignalementHistorique.premiereEntree(signalement, auteur, PUBLICATION), 1L);
        when(historiqueRepository.historiqueDe(5L)).thenReturn(List.of(premiere));

        SuiviDetail detail = service.consulter(5L);

        ArgumentCaptor<SignalementSuivi> suiviCree = ArgumentCaptor.forClass(SignalementSuivi.class);
        verify(suiviRepository).save(suiviCree.capture());
        assertEquals(StatutSuivi.SIGNALE, suiviCree.getValue().getStatut());
        assertEquals(PUBLICATION, suiviCree.getValue().getDateDernierChangement());

        ArgumentCaptor<SignalementHistorique> entreeCreee = ArgumentCaptor.forClass(SignalementHistorique.class);
        verify(historiqueRepository).save(entreeCreee.capture());
        assertNull(entreeCreee.getValue().getAncienStatut());
        assertEquals(StatutSuivi.SIGNALE, entreeCreee.getValue().getNouveauStatut());
        assertEquals(auteur, entreeCreee.getValue().getActeur());

        assertEquals(StatutSuivi.SIGNALE, detail.statut());
        assertEquals(Duration.ofHours(48), detail.analyse().tempsParStatut().get(StatutSuivi.SIGNALE));
        assertEquals(1, detail.historique().size());
    }

    // ------------------------------------------------------------------ changerStatut

    @Test
    void changerStatutEnregistreUneLigneDHistoriqueEtRenvoieLeNouveauStatut() {
        SignalementSuivi suivi = SignalementSuivi.demarrer(signalement, PUBLICATION);
        preparerChangement(suivi);
        SignalementHistorique premiere = avecId(SignalementHistorique.premiereEntree(signalement, auteur, PUBLICATION), 1L);
        SignalementHistorique priseEnCharge = avecId(SignalementSuivi.demarrer(signalement, PUBLICATION)
                .changerStatut(StatutSuivi.PRIS_EN_CHARGE, null, auteur, MAINTENANT), 2L);
        when(historiqueRepository.historiqueDe(5L)).thenReturn(List.of(premiere, priseEnCharge));

        SuiviDetail detail = service.changerStatut(5L, 10L, StatutSuivi.PRIS_EN_CHARGE, null);

        ArgumentCaptor<SignalementHistorique> entree = ArgumentCaptor.forClass(SignalementHistorique.class);
        verify(historiqueRepository).save(entree.capture());
        assertEquals(StatutSuivi.SIGNALE, entree.getValue().getAncienStatut());
        assertEquals(StatutSuivi.PRIS_EN_CHARGE, entree.getValue().getNouveauStatut());
        assertEquals(MAINTENANT, entree.getValue().getDateChangement());
        assertEquals(StatutSuivi.PRIS_EN_CHARGE, detail.statut());
        assertEquals(Duration.ofHours(48), detail.analyse().delaiPriseEnCharge().orElseThrow());
    }

    @Test
    void unAutreEtudiantQueLAuteurNePeutPasChangerLeStatut() {
        when(signalementRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(signalement));
        when(etudiantRepository.findById(20L)).thenReturn(Optional.of(etudiant(20L)));

        assertThrows(ActionSuiviInterditeException.class,
                () -> service.changerStatut(5L, 20L, StatutSuivi.PRIS_EN_CHARGE, null));
        verify(historiqueRepository, never()).save(any());
    }

    @Test
    void unEtudiantInconnuEstRefuse() {
        when(signalementRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(signalement));
        when(etudiantRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(EtudiantIntrouvableException.class,
                () -> service.changerStatut(5L, 42L, StatutSuivi.PRIS_EN_CHARGE, null));
    }

    @Test
    void unRejetSansMotifEstRefuseSansRienEnregistrer() {
        preparerChangement(SignalementSuivi.demarrer(signalement, PUBLICATION));

        assertThrows(MotifObligatoireException.class,
                () -> service.changerStatut(5L, 10L, StatutSuivi.REJETE, "   "));
        verify(historiqueRepository, never()).save(any());
    }

    @Test
    void uneTransitionInterditeEstRefusee() {
        preparerChangement(SignalementSuivi.demarrer(signalement, PUBLICATION));

        assertThrows(TransitionSuiviInterditeException.class,
                () -> service.changerStatut(5L, 10L, StatutSuivi.RESOLU, null));
        verify(historiqueRepository, never()).save(any());
    }

    // ------------------------------------------------------------------ stagnants

    @Test
    void stagnantsDemarreLesSuivisManquantsPuisRenvoieLesSignalementsEnRetard() {
        Signalement jamaisConsulte = signalement(8L, auteur, StatutSignalement.PUBLIE);
        when(suiviRepository.signalementsPubliesSansSuivi()).thenReturn(List.of(jamaisConsulte));
        when(suiviRepository.save(any(SignalementSuivi.class))).thenAnswer(appel -> appel.getArgument(0));
        SignalementSuivi ancien = avecSignalementId(SignalementSuivi.demarrer(signalement, MAINTENANT.minusDays(6)), 5L);
        when(suiviRepository.candidatsStagnation(MAINTENANT.minusDays(3), MAINTENANT.minusDays(5), MAINTENANT.minusDays(10)))
                .thenReturn(List.of(ancien));

        List<SignalementStagnant> resultat = service.stagnants();

        verify(suiviRepository).save(any(SignalementSuivi.class));
        assertEquals(1, resultat.size());
        assertEquals("Salle fermée 5", resultat.get(0).titre());
        assertEquals(2.0, resultat.get(0).stagnation().retardRelatif(), 1e-9);
    }

    // ------------------------------------------------------------------ outils

    private void preparerChangement(SignalementSuivi suivi) {
        when(signalementRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(signalement));
        when(etudiantRepository.findById(10L)).thenReturn(Optional.of(auteur));
        when(suiviRepository.findById(5L)).thenReturn(Optional.of(suivi));
    }

    private static Etudiant etudiant(Long id) {
        Etudiant etudiant = new Etudiant();
        affecter(etudiant, "id", id);
        return etudiant;
    }

    private static Signalement signalement(Long id, Etudiant auteur, StatutSignalement statut) {
        Signalement signalement = new Signalement();
        affecter(signalement, "id", id);
        signalement.setAuteur(auteur);
        signalement.setTitre("Salle fermée " + id);
        signalement.setDescription("Description de test");
        signalement.setStatut(statut);
        signalement.setDateCreation(PUBLICATION.minusHours(1));
        signalement.setDatePublication(statut == StatutSignalement.PUBLIE ? PUBLICATION : null);
        return signalement;
    }

    private static SignalementHistorique avecId(SignalementHistorique entree, Long id) {
        affecter(entree, "id", id);
        return entree;
    }

    private static SignalementSuivi avecSignalementId(SignalementSuivi suivi, Long id) {
        affecter(suivi, "signalementId", id);
        return suivi;
    }

    private static void affecter(Object cible, String champ, Object valeur) {
        try {
            Field field = cible.getClass().getDeclaredField(champ);
            field.setAccessible(true);
            field.set(cible, valeur);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
