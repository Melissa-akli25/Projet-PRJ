package fr.miageconnect.backend.signalement.adapters.web;

import fr.miageconnect.backend.entity.Etudiant;
import fr.miageconnect.backend.entity.Signalement;
import fr.miageconnect.backend.entity.StatutSignalement;
import fr.miageconnect.backend.signalement.application.AuteurNePeutConfirmerException;
import fr.miageconnect.backend.signalement.application.ConfirmationActiveIntrouvableException;
import fr.miageconnect.backend.signalement.application.ConfirmationDejaActiveException;
import fr.miageconnect.backend.signalement.application.EtudiantIntrouvableException;
import fr.miageconnect.backend.signalement.application.PublicationSignalementInterditeException;
import fr.miageconnect.backend.signalement.application.SignalementDejaPublieException;
import fr.miageconnect.backend.signalement.application.SignalementIntrouvableException;
import fr.miageconnect.backend.signalement.application.SignalementConfirmationService;
import fr.miageconnect.backend.signalement.application.SignalementNonPublieException;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
                .andExpect(jsonPath("$.nombreConfirmationsActives").value(0))
                .andExpect(jsonPath("$.confirmationActiveParEtudiant").value(false));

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
        Signalement premier = signalement(12L, 8L, "Déjà confirmé", StatutSignalement.PUBLIE);
        Signalement second = signalement(13L, 9L, "Pas encore confirmé", StatutSignalement.PUBLIE);
        Signalement publieParEtudiant = signalement(14L, 5L, "Mon signalement", StatutSignalement.PUBLIE);
        Signalement brouillon = signalement(15L, 5L, "Brouillon", StatutSignalement.BROUILLON);
        when(signalementService.listerSignalementsVisibles(5L))
                .thenReturn(List.of(premier, second, publieParEtudiant, brouillon));
        when(signalementConfirmationService.compterConfirmationsActives(12L)).thenReturn(3L);
        when(signalementConfirmationService.compterConfirmationsActives(13L)).thenReturn(1L);
        when(signalementConfirmationService.compterConfirmationsActives(14L)).thenReturn(0L);
        when(signalementConfirmationService.compterConfirmationsActives(15L)).thenReturn(0L);
        when(signalementConfirmationService.aConfirmationActive(12L, 5L)).thenReturn(true);
        when(signalementConfirmationService.aConfirmationActive(13L, 5L)).thenReturn(false);

        mockMvc.perform(get("/api/v1/signalements").param("etudiantId", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(12))
                .andExpect(jsonPath("$[0].auteurEtudiantId").value(8))
                .andExpect(jsonPath("$[0].statut").value("PUBLIE"))
                .andExpect(jsonPath("$[0].nombreConfirmationsActives").value(3))
                .andExpect(jsonPath("$[0].confirmationActiveParEtudiant").value(true))
                .andExpect(jsonPath("$[1].id").value(13))
                .andExpect(jsonPath("$[1].confirmationActiveParEtudiant").value(false))
                .andExpect(jsonPath("$[2].id").value(14))
                .andExpect(jsonPath("$[2].auteurEtudiantId").value(5))
                .andExpect(jsonPath("$[2].confirmationActiveParEtudiant").value(false))
                .andExpect(jsonPath("$[3].id").value(15))
                .andExpect(jsonPath("$[3].statut").value("BROUILLON"))
                .andExpect(jsonPath("$[3].nombreConfirmationsActives").value(0))
                .andExpect(jsonPath("$[3].confirmationActiveParEtudiant").value(false));

        verify(signalementService).listerSignalementsVisibles(5L);
        verify(signalementConfirmationService).compterConfirmationsActives(12L);
        verify(signalementConfirmationService).compterConfirmationsActives(13L);
        verify(signalementConfirmationService).aConfirmationActive(12L, 5L);
        verify(signalementConfirmationService).aConfirmationActive(13L, 5L);
        verify(signalementConfirmationService, never()).aConfirmationActive(14L, 5L);
        verify(signalementConfirmationService, never()).aConfirmationActive(15L, 5L);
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
                .andExpect(jsonPath("$.nombreConfirmationsActives").value(2))
                .andExpect(jsonPath("$.confirmationActiveParEtudiant").value(false));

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
    void publierBrouillonRetourneForbiddenQuandLEtudiantNestPasLAuteur() throws Exception {
        when(signalementService.publierBrouillon(12L, 8L))
                .thenThrow(new PublicationSignalementInterditeException(12L));

        mockMvc.perform(patch("/api/v1/signalements/12/publication").param("etudiantId", "8"))
                .andExpect(status().isForbidden());
    }

    @Test
    void publierBrouillonRetourneNotFoundSiSignalementIntrouvable() throws Exception {
        when(signalementService.publierBrouillon(99L, 5L))
                .thenThrow(new SignalementIntrouvableException(99L));

        mockMvc.perform(patch("/api/v1/signalements/99/publication").param("etudiantId", "5"))
                .andExpect(status().isNotFound());
    }

    @Test
    void publierBrouillonRetourneConflictSiSignalementDejaPublie() throws Exception {
        when(signalementService.publierBrouillon(12L, 5L))
                .thenThrow(new SignalementDejaPublieException(12L));

        mockMvc.perform(patch("/api/v1/signalements/12/publication").param("etudiantId", "5"))
                .andExpect(status().isConflict());
    }

    @Test
    void confirmerRetourneCreatedSansCorps() throws Exception {
        mockMvc.perform(post("/api/v1/signalements/12/confirmations").param("etudiantId", "5"))
                .andExpect(status().isCreated())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().string(""));

        verify(signalementConfirmationService).confirmer(12L, 5L);
    }

    @Test
    void retirerConfirmationRetourneNoContentSansCorps() throws Exception {
        mockMvc.perform(delete("/api/v1/signalements/12/confirmations").param("etudiantId", "5"))
                .andExpect(status().isNoContent())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().string(""));

        verify(signalementConfirmationService).retirerConfirmation(12L, 5L);
    }

    @Test
    void confirmerRefuseUnIdentifiantSignalementAbsent() throws Exception {
        mockMvc.perform(post("/api/v1/signalements/confirmations").param("etudiantId", "5"))
                .andExpect(status().isNotFound());

        verify(signalementConfirmationService, never()).confirmer(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void confirmerRefuseUnIdentifiantSignalementNonNumerique() throws Exception {
        mockMvc.perform(post("/api/v1/signalements/invalide/confirmations").param("etudiantId", "5"))
                .andExpect(status().isBadRequest());

        verify(signalementConfirmationService, never()).confirmer(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void confirmerRefuseUnIdentifiantEtudiantAbsent() throws Exception {
        mockMvc.perform(post("/api/v1/signalements/12/confirmations"))
                .andExpect(status().isBadRequest());

        verify(signalementConfirmationService, never()).confirmer(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void confirmerRefuseUnIdentifiantEtudiantNonNumerique() throws Exception {
        mockMvc.perform(post("/api/v1/signalements/12/confirmations").param("etudiantId", "abc"))
                .andExpect(status().isBadRequest());

        verify(signalementConfirmationService, never()).confirmer(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void confirmerRetourneNotFoundSiSignalementIntrouvable() throws Exception {
        when(signalementConfirmationService.confirmer(99L, 5L))
                .thenThrow(new SignalementIntrouvableException(99L));

        mockMvc.perform(post("/api/v1/signalements/99/confirmations").param("etudiantId", "5"))
                .andExpect(status().isNotFound());
    }

    @Test
    void confirmerRetourneNotFoundSiEtudiantIntrouvable() throws Exception {
        when(signalementConfirmationService.confirmer(12L, 99L))
                .thenThrow(new EtudiantIntrouvableException(99L));

        mockMvc.perform(post("/api/v1/signalements/12/confirmations").param("etudiantId", "99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void confirmerRetourneConflictSiSignalementNonPublie() throws Exception {
        when(signalementConfirmationService.confirmer(12L, 5L))
                .thenThrow(new SignalementNonPublieException(12L));

        mockMvc.perform(post("/api/v1/signalements/12/confirmations").param("etudiantId", "5"))
                .andExpect(status().isConflict());
    }

    @Test
    void confirmerRetourneConflictSiLauteurConfirme() throws Exception {
        when(signalementConfirmationService.confirmer(12L, 5L))
                .thenThrow(new AuteurNePeutConfirmerException(12L));

        mockMvc.perform(post("/api/v1/signalements/12/confirmations").param("etudiantId", "5"))
                .andExpect(status().isConflict());
    }

    @Test
    void confirmerRetourneConflictSiConfirmationDejaActive() throws Exception {
        when(signalementConfirmationService.confirmer(12L, 5L))
                .thenThrow(new ConfirmationDejaActiveException(12L, 5L));

        mockMvc.perform(post("/api/v1/signalements/12/confirmations").param("etudiantId", "5"))
                .andExpect(status().isConflict());
    }

    @Test
    void retirerConfirmationRefuseUnIdentifiantSignalementAbsent() throws Exception {
        mockMvc.perform(delete("/api/v1/signalements/confirmations").param("etudiantId", "5"))
                .andExpect(status().isNotFound());

        verify(signalementConfirmationService, never()).retirerConfirmation(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void retirerConfirmationRefuseUnIdentifiantSignalementNonNumerique() throws Exception {
        mockMvc.perform(delete("/api/v1/signalements/invalide/confirmations").param("etudiantId", "5"))
                .andExpect(status().isBadRequest());

        verify(signalementConfirmationService, never()).retirerConfirmation(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void retirerConfirmationRefuseUnIdentifiantEtudiantAbsent() throws Exception {
        mockMvc.perform(delete("/api/v1/signalements/12/confirmations"))
                .andExpect(status().isBadRequest());

        verify(signalementConfirmationService, never()).retirerConfirmation(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void retirerConfirmationRefuseUnIdentifiantEtudiantNonNumerique() throws Exception {
        mockMvc.perform(delete("/api/v1/signalements/12/confirmations").param("etudiantId", "abc"))
                .andExpect(status().isBadRequest());

        verify(signalementConfirmationService, never()).retirerConfirmation(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void retirerConfirmationRetourneNotFoundSiSignalementIntrouvable() throws Exception {
        org.mockito.Mockito.doThrow(new SignalementIntrouvableException(99L))
                .when(signalementConfirmationService).retirerConfirmation(99L, 5L);

        mockMvc.perform(delete("/api/v1/signalements/99/confirmations").param("etudiantId", "5"))
                .andExpect(status().isNotFound());
    }

    @Test
    void retirerConfirmationRetourneNotFoundSiEtudiantIntrouvable() throws Exception {
        org.mockito.Mockito.doThrow(new EtudiantIntrouvableException(99L))
                .when(signalementConfirmationService).retirerConfirmation(12L, 99L);

        mockMvc.perform(delete("/api/v1/signalements/12/confirmations").param("etudiantId", "99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void retirerConfirmationRetourneNotFoundSiConfirmationActiveIntrouvable() throws Exception {
        org.mockito.Mockito.doThrow(new ConfirmationActiveIntrouvableException(12L, 5L))
                .when(signalementConfirmationService).retirerConfirmation(12L, 5L);

        mockMvc.perform(delete("/api/v1/signalements/12/confirmations").param("etudiantId", "5"))
                .andExpect(status().isNotFound());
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
