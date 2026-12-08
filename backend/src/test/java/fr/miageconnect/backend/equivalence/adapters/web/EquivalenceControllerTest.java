package fr.miageconnect.backend.equivalence.adapters.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.miageconnect.backend.equivalence.application.FindEquivalentSubjects;
import fr.miageconnect.backend.equivalence.application.SearchEquivalentSubjectsByText;
import fr.miageconnect.backend.equivalence.application.SubjectNotFoundException;
import fr.miageconnect.backend.equivalence.domain.SimilarityScore;
import fr.miageconnect.backend.equivalence.domain.Subject;
import fr.miageconnect.backend.equivalence.domain.SubjectMatch;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EquivalenceController.class)
class EquivalenceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FindEquivalentSubjects findEquivalentSubjects;

    @MockitoBean
    private SearchEquivalentSubjectsByText searchEquivalentSubjectsByText;

    @Test
    void retourneLesMatieresEquivalentesPourUneMatiereSelectionnee() throws Exception {
        Subject candidate = new Subject(2L, "Base de donnees", "SQL jointures", 6, 20L);
        when(findEquivalentSubjects.execute(1L, 0.30, 10))
                .thenReturn(List.of(new SubjectMatch(candidate, new SimilarityScore(0.8))));

        mockMvc.perform(get("/api/v1/subjects/1/equivalents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].title").value("Base de donnees"))
                .andExpect(jsonPath("$[0].universityId").value(20))
                .andExpect(jsonPath("$[0].score").value(0.8));
    }

    @Test
    void recherchePourUneMatiereSelectionneeAccepteScoreEtLimite() throws Exception {
        Subject candidate = new Subject(2L, "Base de donnees", "SQL jointures", 6, 20L);
        when(findEquivalentSubjects.execute(1L, 0.6, 5))
                .thenReturn(List.of(new SubjectMatch(candidate, new SimilarityScore(0.8))));

        mockMvc.perform(get("/api/v1/subjects/1/equivalents")
                        .param("minScore", "0.6")
                        .param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].score").value(0.8));
    }

    @Test
    void matiereInconnueRetourne404() throws Exception {
        when(findEquivalentSubjects.execute(99L, 0.30, 10))
                .thenThrow(new SubjectNotFoundException(99L));

        mockMvc.perform(get("/api/v1/subjects/99/equivalents"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void idNonNumeriqueRetourne400() throws Exception {
        mockMvc.perform(get("/api/v1/subjects/abc/equivalents"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void rechercheParTexteUtiliseLesValeursParDefaut() throws Exception {
        Subject candidate = new Subject(2L, "Base de donnees", "SQL jointures", 6, 20L);
        when(searchEquivalentSubjectsByText.execute("Bases de donnees", "SQL jointures", 10L, 0.30, 10))
                .thenReturn(List.of(new SubjectMatch(candidate, new SimilarityScore(0.8))));

        mockMvc.perform(post("/api/v1/subjects/equivalents/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Bases de donnees", "content": "SQL jointures", "sourceUniversityId": 10}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].universityId").value(20))
                .andExpect(jsonPath("$[0].score").value(0.8));
    }

    @Test
    void rechercheParTexteAvecTitreVideRetourne400() throws Exception {
        mockMvc.perform(post("/api/v1/subjects/equivalents/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "", "content": "SQL jointures", "sourceUniversityId": 10}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void rechercheParTexteAvecScoreMinimumHorsBornesRetourne400() throws Exception {
        mockMvc.perform(post("/api/v1/subjects/equivalents/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Bases de donnees", "content": "SQL jointures", "sourceUniversityId": 10, "minScore": 1.5}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void rechercheParTexteTransmetLeScoreMinimumEtLaLimite() throws Exception {
        Subject candidate = new Subject(3L, "Algorithmique", "tri graphes", 6, 30L);
        when(searchEquivalentSubjectsByText.execute("Algo", "tri graphes", 10L, 0.5, 3))
                .thenReturn(List.of(new SubjectMatch(candidate, new SimilarityScore(0.9))));

        mockMvc.perform(post("/api/v1/subjects/equivalents/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Algo", "content": "tri graphes", "sourceUniversityId": 10, "minScore": 0.5, "limit": 3}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(3))
                .andExpect(jsonPath("$[0].score").value(0.9));
    }

    @Test
    void rechercheParTexteSansUniversiteSourceRetourne400() throws Exception {
        mockMvc.perform(post("/api/v1/subjects/equivalents/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Bases de donnees", "content": "SQL jointures"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void rechercheParTexteAvecUniversiteSourceNonPositiveRetourne400() throws Exception {
        mockMvc.perform(post("/api/v1/subjects/equivalents/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Bases de donnees", "content": "SQL jointures", "sourceUniversityId": 0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
