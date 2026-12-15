package fr.miageconnect.backend.controller;

/*
 * Usage de l'IA : tests de l'API écrits par l'IA (Claude) sur le modèle de RessourceControllerTest (F4),
 * relus et validés par Hélios LOTT.
 */

import fr.miageconnect.backend.domain.entraide.RapprocheurCompetences.TypeRapprochement;
import fr.miageconnect.backend.domain.entraide.StatutDemande;
import fr.miageconnect.backend.domain.entraide.TransitionStatutInterditeException;
import fr.miageconnect.backend.dto.entraide.ChangerStatutRequest;
import fr.miageconnect.backend.dto.entraide.DemandeResponse;
import fr.miageconnect.backend.dto.entraide.DemandeSimilaireResponse;
import fr.miageconnect.backend.dto.entraide.PublierDemandeRequest;
import fr.miageconnect.backend.dto.entraide.RapprochementResponse;
import fr.miageconnect.backend.dto.entraide.RapprochementResponse.SuggestionResponse;
import fr.miageconnect.backend.dto.entraide.SimilairesRequest;
import fr.miageconnect.backend.service.AuteurNonAutoriseException;
import fr.miageconnect.backend.service.DemandeEntraideService;
import fr.miageconnect.backend.service.EntraideIntrouvableException;
import fr.miageconnect.backend.service.EtudiantInactifException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class DemandeEntraideControllerTest {

    private static final String URL = "/api/v1/demandes-entraide";
    private static final String EN_TETE_ID = "X-Utilisateur-Id";
    private static final String DEMANDE_VALIDE = """
            {"matiereId": 3, "titre": "Comprendre le polymorphisme",
             "description": "Je ne comprends pas la liaison dynamique en Java.",
             "competences": ["Java", "POO"]}
            """;

    @Mock
    private DemandeEntraideService service;

    private MockMvc mockMvc;

    @BeforeEach
    void initialiser() {
        mockMvc = MockMvcBuilders.standaloneSetup(new DemandeEntraideController(service))
                .setControllerAdvice(new EntraideExceptionHandler())
                .build();
    }

    private static DemandeResponse reponse(StatutDemande statut) {
        LocalDateTime date = LocalDateTime.of(2026, 12, 7, 10, 0);
        return new DemandeResponse(7L, "Comprendre le polymorphisme",
                "Je ne comprends pas la liaison dynamique en Java.", statut,
                1L, 3L, "Java", List.of("Java", "POO"), date, date);
    }

    // ------------------------------------------------------------ publier

    @Test
    void publierRenvoie201AvecLocationEtStatutOuverte() throws Exception {
        when(service.publier(eq(1L), any(PublierDemandeRequest.class))).thenReturn(reponse(StatutDemande.OUVERTE));

        mockMvc.perform(post(URL).header(EN_TETE_ID, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(DEMANDE_VALIDE))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", URL + "/7"))
                .andExpect(jsonPath("$.statut").value("OUVERTE"))
                .andExpect(jsonPath("$.competences.length()").value(2));
    }

    @Test
    void publierAvecTitreTropCourtRenvoie400AvecLeChampEnErreur() throws Exception {
        mockMvc.perform(post(URL).header(EN_TETE_ID, "1").contentType(MediaType.APPLICATION_JSON).content("""
                        {"matiereId": 3, "titre": "Aide", "description": "Je ne comprends pas la liaison dynamique.",
                         "competences": ["Java"]}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.titre").exists());
        verifyNoInteractions(service);
    }

    @Test
    void publierSansCompetenceOuAvecPlusDeCinqRenvoie400() throws Exception {
        for (String competences : List.of("[]", "[\"a1\", \"a2\", \"a3\", \"a4\", \"a5\", \"a6\"]")) {
            mockMvc.perform(post(URL).header(EN_TETE_ID, "1").contentType(MediaType.APPLICATION_JSON).content("""
                            {"matiereId": 3, "titre": "Comprendre le polymorphisme",
                             "description": "Je ne comprends pas la liaison dynamique en Java.",
                             "competences": %s}
                            """.formatted(competences)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erreurs.competences").exists());
        }
        verifyNoInteractions(service);
    }

    @Test
    void publierSansEnTeteUtilisateurRenvoie400() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(DEMANDE_VALIDE))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void publierPourUneMatiereInconnueRenvoie404() throws Exception {
        when(service.publier(eq(1L), any(PublierDemandeRequest.class)))
                .thenThrow(new EntraideIntrouvableException("La matière 3 est introuvable."));

        mockMvc.perform(post(URL).header(EN_TETE_ID, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(DEMANDE_VALIDE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("La matière 3 est introuvable."));
    }

    @Test
    void publierParUnEtudiantInactifRenvoie422() throws Exception {
        when(service.publier(eq(1L), any(PublierDemandeRequest.class)))
                .thenThrow(new EtudiantInactifException("L'étudiant 1 est inactif et ne peut pas publier."));

        mockMvc.perform(post(URL).header(EN_TETE_ID, "1")
                        .contentType(MediaType.APPLICATION_JSON).content(DEMANDE_VALIDE))
                .andExpect(status().is(422));
    }

    // ------------------------------------------------------------ rechercher / consulter

    @Test
    void rechercherTransmetLesFiltresEtLaPagination() throws Exception {
        when(service.rechercher(3L, 5L, StatutDemande.OUVERTE, 1, 10))
                .thenReturn(List.of(reponse(StatutDemande.OUVERTE)));

        mockMvc.perform(get(URL).param("matiereId", "3").param("competenceId", "5")
                        .param("statut", "OUVERTE").param("page", "1").param("taille", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(7));
    }

    @Test
    void rechercherAvecUnStatutInconnuRenvoie400() throws Exception {
        mockMvc.perform(get(URL).param("statut", "ANNULEE"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void consulterUneDemandeInconnueRenvoie404() throws Exception {
        when(service.consulter(99L)).thenThrow(new EntraideIntrouvableException("La demande 99 est introuvable."));

        mockMvc.perform(get(URL + "/99"))
                .andExpect(status().isNotFound());
    }

    // ------------------------------------------------------------ statut

    @Test
    void changerStatutRenvoie200AvecLeNouveauStatut() throws Exception {
        when(service.changerStatut(7L, 1L, new ChangerStatutRequest(StatutDemande.EN_COURS)))
                .thenReturn(reponse(StatutDemande.EN_COURS));

        mockMvc.perform(patch(URL + "/7/statut").header(EN_TETE_ID, "1")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\": \"EN_COURS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("EN_COURS"));
    }

    @Test
    void changerStatutParUnAutreEtudiantRenvoie403() throws Exception {
        when(service.changerStatut(eq(7L), eq(2L), any(ChangerStatutRequest.class)))
                .thenThrow(new AuteurNonAutoriseException("Seul l'auteur de la demande peut changer son statut."));

        mockMvc.perform(patch(URL + "/7/statut").header(EN_TETE_ID, "2")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\": \"FERMEE\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void transitionInterditeRenvoie409() throws Exception {
        when(service.changerStatut(eq(7L), eq(1L), any(ChangerStatutRequest.class)))
                .thenThrow(new TransitionStatutInterditeException(StatutDemande.RESOLUE, StatutDemande.OUVERTE));

        mockMvc.perform(patch(URL + "/7/statut").header(EN_TETE_ID, "1")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\": \"OUVERTE\"}"))
                .andExpect(status().isConflict());
    }

    // ------------------------------------------------------------ algorithmes

    @Test
    void similairesRenvoieLesDemandesProchesAvecLeurScore() throws Exception {
        when(service.similaires(any(SimilairesRequest.class)))
                .thenReturn(List.of(new DemandeSimilaireResponse(1L, "Problème avec le polymorphisme en Java", 0.76)));

        mockMvc.perform(post(URL + "/similaires").contentType(MediaType.APPLICATION_JSON).content("""
                        {"matiereId": 3, "titre": "Comprendre l'héritage et le polymorphisme",
                         "competences": ["poo", "java"]}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].score").value(0.76));
    }

    @Test
    void rapprochementRenvoieLesSuggestions() throws Exception {
        when(service.rapprocher("Programation objet")).thenReturn(new RapprochementResponse(
                TypeRapprochement.SUGGESTIONS, "Programation objet",
                List.of(new SuggestionResponse("Programmation objet", 0.95))));

        mockMvc.perform(get("/api/v1/competences/rapprochement").param("libelle", "Programation objet"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("SUGGESTIONS"))
                .andExpect(jsonPath("$.suggestions[0].competence").value("Programmation objet"));
        verify(service).rapprocher("Programation objet");
    }

    @Test
    void rapprochementDUnLibelleVideRenvoie400() throws Exception {
        when(service.rapprocher("!!!")).thenThrow(new IllegalArgumentException("Le libellé de compétence est vide."));

        mockMvc.perform(get("/api/v1/competences/rapprochement").param("libelle", "!!!"))
                .andExpect(status().isBadRequest());
    }
}
