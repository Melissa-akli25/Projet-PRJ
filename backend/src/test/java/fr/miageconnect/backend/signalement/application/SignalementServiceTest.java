package fr.miageconnect.backend.signalement.application;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Signalement;
import fr.miageconnect.backend.entity.StatutSignalement;
import fr.miageconnect.backend.signalement.adapters.EtudiantRepository;
import fr.miageconnect.backend.signalement.adapters.SignalementJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SignalementServiceTest {

    @Mock
    private SignalementJpaRepository signalementRepository;

    @Mock
    private EtudiantRepository etudiantRepository;

    @InjectMocks
    private SignalementService service;

    @Test
    void creerSignalementEnBrouillonEnregistreSansDatePublication() {
        Etudiant auteur = etudiant(10L);
        when(etudiantRepository.findById(10L)).thenReturn(Optional.of(auteur));
        when(signalementRepository.save(any(Signalement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Signalement resultat = service.creerSignalement(
                10L, "Cours perturbé", "Le cours a été déplacé", StatutSignalement.BROUILLON);

        assertSame(auteur, resultat.getAuteur());
        assertEquals("Cours perturbé", resultat.getTitre());
        assertEquals("Le cours a été déplacé", resultat.getDescription());
        assertEquals(StatutSignalement.BROUILLON, resultat.getStatut());
        assertNotNull(resultat.getDateCreation());
        assertNull(resultat.getDatePublication());
        verify(signalementRepository).save(resultat);
    }

    @Test
    void creerSignalementPublieRenseigneLesDeuxDates() {
        when(etudiantRepository.findById(10L)).thenReturn(Optional.of(etudiant(10L)));
        when(signalementRepository.save(any(Signalement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Signalement resultat = service.creerSignalement(
                10L, "Cours perturbé", "Le cours a été déplacé", StatutSignalement.PUBLIE);

        assertEquals(StatutSignalement.PUBLIE, resultat.getStatut());
        assertNotNull(resultat.getDateCreation());
        assertEquals(resultat.getDateCreation(), resultat.getDatePublication());
        verify(signalementRepository).save(resultat);
    }

    @Test
    void creerSignalementAvecParametresInvalidesNeConsulteAucunRepositoryEtNeSauvegardePas() {
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.creerSignalement(null, "Titre", "Description", StatutSignalement.BROUILLON));
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.creerSignalement(10L, null, "Description", StatutSignalement.BROUILLON));
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.creerSignalement(10L, " ", "Description", StatutSignalement.BROUILLON));
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.creerSignalement(10L, "Titre", null, StatutSignalement.BROUILLON));
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.creerSignalement(10L, "Titre", " ", StatutSignalement.BROUILLON));
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.creerSignalement(10L, "Titre", "Description", null));

        verifyNoInteractions(signalementRepository, etudiantRepository);
    }

    @Test
    void creerSignalementAvecEtudiantInexistantNeSauvegardePas() {
        when(etudiantRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(EtudiantIntrouvableException.class,
                () -> service.creerSignalement(
                        10L, "Titre", "Description", StatutSignalement.BROUILLON));

        verify(signalementRepository, never()).save(any(Signalement.class));
    }

    @Test
    void publierBrouillonParSonAuteurChangeLeStatutEtVerrouilleLeSignalement() {
        Signalement brouillon = signalement(10L, StatutSignalement.BROUILLON, null);
        when(signalementRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(brouillon));
        when(etudiantRepository.existsById(10L)).thenReturn(true);

        Signalement resultat = service.publierBrouillon(20L, 10L);

        assertSame(brouillon, resultat);
        assertEquals(StatutSignalement.PUBLIE, resultat.getStatut());
        assertNotNull(resultat.getDatePublication());
        verify(signalementRepository).findByIdForUpdate(20L);
        verify(signalementRepository, never()).save(any(Signalement.class));
    }

    @Test
    void publierBrouillonAvecIdentifiantNulNAppelleAucunRepository() {
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.publierBrouillon(null, 10L));
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.publierBrouillon(20L, null));

        verifyNoInteractions(signalementRepository, etudiantRepository);
    }

    @Test
    void publierBrouillonInexistantNeSauvegardePas() {
        when(signalementRepository.findByIdForUpdate(20L)).thenReturn(Optional.empty());

        assertThrows(SignalementIntrouvableException.class,
                () -> service.publierBrouillon(20L, 10L));

        verify(signalementRepository, never()).save(any(Signalement.class));
        verifyNoInteractions(etudiantRepository);
    }

    @Test
    void publierBrouillonAvecEtudiantInexistantNeModifiePasLeSignalement() {
        Signalement brouillon = signalement(10L, StatutSignalement.BROUILLON, null);
        when(signalementRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(brouillon));
        when(etudiantRepository.existsById(11L)).thenReturn(false);

        assertThrows(EtudiantIntrouvableException.class,
                () -> service.publierBrouillon(20L, 11L));

        assertEquals(StatutSignalement.BROUILLON, brouillon.getStatut());
        assertNull(brouillon.getDatePublication());
        verify(signalementRepository, never()).save(any(Signalement.class));
    }

    @Test
    void unEtudiantAutreQueAuteurNePeutPasPublierLeBrouillon() {
        Signalement brouillon = signalement(10L, StatutSignalement.BROUILLON, null);
        when(signalementRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(brouillon));
        when(etudiantRepository.existsById(11L)).thenReturn(true);

        assertThrows(PublicationSignalementInterditeException.class,
                () -> service.publierBrouillon(20L, 11L));

        assertEquals(StatutSignalement.BROUILLON, brouillon.getStatut());
        assertNull(brouillon.getDatePublication());
        verify(signalementRepository, never()).save(any(Signalement.class));
    }

    @Test
    void unSignalementDejaPublieNePeutPasEtrePublieUneNouvelleFois() {
        LocalDateTime datePublicationInitiale = LocalDateTime.of(2026, 1, 1, 12, 0);
        Signalement publie = signalement(10L, StatutSignalement.PUBLIE, datePublicationInitiale);
        when(signalementRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(publie));
        when(etudiantRepository.existsById(10L)).thenReturn(true);

        assertThrows(SignalementDejaPublieException.class,
                () -> service.publierBrouillon(20L, 10L));

        assertEquals(StatutSignalement.PUBLIE, publie.getStatut());
        assertEquals(datePublicationInitiale, publie.getDatePublication());
        verify(signalementRepository, never()).save(any(Signalement.class));
    }

    @Test
    void listerSignalementsVisiblesRetourneLesResultatsDuRepository() {
        List<Signalement> visibles = List.of(
                signalement(10L, StatutSignalement.PUBLIE, LocalDateTime.now()));
        when(etudiantRepository.existsById(10L)).thenReturn(true);
        when(signalementRepository.findVisiblesParEtudiant(10L)).thenReturn(visibles);

        assertSame(visibles, service.listerSignalementsVisibles(10L));
        verify(signalementRepository).findVisiblesParEtudiant(10L);
    }

    @Test
    void listerSignalementsVisiblesAvecIdentifiantNulNAppelleAucunRepository() {
        assertThrows(DonneesSignalementInvalidesException.class,
                () -> service.listerSignalementsVisibles(null));

        verifyNoInteractions(signalementRepository, etudiantRepository);
    }

    @Test
    void listerSignalementsVisiblesPourUnEtudiantInexistantNInterrogePasLesSignalements() {
        when(etudiantRepository.existsById(10L)).thenReturn(false);

        assertThrows(EtudiantIntrouvableException.class,
                () -> service.listerSignalementsVisibles(10L));

        verify(signalementRepository, never()).findVisiblesParEtudiant(any());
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

    private Signalement signalement(Long auteurId, StatutSignalement statut, LocalDateTime datePublication) {
        Signalement signalement = new Signalement();
        signalement.setAuteur(etudiant(auteurId));
        signalement.setStatut(statut);
        signalement.setDateCreation(LocalDateTime.now());
        signalement.setDatePublication(datePublication);
        return signalement;
    }
}
