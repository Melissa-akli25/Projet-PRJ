package fr.miageconnect.backend.gravite.adapters.web;

import fr.miageconnect.backend.gravite.application.BlocageEvalue;
import fr.miageconnect.backend.gravite.application.ServiceGravite;
import fr.miageconnect.backend.gravite.application.UniversiteIntrouvableException;
import fr.miageconnect.backend.gravite.domain.Blocage;
import fr.miageconnect.backend.gravite.domain.EvaluationGravite;
import fr.miageconnect.backend.gravite.domain.NiveauGravite;
import fr.miageconnect.backend.gravite.domain.Observation;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GraviteControllerTest {

	private final ServiceGravite service = mock(ServiceGravite.class);
	private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new GraviteController(service)).build();

	@Test
	void renvoie_200_avec_les_blocages_evalues() throws Exception {
		Blocage blocage = new Blocage(List.of(new Observation(1, Instant.parse("2026-12-14T08:00:00Z"), 2),
				new Observation(2, Instant.parse("2026-12-14T09:00:00Z"), 3)));
		EvaluationGravite evaluation = new EvaluationGravite(53, NiveauGravite.ELEVE,
				List.of("2 personnes différentes ont signalé ce blocage"));
		when(service.evaluerUniversite(1L)).thenReturn(List.of(new BlocageEvalue(blocage, evaluation)));

		mvc.perform(get("/api/v1/universites/1/blocages")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].score").value(53)).andExpect(jsonPath("$[0].niveau").value("ELEVE"))
				.andExpect(jsonPath("$[0].nombreAuteurs").value(2)).andExpect(jsonPath("$[0].confirmations").value(5))
				.andExpect(jsonPath("$[0].dureeMinutes").value(60));
	}

	@Test
	void renvoie_200_et_une_liste_vide_sans_blocage() throws Exception {
		when(service.evaluerUniversite(1L)).thenReturn(List.of());

		mvc.perform(get("/api/v1/universites/1/blocages")).andExpect(status().isOk())
				.andExpect(jsonPath("$").isEmpty());
	}

	@Test
	void renvoie_404_pour_une_universite_inconnue() throws Exception {
		when(service.evaluerUniversite(99L)).thenThrow(new UniversiteIntrouvableException(99L));

		mvc.perform(get("/api/v1/universites/99/blocages")).andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Université introuvable : 99"));
	}

	@Test
	void renvoie_400_pour_un_identifiant_non_numerique() throws Exception {
		mvc.perform(get("/api/v1/universites/abc/blocages")).andExpect(status().isBadRequest());
	}
}