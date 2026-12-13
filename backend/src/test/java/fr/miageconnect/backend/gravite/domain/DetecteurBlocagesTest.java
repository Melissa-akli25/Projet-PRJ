package fr.miageconnect.backend.gravite.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DetecteurBlocagesTest {

	private static final Instant HUIT_HEURES = Instant.parse("2026-12-14T08:00:00Z");

	private final DetecteurBlocages detecteur = new DetecteurBlocages(Duration.ofHours(1));

	private Observation observation(long auteurId, int minutesApresHuitHeures) {
		return new Observation(auteurId, HUIT_HEURES.plus(Duration.ofMinutes(minutesApresHuitHeures)));
	}

	@Test
	void regroupeDesSignalementsRapprochesEnUnSeulBlocage() {
		List<Blocage> blocages = detecteur
				.regrouper(List.of(observation(1, 0), observation(2, 15), observation(3, 30), observation(4, 60)));

		assertEquals(1, blocages.size());
		assertEquals(Duration.ofHours(1), blocages.get(0).duree());
		assertEquals(4, blocages.get(0).nombreObservations());
	}

	@Test
	void separeDesSignalementsTropEloignes() {
		List<Blocage> blocages = detecteur
				.regrouper(List.of(observation(1, 0), observation(2, 15), observation(3, 360)));

		assertEquals(2, blocages.size());
		assertEquals(2, blocages.get(0).nombreObservations());
		assertEquals(1, blocages.get(1).nombreObservations());
	}

	@Test
	void trieUneListeDesordonneeAvantDeRegrouper() {
		List<Blocage> blocages = detecteur
				.regrouper(List.of(observation(3, 30), observation(1, 0), observation(2, 15)));

		assertEquals(1, blocages.size());
		assertEquals(HUIT_HEURES, blocages.get(0).debut());
	}

	@Test
	void unEcartEgalAuSeuilResteDansLeMemeBlocage() {
		List<Blocage> blocages = detecteur.regrouper(List.of(observation(1, 0), observation(2, 60)));

		assertEquals(1, blocages.size());
	}

	@Test
	void uneListeVideNeDonneAucunBlocage() {
		assertTrue(detecteur.regrouper(List.of()).isEmpty());
	}

	@Test
	void compteLesAuteursDistincts() {
		Blocage blocage = detecteur.regrouper(List.of(observation(1, 0), observation(1, 10), observation(2, 20)))
				.get(0);

		assertEquals(3, blocage.nombreObservations());
		assertEquals(2, blocage.nombreAuteursDistincts());
	}

	@Test
	void distingueUnBlocageEnCoursDUnBlocageTermine() {
		Blocage blocage = detecteur.regrouper(List.of(observation(1, 0), observation(2, 30))).get(0);

		assertTrue(blocage.estEnCours(HUIT_HEURES.plus(Duration.ofMinutes(60)), Duration.ofHours(1)));
		assertFalse(blocage.estEnCours(HUIT_HEURES.plus(Duration.ofHours(5)), Duration.ofHours(1)));
	}

	@Test
	void refuseUnEcartMaximalNulOuNegatif() {
		assertThrows(IllegalArgumentException.class, () -> new DetecteurBlocages(Duration.ZERO));
		assertThrows(IllegalArgumentException.class, () -> new DetecteurBlocages(Duration.ofMinutes(-5)));
	}
}