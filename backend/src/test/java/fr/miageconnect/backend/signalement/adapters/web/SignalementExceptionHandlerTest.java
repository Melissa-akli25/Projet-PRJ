package fr.miageconnect.backend.signalement.adapters.web;

import fr.miageconnect.backend.signalement.application.AuteurNePeutConfirmerException;
import fr.miageconnect.backend.signalement.application.ConfirmationActiveIntrouvableException;
import fr.miageconnect.backend.signalement.application.ConfirmationDejaActiveException;
import fr.miageconnect.backend.signalement.application.DonneesSignalementInvalidesException;
import fr.miageconnect.backend.signalement.application.EtudiantIntrouvableException;
import fr.miageconnect.backend.signalement.application.PublicationSignalementInterditeException;
import fr.miageconnect.backend.signalement.application.SignalementDejaPublieException;
import fr.miageconnect.backend.signalement.application.SignalementIntrouvableException;
import fr.miageconnect.backend.signalement.application.SignalementNonPublieException;
import fr.miageconnect.backend.signalement.application.SignalementConfirmationService;
import fr.miageconnect.backend.signalement.application.SignalementService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpServletRequest;

import java.sql.SQLIntegrityConstraintViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SignalementController.class)
class SignalementExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SignalementService signalementService;

    @MockitoBean
    private SignalementConfirmationService signalementConfirmationService;

    private final SignalementExceptionHandler handler = new SignalementExceptionHandler();

    @Test
    void mappeLesExceptionsMetierVersLesCodesHttpAttendus() {
        verifierExceptionMetier(new DonneesSignalementInvalidesException("Données invalides"), HttpStatus.BAD_REQUEST);
        verifierExceptionMetier(new EtudiantIntrouvableException(5L), HttpStatus.NOT_FOUND);
        verifierExceptionMetier(new SignalementIntrouvableException(12L), HttpStatus.NOT_FOUND);
        verifierExceptionMetier(new PublicationSignalementInterditeException(12L), HttpStatus.FORBIDDEN);
        verifierExceptionMetier(new SignalementDejaPublieException(12L), HttpStatus.CONFLICT);
        verifierExceptionMetier(new SignalementNonPublieException(12L), HttpStatus.CONFLICT);
        verifierExceptionMetier(new AuteurNePeutConfirmerException(12L), HttpStatus.CONFLICT);
        verifierExceptionMetier(new ConfirmationDejaActiveException(12L, 5L), HttpStatus.CONFLICT);
        verifierExceptionMetier(new ConfirmationActiveIntrouvableException(12L, 5L), HttpStatus.NOT_FOUND);
    }

    @Test
    void construitLeDtoErreurAvecStatutMessageEtChemin() {
        DonneesSignalementInvalidesException exception =
                new DonneesSignalementInvalidesException("Le titre est obligatoire");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/signalements");

        var response = handler.gererExceptionMetier(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo(new ApiErrorResponse(
                400, "Le titre est obligatoire", "/api/v1/signalements"));
    }

    @Test
    void retourneUnDtoErreurPourUneValidationDeCorps() throws Exception {
        mockMvc.perform(post("/api/v1/signalements")
                        .contentType("application/json")
                        .content("""
                                {"etudiantId": null, "titre": " ", "description": "Texte", "statut": null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("etudiantId")))
                .andExpect(jsonPath("$.path").value("/api/v1/signalements"));
    }

    @Test
    void retourneUnDtoErreurPourUnParametreObligatoireAbsent() throws Exception {
        mockMvc.perform(get("/api/v1/signalements"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Le paramètre obligatoire 'etudiantId' est absent."))
                .andExpect(jsonPath("$.path").value("/api/v1/signalements"));
    }

    @Test
    void retourneUnDtoErreurPourUnParametreInvalide() throws Exception {
        mockMvc.perform(get("/api/v1/signalements").param("etudiantId", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Le paramètre 'etudiantId' a une valeur invalide."))
                .andExpect(jsonPath("$.path").value("/api/v1/signalements"));
    }

    @Test
    void retourneUnDtoErreurPourUnIdentifiantDeCheminInvalide() throws Exception {
        mockMvc.perform(patch("/api/v1/signalements/abc/publication").param("etudiantId", "5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Le paramètre 'id' a une valeur invalide."))
                .andExpect(jsonPath("$.path").value("/api/v1/signalements/abc/publication"));
    }

    @Test
    void retourneUnDtoErreurPourUnJsonMalForme() throws Exception {
        mockMvc.perform(post("/api/v1/signalements")
                        .contentType("application/json")
                        .content("{\"etudiantId\":5,"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Le corps JSON est invalide."))
                .andExpect(jsonPath("$.path").value("/api/v1/signalements"));
    }

    @Test
    void traduitUniquementLaViolationDeLaContrainteUniqueDesConfirmationsActives() {
        SQLExceptionMaker sqlErreur = new SQLExceptionMaker();
        DataIntegrityViolationException exception = new DataIntegrityViolationException(
                "Échec d'intégrité", sqlErreur.exception());
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/signalements/12/confirmations");

        var response = handler.gererViolationIntegrite(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isEqualTo(new ApiErrorResponse(
                409,
                "Une confirmation active existe déjà pour cet étudiant et ce signalement.",
                "/api/v1/signalements/12/confirmations"));
    }

    @Test
    void neTransformePasUneAutreErreurDIntegriteEnConflit() {
        DataIntegrityViolationException exception = new DataIntegrityViolationException("Autre erreur SQL");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/signalements/12/confirmations");

        assertThatThrownBy(() -> handler.gererViolationIntegrite(exception, request))
                .isSameAs(exception);
    }

    private void verifierExceptionMetier(RuntimeException exception, HttpStatus attendu) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/signalements/12/confirmations");

        var response = handler.gererExceptionMetier(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(attendu);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(attendu.value());
        assertThat(response.getBody().message()).isEqualTo(exception.getMessage());
        assertThat(response.getBody().path()).isEqualTo(request.getRequestURI());
    }

    private static final class SQLExceptionMaker {
        private java.sql.SQLException exception() {
            return new SQLIntegrityConstraintViolationException(
                    "Duplicate entry '12-5' for key 'uq_signalement_confirmation_active'",
                    "23000",
                    1062);
        }
    }
}
