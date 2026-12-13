package fr.miageconnect.backend.gravite.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NiveauGraviteTest {

	@ParameterizedTest
	@CsvSource({ "0,FAIBLE", "24,FAIBLE", "25,MODERE", "49,MODERE", "50,ELEVE", "74,ELEVE", "75,CRITIQUE",
			"100,CRITIQUE" })
	void determineLeNiveauSelonLeScore(int score, NiveauGravite attendu) {
		assertEquals(attendu, NiveauGravite.depuisScore(score));
	}

	@Test
	void refuseUnScoreHorsBornes() {
		assertThrows(IllegalArgumentException.class, () -> NiveauGravite.depuisScore(-1));
		assertThrows(IllegalArgumentException.class, () -> NiveauGravite.depuisScore(101));
	}
}