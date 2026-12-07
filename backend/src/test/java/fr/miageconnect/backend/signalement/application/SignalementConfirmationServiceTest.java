package fr.miageconnect.backend.signalement.application;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Signalement;
import fr.miageconnect.backend.entity.SignalementConfirmation;
import fr.miageconnect.backend.entity.StatutSignalement;
import fr.miageconnect.backend.signalement.adapters.EtudiantRepository;
import fr.miageconnect.backend.signalement.adapters.SignalementConfirmationJpaRepository;
import fr.miageconnect.backend.signalement.adapters.SignalementJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SignalementConfirmationServiceTest {

    @Mock
    private SignalementJpaRepository signalementRepository;

    @Mock
    private SignalementConfirmationJpaRepository confirmationRepository;

    @Mock
    private EtudiantRepository etudiantRepository;

    @InjectMocks
    private SignalementConfirmationService service;

    @Test
    void confirmerUnSignalementPublieEnregistreUneConfirmationActive() {
        Signalement publie = signalement(10L, StatutSignalement.PUBLIE);
        Etudiant etudiant = etudiant(11L);
        when(signalementRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(publie));
        when(etudiantRepository.findById(11L)).thenReturn(Optional.of(etudiant));
        when(confirmationRepository.existsBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(20L, 11L))
                .thenReturn(false);
        when(confirmationRepository.save(any(SignalementConfirmation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SignalementConfirmation resultat = service.confirmer(20L, 11L);

        assertSame(publie, resultat.getSignalement());
        assertSame(etudiant, resultat.getEtudiant());
        assertNotNull(resultat.getDateConfirmation());
        assertNull(resultat.getDateRetrait());

        InOrder ordre = inOrder(signalementRepository, confirmationRepository);
        ordre.verify(signalementRepository).findByIdForUpdate(20L);
        ordre.verify(confirmationRepository)
                .existsBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(20L, 11L);
        ordre.verify(confirmationRepository).save(resultat);
    }

    @Test
    void confirmerAvecIdentifiantNulNAppelleAucunRepository() {
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.confirmer(null, 11L));
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.confirmer(20L, null));

        verifyNoInteractions(signalementRepository, confirmationRepository, etudiantRepository);
    }

    @Test
    void confirmerUnSignalementInexistantNeSauvegardePas() {
        when(signalementRepository.findByIdForUpdate(20L)).thenReturn(Optional.empty());

        assertThrows(SignalementIntrouvableException.class,
                () -> service.confirmer(20L, 11L));

        verifyNoConfirmationWrite();
        verifyNoInteractions(confirmationRepository, etudiantRepository);
    }

    @Test
    void confirmerAvecUnEtudiantInexistantNeSauvegardePas() {
        when(signalementRepository.findByIdForUpdate(20L))
                .thenReturn(Optional.of(signalement(10L, StatutSignalement.PUBLIE)));
        when(etudiantRepository.findById(11L)).thenReturn(Optional.empty());

        assertThrows(EtudiantIntrouvableException.class,
                () -> service.confirmer(20L, 11L));

        verifyNoConfirmationWrite();
        verifyNoInteractions(confirmationRepository);
    }

    @Test
    void confirmerUnBrouillonNeLeModifiePasEtNeSauvegardePas() {
        Signalement brouillon = signalement(10L, StatutSignalement.BROUILLON);
        when(signalementRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(brouillon));
        when(etudiantRepository.findById(11L)).thenReturn(Optional.of(etudiant(11L)));

        assertThrows(SignalementNonPublieException.class,
                () -> service.confirmer(20L, 11L));

        assertEquals(StatutSignalement.BROUILLON, brouillon.getStatut());
        verifyNoConfirmationWrite();
        verifyNoInteractions(confirmationRepository);
    }

    @Test
    void auteurNePeutPasConfirmerSonSignalement() {
        Signalement publie = signalement(10L, StatutSignalement.PUBLIE);
        when(signalementRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(publie));
        when(etudiantRepository.findById(10L)).thenReturn(Optional.of(etudiant(10L)));

        assertThrows(AuteurNePeutConfirmerException.class,
                () -> service.confirmer(20L, 10L));

        verifyNoConfirmationWrite();
        verifyNoInteractions(confirmationRepository);
    }

    @Test
    void uneConfirmationActiveExistanteEstRefuseeSansNouvelleSauvegarde() {
        Signalement publie = signalement(10L, StatutSignalement.PUBLIE);
        when(signalementRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(publie));
        when(etudiantRepository.findById(11L)).thenReturn(Optional.of(etudiant(11L)));
        when(confirmationRepository.existsBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(20L, 11L))
                .thenReturn(true);

        assertThrows(ConfirmationDejaActiveException.class,
                () -> service.confirmer(20L, 11L));

        verifyNoConfirmationWrite();
        verify(confirmationRepository, never()).save(any(SignalementConfirmation.class));
    }

    @Test
    void reconfirmerApresRetraitEnregistreUnNouvelObjetActif() {
        Signalement publie = signalement(10L, StatutSignalement.PUBLIE);
        Etudiant etudiant = etudiant(11L);
        LocalDateTime dateConfirmationRetiree = LocalDateTime.of(2020, 1, 1, 0, 0);
        SignalementConfirmation historique = new SignalementConfirmation();
        historique.setDateConfirmation(dateConfirmationRetiree);
        historique.setDateRetrait(dateConfirmationRetiree.plusDays(1));

        when(signalementRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(publie));
        when(etudiantRepository.findById(11L)).thenReturn(Optional.of(etudiant));
        // La recherche porte sur les confirmations actives ; l'enregistrement retiré n'en est pas une.
        when(confirmationRepository.existsBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(20L, 11L))
                .thenReturn(false);
        when(confirmationRepository.save(any(SignalementConfirmation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SignalementConfirmation resultat = service.confirmer(20L, 11L);

        ArgumentCaptor<SignalementConfirmation> captor =
                ArgumentCaptor.forClass(SignalementConfirmation.class);
        verify(confirmationRepository).save(captor.capture());
        SignalementConfirmation nouvelObjet = captor.getValue();
        assertSame(nouvelObjet, resultat);
        assertNotSame(historique, nouvelObjet);
        assertEquals(dateConfirmationRetiree.plusDays(1), historique.getDateRetrait());
        assertNotNull(nouvelObjet.getDateConfirmation());
        assertFalse(nouvelObjet.getDateConfirmation().equals(dateConfirmationRetiree));
        assertNull(nouvelObjet.getDateRetrait());
        assertSame(publie, nouvelObjet.getSignalement());
        assertSame(etudiant, nouvelObjet.getEtudiant());
    }

    @Test
    void retirerConfirmationRenseigneDateRetraitSansSupprimerNiResauvegarder() {
        SignalementConfirmation confirmation = new SignalementConfirmation();
        when(signalementRepository.findByIdForUpdate(20L))
                .thenReturn(Optional.of(signalement(10L, StatutSignalement.PUBLIE)));
        when(etudiantRepository.existsById(11L)).thenReturn(true);
        when(confirmationRepository.findBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(20L, 11L))
                .thenReturn(Optional.of(confirmation));

        service.retirerConfirmation(20L, 11L);

        assertNotNull(confirmation.getDateRetrait());
        verify(confirmationRepository, never()).save(any(SignalementConfirmation.class));
        verify(confirmationRepository, never()).delete(any(SignalementConfirmation.class));

        InOrder ordre = inOrder(signalementRepository, confirmationRepository);
        ordre.verify(signalementRepository).findByIdForUpdate(20L);
        ordre.verify(confirmationRepository)
                .findBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(20L, 11L);
    }

    @Test
    void retirerConfirmationAvecIdentifiantNulNAppelleAucunRepository() {
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.retirerConfirmation(null, 11L));
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.retirerConfirmation(20L, null));

        verifyNoInteractions(signalementRepository, confirmationRepository, etudiantRepository);
    }

    @Test
    void retirerConfirmationPourUnSignalementInexistantNeModifieRien() {
        when(signalementRepository.findByIdForUpdate(20L)).thenReturn(Optional.empty());

        assertThrows(SignalementIntrouvableException.class,
                () -> service.retirerConfirmation(20L, 11L));

        verifyNoConfirmationWrite();
        verifyNoInteractions(confirmationRepository, etudiantRepository);
    }

    @Test
    void retirerConfirmationAvecUnEtudiantInexistantNeModifieRien() {
        when(signalementRepository.findByIdForUpdate(20L))
                .thenReturn(Optional.of(signalement(10L, StatutSignalement.PUBLIE)));
        when(etudiantRepository.existsById(11L)).thenReturn(false);

        assertThrows(EtudiantIntrouvableException.class,
                () -> service.retirerConfirmation(20L, 11L));

        verifyNoConfirmationWrite();
        verifyNoInteractions(confirmationRepository);
    }

    @Test
    void retirerConfirmationSansConfirmationActiveNeModifieRien() {
        when(signalementRepository.findByIdForUpdate(20L))
                .thenReturn(Optional.of(signalement(10L, StatutSignalement.PUBLIE)));
        when(etudiantRepository.existsById(11L)).thenReturn(true);
        when(confirmationRepository.findBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(20L, 11L))
                .thenReturn(Optional.empty());

        assertThrows(ConfirmationActiveIntrouvableException.class,
                () -> service.retirerConfirmation(20L, 11L));

        verify(confirmationRepository, never()).save(any(SignalementConfirmation.class));
        verify(confirmationRepository, never()).delete(any(SignalementConfirmation.class));
    }

    @Test
    void compterConfirmationsActivesRetourneLeCompteDuRepository() {
        when(signalementRepository.existsById(20L)).thenReturn(true);
        when(confirmationRepository.countBySignalement_IdAndDateRetraitIsNull(20L)).thenReturn(3L);

        assertEquals(3L, service.compterConfirmationsActives(20L));
        verify(confirmationRepository).countBySignalement_IdAndDateRetraitIsNull(20L);
    }

    @Test
    void compterAvecIdentifiantNulNAppelleAucunRepository() {
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.compterConfirmationsActives(null));

        verifyNoInteractions(signalementRepository, confirmationRepository, etudiantRepository);
    }

    @Test
    void compterPourUnSignalementInexistantNInterrogePasLesConfirmations() {
        when(signalementRepository.existsById(20L)).thenReturn(false);

        assertThrows(SignalementIntrouvableException.class,
                () -> service.compterConfirmationsActives(20L));

        verify(confirmationRepository, never()).countBySignalement_IdAndDateRetraitIsNull(20L);
    }

    @Test
    void aConfirmationActiveRetourneVraiSiLeRepositoryEnTrouveUne() {
        when(confirmationRepository.existsBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(20L, 11L))
                .thenReturn(true);

        assertTrue(service.aConfirmationActive(20L, 11L));

        verify(confirmationRepository)
                .existsBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(20L, 11L);
    }

    @Test
    void aConfirmationActiveRetourneFauxSiLeRepositoryNenTrouvePas() {
        when(confirmationRepository.existsBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(20L, 11L))
                .thenReturn(false);

        assertFalse(service.aConfirmationActive(20L, 11L));

        verify(confirmationRepository)
                .existsBySignalement_IdAndEtudiant_IdAndDateRetraitIsNull(20L, 11L);
    }

    @Test
    void aConfirmationActiveAvecUnIdentifiantNulNInterrogePasLeRepository() {
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.aConfirmationActive(null, 11L));
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.aConfirmationActive(20L, null));

        verifyNoInteractions(confirmationRepository);
    }

    private void verifyNoConfirmationWrite() {
        verify(confirmationRepository, never()).save(any(SignalementConfirmation.class));
        verify(confirmationRepository, never()).delete(any(SignalementConfirmation.class));
    }

    private Etudiant etudiant(Long id) {
        Etudiant etudiant = new Etudiant();
        try {
            Field idField = Etudiant.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(etudiant, id);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Impossible d'initialiser l'identifiant de test", exception);
        }
        return etudiant;
    }

    private Signalement signalement(Long auteurId, StatutSignalement statut) {
        Signalement signalement = new Signalement();
        signalement.setAuteur(etudiant(auteurId));
        signalement.setStatut(statut);
        signalement.setDateCreation(LocalDateTime.now());
        return signalement;
    }
}
