package fr.miageconnect.backend.signalement.adapters.web;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Signalement;
import fr.miageconnect.backend.entity.StatutSignalement;
import fr.miageconnect.backend.signalement.application.PublicationSignalementInterditeException;
import fr.miageconnect.backend.signalement.application.SignalementDejaPublieException;
import fr.miageconnect.backend.signalement.application.SignalementIntrouvableException;
import fr.miageconnect.backend.signalement.application.SignalementConfirmationService;
import fr.miageconnect.backend.signalement.application.SignalementService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SignalementController.class)
class SignalementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SignalementService signalementService;

    @MockitoBean
    private SignalementConfirmationService signalementConfirmationService;

    @Test
    void creerSignalementRetourneUnDtoAvecUnCompteurInitialNul() throws Exception {
        Signalement signalement = signalement(12L, 5L, "Blocage", StatutSignalement.PUBLIE);
        when(signalement.getDescription()).thenReturn("Description");
        when(signalementService.creerSignalement(
                5L, "Blocage", "Description", StatutSignalement.PUBLIE)).thenReturn(signalement);

        mockMvc.perform(post("/api/v1/signalements")
                        .contentType("application/json")
                        .content("""
                                {
                                  "etudiantId": 5,
                                  "titre": "Blocage",
                                  "description": "Description",
                                  "statut": "PUBLIE"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.auteurEtudiantId").value(5))
                .andExpect(jsonPath("$.titre").value("Blocage"))
                .andExpect(jsonPath("$.description").value("Description"))
                .andExpect(jsonPath("$.statut").value("PUBLIE"))
                .andExpect(jsonPath("$.dateCreation").value("2026-01-02T03:04:05"))
                .andExpect(jsonPath("$.datePublication").value("2026-01-02T03:04:05"))
                .andExpect(jsonPath("$.nombreConfirmationsActives").value(0));

        verify(signalementService).creerSignalement(5L, "Blocage", "Description", StatutSignalement.PUBLIE);
        verify(signalementConfirmationService, never()).compterConfirmationsActives(12L);
    }

    @Test
    void creerSignalementRefuseUnCorpsInvalide() throws Exception {
        mockMvc.perform(post("/api/v1/signalements")
                        .contentType("application/json")
                        .content("""
                                {
                                  "etudiantId": null,
                                  "titre": " ",
                                  "description": "Description",
                                  "statut": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(signalementService, never()).creerSignalement(
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any());
    }

    @Test
    void listerSignalementsRetourneLesDtoEtLeCompteurDeChaqueSignalement() throws Exception {
        Signalement premier = signalement(12L, 5L, "Publié", StatutSignalement.PUBLIE);
        Signalement brouillon = signalement(13L, 5L, "Brouillon", StatutSignalement.BROUILLON);
        when(signalementService.listerSignalementsVisibles(5L)).thenReturn(List.of(premier, brouillon));
        when(signalementConfirmationService.compterConfirmationsActives(12L)).thenReturn(3L);
        when(signalementConfirmationService.compterConfirmationsActives(13L)).thenReturn(0L);

        mockMvc.perform(get("/api/v1/signalements").param("etudiantId", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(12))
                .andExpect(jsonPath("$[0].auteurEtudiantId").value(5))
                .andExpect(jsonPath("$[0].statut").value("PUBLIE"))
                .andExpect(jsonPath("$[0].nombreConfirmationsActives").value(3))
                .andExpect(jsonPath("$[1].id").value(13))
                .andExpect(jsonPath("$[1].statut").value("BROUILLON"))
                .andExpect(jsonPath("$[1].nombreConfirmationsActives").value(0));

        verify(signalementService).listerSignalementsVisibles(5L);
        verify(signalementConfirmationService).compterConfirmationsActives(12L);
        verify(signalementConfirmationService).compterConfirmationsActives(13L);
    }

    @Test
    void listerSignalementsRefuseUnIdentifiantAbsent() throws Exception {
        mockMvc.perform(get("/api/v1/signalements"))
                .andExpect(status().isBadRequest());

        verify(signalementService, never()).listerSignalementsVisibles(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void listerSignalementsRefuseUnIdentifiantNonNumerique() throws Exception {
        mockMvc.perform(get("/api/v1/signalements").param("etudiantId", "abc"))
                .andExpect(status().isBadRequest());

        verify(signalementService, never()).listerSignalementsVisibles(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void publierBrouillonParSonAuteurRetourneLeSignalementMisAJour() throws Exception {
        Signalement publie = signalement(12L, 5L, "Brouillon publié", StatutSignalement.PUBLIE);
        when(signalementService.publierBrouillon(12L, 5L)).thenReturn(publie);
        when(signalementConfirmationService.compterConfirmationsActives(12L)).thenReturn(2L);

        mockMvc.perform(patch("/api/v1/signalements/12/publication").param("etudiantId", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.auteurEtudiantId").value(5))
                .andExpect(jsonPath("$.titre").value("Brouillon publié"))
                .andExpect(jsonPath("$.statut").value("PUBLIE"))
                .andExpect(jsonPath("$.datePublication").value("2026-01-02T03:04:05"))
                .andExpect(jsonPath("$.nombreConfirmationsActives").value(2));

        verify(signalementService).publierBrouillon(12L, 5L);
        verify(signalementConfirmationService).compterConfirmationsActives(12L);
    }

    @Test
    void publierBrouillonRefuseUnIdentifiantSignalementNonNumerique() throws Exception {
        mockMvc.perform(patch("/api/v1/signalements/invalide/publication").param("etudiantId", "5"))
                .andExpect(status().isBadRequest());

        verify(signalementService, never()).publierBrouillon(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void publierBrouillonRefuseUnIdentifiantEtudiantAbsent() throws Exception {
        mockMvc.perform(patch("/api/v1/signalements/12/publication"))
                .andExpect(status().isBadRequest());

        verify(signalementService, never()).publierBrouillon(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void publierBrouillonRefuseUnIdentifiantEtudiantNonNumerique() throws Exception {
        mockMvc.perform(patch("/api/v1/signalements/12/publication").param("etudiantId", "abc"))
                .andExpect(status().isBadRequest());

        verify(signalementService, never()).publierBrouillon(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void publierBrouillonPropageLeRefusQuandLEtudiantNestPasLAuteur() {
        when(signalementService.publierBrouillon(12L, 8L))
                .thenThrow(new PublicationSignalementInterditeException(12L));

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> mockMvc.perform(
                        patch("/api/v1/signalements/12/publication").param("etudiantId", "8")))
                .hasRootCauseInstanceOf(PublicationSignalementInterditeException.class);
    }

    @Test
    void publierBrouillonPropageSignalementIntrouvable() {
        when(signalementService.publierBrouillon(99L, 5L))
                .thenThrow(new SignalementIntrouvableException(99L));

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> mockMvc.perform(
                        patch("/api/v1/signalements/99/publication").param("etudiantId", "5")))
                .hasRootCauseInstanceOf(SignalementIntrouvableException.class);
    }

    @Test
    void publierBrouillonPropageSignalementDejaPublie() {
        when(signalementService.publierBrouillon(12L, 5L))
                .thenThrow(new SignalementDejaPublieException(12L));

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> mockMvc.perform(
                        patch("/api/v1/signalements/12/publication").param("etudiantId", "5")))
                .hasRootCauseInstanceOf(SignalementDejaPublieException.class);
    }

    private Signalement signalement(Long id, Long auteurId, String titre, StatutSignalement statut) {
        Etudiant auteur = mock(Etudiant.class);
        when(auteur.getId()).thenReturn(auteurId);

        Signalement signalement = mock(Signalement.class);
        when(signalement.getId()).thenReturn(id);
        when(signalement.getAuteur()).thenReturn(auteur);
        when(signalement.getTitre()).thenReturn(titre);
        when(signalement.getDescription()).thenReturn("Description " + titre);
        when(signalement.getStatut()).thenReturn(statut);
        when(signalement.getDateCreation()).thenReturn(LocalDateTime.of(2026, 1, 2, 3, 4, 5));
        when(signalement.getDatePublication()).thenReturn(
                statut == StatutSignalement.PUBLIE ? LocalDateTime.of(2026, 1, 2, 3, 4, 5) : null);
        return signalement;
    }
}
