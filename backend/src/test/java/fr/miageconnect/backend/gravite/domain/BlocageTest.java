package fr.miageconnect.backend.gravite.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BlocageTest {

	private static final Instant HUIT_HEURES = Instant.parse("2026-12-14T08:00:00Z");

	@Test
	void additionneLesConfirmationsDeSesSignalements() {
		Blocage blocage = new Blocage(
				List.of(new Observation(1, HUIT_HEURES, 2), new Observation(2, HUIT_HEURES.plusSeconds(60), 3)));

		assertEquals(5, blocage.totalConfirmations());
	}

	@Test
	void refuseUnBlocageSansObservation() {
		assertThrows(IllegalArgumentException.class, () -> new Blocage(List.of()));
	}

	@Test
	void refuseUnNombreDeConfirmationsNegatif() {
		assertThrows(IllegalArgumentException.class, () -> new Observation(1, HUIT_HEURES, -1));
	}
}