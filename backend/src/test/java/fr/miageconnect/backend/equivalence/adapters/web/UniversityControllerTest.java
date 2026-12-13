package fr.miageconnect.backend.equivalence.adapters.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.miageconnect.backend.entity.Universite;
import fr.miageconnect.backend.equivalence.adapters.UniversiteJpaRepository;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.test.util.ReflectionTestUtils;

@WebMvcTest(UniversityController.class)
class UniversityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UniversiteJpaRepository repository;

    @Test
    void retourneLesUniversites() throws Exception {
        Universite universite = new Universite();
        ReflectionTestUtils.setField(universite, "id", 1L);
        universite.setNom("Université Nanterre");
        universite.setVille("Paris");
        universite.setPays("France");
        when(repository.findAll()).thenReturn(List.of(universite));

        mockMvc.perform(get("/api/v1/universities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Université Nanterre"))
                .andExpect(jsonPath("$[0].city").value("Paris"))
                .andExpect(jsonPath("$[0].country").value("France"));
    }

    @Test
    void retourneUneListeVideSiAucuneUniversite() throws Exception {
        when(repository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/universities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}