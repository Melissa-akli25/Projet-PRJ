package fr.miageconnect.backend.gravite.adapters;

import fr.miageconnect.backend.gravite.application.SignalementPublie;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SignalementsUniversiteJpaTest {

	private final GraviteJpaRepository repository = mock(GraviteJpaRepository.class);
	private final Clock horloge = Clock.fixed(Instant.parse("2026-12-14T10:00:00Z"), ZoneId.of("Europe/Paris"));
	private final SignalementsUniversiteJpa adapter = new SignalementsUniversiteJpa(repository, horloge);

	@Test
	void convertit_les_lignes_en_signalements_publies_avec_le_fuseau_du_serveur() {
		when(repository.lignesPubliees(1L))
				.thenReturn(List.of(new LigneSignalement(7L, LocalDateTime.of(2026, 12, 14, 9, 0), 3L)));

		List<SignalementPublie> resultat = adapter.publiesPourUniversite(1L);

		assertEquals(List.of(new SignalementPublie(7L, Instant.parse("2026-12-14T08:00:00Z"), 3L)), resultat);
	}

	@Test
	void renvoie_une_liste_vide_sans_signalement_publie() {
		when(repository.lignesPubliees(1L)).thenReturn(List.of());

		assertTrue(adapter.publiesPourUniversite(1L).isEmpty());
	}

	@Test
	void reconnait_une_universite_existante() {
		when(repository.compterUniversites(1L)).thenReturn(1L);

		assertTrue(adapter.universiteExiste(1L));
	}

	@Test
	void reconnait_une_universite_inexistante() {
		when(repository.compterUniversites(2L)).thenReturn(0L);

		assertFalse(adapter.universiteExiste(2L));
	}
}