package fr.miageconnect.backend.equivalence.adapters.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.miageconnect.backend.equivalence.application.CreateSubject;
import fr.miageconnect.backend.equivalence.application.SubjectRepository;
import fr.miageconnect.backend.equivalence.application.UniversityNotFoundException;
import fr.miageconnect.backend.equivalence.domain.Subject;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

@WebMvcTest(SubjectController.class)
class SubjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateSubject createSubject;

    @MockitoBean
    private SubjectRepository subjectRepository;

    @Test
    void listeLesMatieresEnregistrees() throws Exception {
        when(subjectRepository.findAll()).thenReturn(List.of(
                new Subject(5L, "Bases de donnees", "SQL jointures", 6, 10L),
                new Subject(6L, "Algorithmique", "Tri et graphes", 5, 20L)));

        mockMvc.perform(get("/api/v1/subjects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[0].title").value("Bases de donnees"))
                .andExpect(jsonPath("$[0].content").value("SQL jointures"))
                .andExpect(jsonPath("$[0].ects").value(6))
                .andExpect(jsonPath("$[0].universityId").value(10))
                .andExpect(jsonPath("$[1].id").value(6))
                .andExpect(jsonPath("$[1].universityId").value(20));
    }

    @Test
    void listeVideSiAucuneMatiereEnregistree() throws Exception {
        when(subjectRepository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/subjects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void creeLaMatiereEtRetourne201() throws Exception {
        when(createSubject.execute("Bases de donnees", "SQL jointures", 6, 10L))
                .thenReturn(new Subject(5L, "Bases de donnees", "SQL jointures", 6, 10L));

        mockMvc.perform(post("/api/v1/subjects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Bases de donnees", "content": "SQL jointures", "ects": 6, "universityId": 10}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.title").value("Bases de donnees"))
                .andExpect(jsonPath("$.ects").value(6))
                .andExpect(jsonPath("$.universityId").value(10));
    }

    @Test
    void universiteInconnueRetourne404() throws Exception {
        when(createSubject.execute("Bases de donnees", "SQL jointures", 6, 99L))
                .thenThrow(new UniversityNotFoundException(99L));

        mockMvc.perform(post("/api/v1/subjects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Bases de donnees", "content": "SQL jointures", "ects": 6, "universityId": 99}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void titreVideRetourne400() throws Exception {
        mockMvc.perform(post("/api/v1/subjects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "", "content": "SQL jointures", "ects": 6, "universityId": 10}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void ectsNegatifRetourne400() throws Exception {
        mockMvc.perform(post("/api/v1/subjects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Bases de donnees", "content": "SQL jointures", "ects": -2, "universityId": 10}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void universityIdManquantRetourne400() throws Exception {
        mockMvc.perform(post("/api/v1/subjects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Bases de donnees", "content": "SQL jointures", "ects": 6}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
