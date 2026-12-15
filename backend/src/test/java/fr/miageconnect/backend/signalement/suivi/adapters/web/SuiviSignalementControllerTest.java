package fr.miageconnect.backend.signalement.suivi.adapters.web;

/*
 * Usage de l'IA : tests de l'API générés par l'IA (Claude) sur le modèle des tests MockMvc du projet,
 * relus par Hélios LOTT.
 */

import fr.miageconnect.backend.signalement.application.EtudiantIntrouvableException;
import fr.miageconnect.backend.signalement.application.SignalementIntrouvableException;
import fr.miageconnect.backend.signalement.application.SignalementNonPublieException;
import fr.miageconnect.backend.signalement.suivi.application.ActionSuiviInterditeException;
import fr.miageconnect.backend.signalement.suivi.application.EntreeHistorique;
import fr.miageconnect.backend.signalement.suivi.application.SignalementStagnant;
import fr.miageconnect.backend.signalement.suivi.application.SuiviDetail;
import fr.miageconnect.backend.signalement.suivi.application.SuiviSignalementService;
import fr.miageconnect.backend.signalement.suivi.domain.AnalyseHistorique;
import fr.miageconnect.backend.signalement.suivi.domain.MotifObligatoireException;
import fr.miageconnect.backend.signalement.suivi.domain.Stagnation;
import fr.miageconnect.backend.signalement.suivi.domain.StatutSuivi;
import fr.miageconnect.backend.signalement.suivi.domain.TransitionSuiviInterditeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class SuiviSignalementControllerTest {

    private static final String URL = "/api/v1/signalements";
    private static final LocalDateTime PUBLICATION = LocalDateTime.of(2026, 12, 1, 9, 0);

    @Mock
    private SuiviSignalementService service;

    private MockMvc mockMvc;

    @BeforeEach
    void initialiser() {
        mockMvc = MockMvcBuilders.standaloneSetup(new SuiviSignalementController(service))
                .setControllerAdvice(new SuiviExceptionHandler())
                .build();
    }

    /** Suivi pris en charge 24 h après la publication. */
    private static SuiviDetail detailPrisEnCharge() {
        Map<StatutSuivi, Duration> temps = new EnumMap<>(StatutSuivi.class);
        for (StatutSuivi statut : StatutSuivi.values()) {
            temps.put(statut, Duration.ZERO);
        }
        temps.put(StatutSuivi.SIGNALE, Duration.ofHours(24));
        temps.put(StatutSuivi.PRIS_EN_CHARGE, Duration.ofHours(6));
        AnalyseHistorique analyse = new AnalyseHistorique(StatutSuivi.PRIS_EN_CHARGE, temps,
                Optional.of(Duration.ofHours(24)), Optional.empty(), 0);
        List<EntreeHistorique> historique = List.of(
                new EntreeHistorique(1L, null, StatutSuivi.SIGNALE, 10L, null, PUBLICATION),
                new EntreeHistorique(2L, StatutSuivi.SIGNALE, StatutSuivi.PRIS_EN_CHARGE, 10L, null,
                        PUBLICATION.plusHours(24)));
        return new SuiviDetail(5L, "Salle fermée", 10L, StatutSuivi.PRIS_EN_CHARGE,
                PUBLICATION.plusHours(24), analyse, historique);
    }

    // ------------------------------------------------------------ GET /{id}/suivi

    @Test
    void consulterRenvoieLeStatutLesIndicateursEtLaChronologie() throws Exception {
        when(service.consulter(5L)).thenReturn(detailPrisEnCharge());

        mockMvc.perform(get(URL + "/5/suivi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("PRIS_EN_CHARGE"))
                .andExpect(jsonPath("$.indicateurs.secondesParStatut.SIGNALE").value(86400))
                .andExpect(jsonPath("$.indicateurs.delaiPriseEnChargeSecondes").value(86400))
                .andExpect(jsonPath("$.indicateurs.delaiResolutionSecondes").doesNotExist())
                .andExpect(jsonPath("$.historique.length()").value(2))
                .andExpect(jsonPath("$.historique[1].ancienStatut").value("SIGNALE"));
    }

    @Test
    void consulterUnSignalementInconnuRenvoie404() throws Exception {
        when(service.consulter(99L)).thenThrow(new SignalementIntrouvableException(99L));

        mockMvc.perform(get(URL + "/99/suivi"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Aucun signalement trouvé avec l'identifiant 99"));
    }

    @Test
    void consulterUnBrouillonRenvoie409() throws Exception {
        when(service.consulter(6L)).thenThrow(new SignalementNonPublieException(6L));

        mockMvc.perform(get(URL + "/6/suivi"))
                .andExpect(status().isConflict());
    }

    // ------------------------------------------------------------ PATCH /{id}/suivi

    @Test
    void changerStatutTransmetLaDemandeEtRenvoieLeNouveauSuivi() throws Exception {
        when(service.changerStatut(5L, 10L, StatutSuivi.PRIS_EN_CHARGE, null)).thenReturn(detailPrisEnCharge());

        mockMvc.perform(patch(URL + "/5/suivi").param("etudiantId", "10")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\": \"PRIS_EN_CHARGE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("PRIS_EN_CHARGE"));
    }

    @Test
    void unRejetTransmetLeMotif() throws Exception {
        when(service.changerStatut(5L, 10L, StatutSuivi.REJETE, "Doublon du signalement 4"))
                .thenReturn(detailPrisEnCharge());

        mockMvc.perform(patch(URL + "/5/suivi").param("etudiantId", "10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"statut\": \"REJETE\", \"motif\": \"Doublon du signalement 4\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void sansStatutRenvoie400SansAppelerLeService() throws Exception {
        mockMvc.perform(patch(URL + "/5/suivi").param("etudiantId", "10")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.statut").exists());
        verifyNoInteractions(service);
    }

    @Test
    void unStatutInconnuOuUnEtudiantAbsentRenvoie400() throws Exception {
        mockMvc.perform(patch(URL + "/5/suivi").param("etudiantId", "10")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\": \"ANNULE\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch(URL + "/5/suivi")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\": \"RESOLU\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void unAutreEtudiantQueLAuteurRecoit403() throws Exception {
        when(service.changerStatut(eq(5L), eq(20L), any(), isNull()))
                .thenThrow(new ActionSuiviInterditeException(5L));

        mockMvc.perform(patch(URL + "/5/suivi").param("etudiantId", "20")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\": \"PRIS_EN_CHARGE\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unEtudiantInconnuRecoit404() throws Exception {
        when(service.changerStatut(eq(5L), anyLong(), any(), isNull()))
                .thenThrow(new EtudiantIntrouvableException(42L));

        mockMvc.perform(patch(URL + "/5/suivi").param("etudiantId", "42")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\": \"PRIS_EN_CHARGE\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void uneTransitionInterditeRenvoie409() throws Exception {
        when(service.changerStatut(5L, 10L, StatutSuivi.RESOLU, null))
                .thenThrow(new TransitionSuiviInterditeException(StatutSuivi.SIGNALE, StatutSuivi.RESOLU));

        mockMvc.perform(patch(URL + "/5/suivi").param("etudiantId", "10")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\": \"RESOLU\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void unRejetSansMotifOuAvecUnMotifTropCourtRenvoie400() throws Exception {
        when(service.changerStatut(5L, 10L, StatutSuivi.REJETE, null))
                .thenThrow(new MotifObligatoireException(StatutSuivi.SIGNALE, StatutSuivi.REJETE));
        when(service.changerStatut(5L, 10L, StatutSuivi.REJETE, "court"))
                .thenThrow(new IllegalArgumentException("Le motif doit contenir entre 10 et 500 caractères."));

        mockMvc.perform(patch(URL + "/5/suivi").param("etudiantId", "10")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\": \"REJETE\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch(URL + "/5/suivi").param("etudiantId", "10")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\": \"REJETE\", \"motif\": \"court\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Le motif doit contenir entre 10 et 500 caractères."));
    }

    // ------------------------------------------------------------ GET /stagnants

    @Test
    void stagnantsRenvoieLaListeTrieeAvecLesValeursArrondies() throws Exception {
        Stagnation stagnation = new Stagnation(5L, StatutSuivi.SIGNALE, Duration.ofDays(6), Duration.ofDays(3), 2.0);
        when(service.stagnants()).thenReturn(List.of(new SignalementStagnant("Salle fermée", stagnation)));

        mockMvc.perform(get(URL + "/stagnants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].signalementId").value(5))
                .andExpect(jsonPath("$[0].titre").value("Salle fermée"))
                .andExpect(jsonPath("$[0].ancienneteHeures").value(144))
                .andExpect(jsonPath("$[0].seuilJours").value(3))
                .andExpect(jsonPath("$[0].retardRelatif").value(2.0));
    }
}
