package fr.miageconnect.backend.controller;

import fr.miageconnect.backend.domain.ressource.AccesInterditException;
import fr.miageconnect.backend.domain.ressource.Lecteur;
import fr.miageconnect.backend.domain.ressource.RegleMetierException;
import fr.miageconnect.backend.domain.ressource.StatutRessource;
import fr.miageconnect.backend.domain.ressource.TypeOrigine;
import fr.miageconnect.backend.domain.ressource.Visibilite;
import fr.miageconnect.backend.dto.ressource.CreerRessourceRequest;
import fr.miageconnect.backend.dto.ressource.RessourceResponse;
import fr.miageconnect.backend.dto.ressource.ValiderRessourceRequest;
import fr.miageconnect.backend.service.ElementIntrouvableException;
import fr.miageconnect.backend.service.RessourceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RessourceControllerTest {

    private static final String URL = "/api/v1/ressources";
    private static final String EN_TETE_TYPE = "X-Utilisateur-Type";
    private static final String EN_TETE_ID = "X-Utilisateur-Id";

    @Mock
    private RessourceService ressourceService;

    private MockMvc mockMvc;

    @BeforeEach
    void initialiser() {
        mockMvc = MockMvcBuilders.standaloneSetup(new RessourceController(ressourceService))
                .setControllerAdvice(new RessourceExceptionHandler())
                .build();
    }

    @Test
    void creerRenvoie201AvecLaRessourceCreee() throws Exception {
        when(ressourceService.creer(eq(Lecteur.etudiant(1L)), any(CreerRessourceRequest.class)))
                .thenReturn(reponse(StatutRessource.EN_ATTENTE_VALIDATION));

        mockMvc.perform(post(URL)
                        .header(EN_TETE_TYPE, "ETUDIANT")
                        .header(EN_TETE_ID, "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre": "Cours SQL", "lien": "https://exemple.fr/sql.pdf",
                                 "typeOrigine": "COURS_PROFESSEUR", "visibilite": "RESTREINT",
                                 "professeurValidateurId": 10}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/ressources/5"))
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE_VALIDATION"));
    }

    @Test
    void creerSansTitreRenvoie400AvecLeDetailDeLErreur() throws Exception {
        mockMvc.perform(post(URL)
                        .header(EN_TETE_TYPE, "ETUDIANT")
                        .header(EN_TETE_ID, "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"lien": "https://exemple.fr/sql.pdf", "typeOrigine": "ORIGINAL", "visibilite": "PUBLIC"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.titre").exists());

        verifyNoInteractions(ressourceService);
    }

    @Test
    void regleMetierNonRespecteeRenvoie400() throws Exception {
        when(ressourceService.creer(any(), any()))
                .thenThrow(new RegleMetierException("Un professeur validateur est obligatoire pour une ressource issue d'un cours."));

        mockMvc.perform(post(URL)
                        .header(EN_TETE_TYPE, "ETUDIANT")
                        .header(EN_TETE_ID, "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titre": "Cours SQL", "lien": "https://exemple.fr/sql.pdf",
                                 "typeOrigine": "COURS_PROFESSEUR", "visibilite": "PUBLIC"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void requeteSansIdentiteRenvoie400() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(ressourceService);
    }

    @Test
    void consulterSansDroitRenvoie403() throws Exception {
        when(ressourceService.consulter(5L, Lecteur.etudiant(2L)))
                .thenThrow(new AccesInterditException("Vous n'avez pas accès à cette ressource."));

        mockMvc.perform(get(URL + "/5")
                        .header(EN_TETE_TYPE, "ETUDIANT")
                        .header(EN_TETE_ID, "2"))
                .andExpect(status().isForbidden());
    }

    @Test
    void consulterUneRessourceInexistanteRenvoie404() throws Exception {
        when(ressourceService.consulter(99L, Lecteur.etudiant(1L)))
                .thenThrow(new ElementIntrouvableException("Ressource 99 introuvable."));

        mockMvc.perform(get(URL + "/99")
                        .header(EN_TETE_TYPE, "ETUDIANT")
                        .header(EN_TETE_ID, "1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void validerRenvoie200AvecLaRessourcePubliee() throws Exception {
        when(ressourceService.valider(eq(5L), eq(Lecteur.professeur(10L)), any(ValiderRessourceRequest.class)))
                .thenReturn(reponse(StatutRessource.PUBLIEE));

        mockMvc.perform(patch(URL + "/5/validation")
                        .header(EN_TETE_TYPE, "PROFESSEUR")
                        .header(EN_TETE_ID, "10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"acceptee": true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("PUBLIEE"));
    }

    private static RessourceResponse reponse(StatutRessource statut) {
        return new RessourceResponse(5L, "Cours SQL", null, "https://exemple.fr/sql.pdf",
                TypeOrigine.COURS_PROFESSEUR, statut, Visibilite.RESTREINT, 1L, 10L, null);
    }
}