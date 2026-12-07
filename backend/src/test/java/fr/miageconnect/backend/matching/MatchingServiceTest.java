
package fr.miageconnect.backend.matching;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Formation;
import fr.miageconnect.backend.entity.Universite;
import fr.miageconnect.backend.repository.EtudiantRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchingServiceTest {

    @Mock
    private EtudiantRepository etudiantRepository;

    @InjectMocks
    private MatchingService matchingService;

    @Test
    void etudiantInexistantRetourneErreur404() {

        when(etudiantRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> matchingService.trouverMeilleursMatchs(999L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void etudiantsDeMemeUniversiteSontExclus() {

        Etudiant demandeur = mock(Etudiant.class);
        Etudiant candidat = mock(Etudiant.class);

        Formation formationDemandeur = mock(Formation.class);
        Formation formationCandidat = mock(Formation.class);

        Universite universite = mock(Universite.class);

        when(demandeur.getId()).thenReturn(1L);
        when(demandeur.getFormation()).thenReturn(formationDemandeur);
        when(formationDemandeur.getUniversite()).thenReturn(universite);
        when(universite.getId()).thenReturn(10L);

        when(candidat.getId()).thenReturn(2L);
        when(candidat.getFormation()).thenReturn(formationCandidat);
        when(formationCandidat.getUniversite()).thenReturn(universite);

        when(etudiantRepository.findById(1L))
                .thenReturn(Optional.of(demandeur));

        when(etudiantRepository.findByActifTrue())
                .thenReturn(List.of(candidat));

        List<MatchingResult> resultats =
                matchingService.trouverMeilleursMatchs(1L);

        assertTrue(resultats.isEmpty());
    }

    @Test
    void etudiantsInactifsNeSontPasProposes() {

        Etudiant demandeur = mock(Etudiant.class);

        when(etudiantRepository.findById(1L))
                .thenReturn(Optional.of(demandeur));

        when(etudiantRepository.findByActifTrue())
                .thenReturn(List.of());

        List<MatchingResult> resultats =
                matchingService.trouverMeilleursMatchs(1L);

        assertTrue(resultats.isEmpty());

        verify(etudiantRepository).findByActifTrue();
    }
    @Test
void candidatsSontClassesParScoreDecroissant() {

    Etudiant demandeur = mock(Etudiant.class);
    Etudiant candidat1 = mock(Etudiant.class);
    Etudiant candidat2 = mock(Etudiant.class);

    Formation formationDemandeur = mock(Formation.class);
    Formation formationCandidat1 = mock(Formation.class);
    Formation formationCandidat2 = mock(Formation.class);

    Universite universite1 = mock(Universite.class);
    Universite universite2 = mock(Universite.class);
    Universite universite3 = mock(Universite.class);

    when(demandeur.getId()).thenReturn(1L);
    when(candidat1.getId()).thenReturn(2L);
    when(candidat2.getId()).thenReturn(3L);

    when(demandeur.getFormation()).thenReturn(formationDemandeur);
    when(candidat1.getFormation()).thenReturn(formationCandidat1);
    when(candidat2.getFormation()).thenReturn(formationCandidat2);

    when(formationDemandeur.getUniversite()).thenReturn(universite1);
    when(formationCandidat1.getUniversite()).thenReturn(universite2);
    when(formationCandidat2.getUniversite()).thenReturn(universite3);

    when(universite1.getId()).thenReturn(10L);
    when(universite2.getId()).thenReturn(20L);
    when(universite3.getId()).thenReturn(30L);

    when(etudiantRepository.findById(1L))
            .thenReturn(Optional.of(demandeur));

    when(etudiantRepository.findByActifTrue())
            .thenReturn(List.of(candidat2, candidat1));

    List<MatchingResult> resultats =
            matchingService.trouverMeilleursMatchs(1L);

    assertEquals(2, resultats.size());

    assertTrue(
            resultats.get(0).getCandidat().getScore()
                    >= resultats.get(1).getCandidat().getScore()
    );
}
}