package fr.miageconnect.backend.gravite.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluateurGraviteTest {

	private static final Instant HUIT_HEURES = Instant.parse("2026-12-14T08:00:00Z");

	private final EvaluateurGravite evaluateur = new EvaluateurGravite(ParametresGravite.parDefaut());

	private Instant apres(int minutes) {
		return HUIT_HEURES.plus(Duration.ofMinutes(minutes));
	}

	private Observation observation(long auteurId, int minutes) {
		return new Observation(auteurId, apres(minutes));
	}

	private Blocage blocageDeQuatreSignalements() {
		return new Blocage(List.of(observation(1, 0), observation(2, 15), observation(3, 30), observation(4, 60)));
	}

	private Blocage blocageMassif() {
		List<Observation> observations = new ArrayList<>();
		for (int i = 0; i <= 9; i++) {
			observations.add(observation(i + 1, i * 20));
		}
		return new Blocage(observations);
	}

	@Test
	void evalueUnBlocageDeQuatreSignalementsSurUneHeureCommeEleve() {
		EvaluationGravite evaluation = evaluateur.evaluer(blocageDeQuatreSignalements(), 0, apres(60));

		assertEquals(53, evaluation.score());
		assertEquals(NiveauGravite.ELEVE, evaluation.niveau());
	}

	@Test
	void evalueUnSignalementIsoleCommeFaible() {
		Blocage blocage = new Blocage(List.of(observation(1, 0)));

		EvaluationGravite evaluation = evaluateur.evaluer(blocage, 0, apres(0));

		assertEquals(21, evaluation.score());
		assertEquals(NiveauGravite.FAIBLE, evaluation.niveau());
	}

	@Test
	void evalueUnBlocageMassifCommeCritique() {
		EvaluationGravite evaluation = evaluateur.evaluer(blocageMassif(), 10, apres(180));

		assertEquals(100, evaluation.score());
		assertEquals(NiveauGravite.CRITIQUE, evaluation.niveau());
	}

	@Test
	void neDepassePasCentMemeAvecDesValeursExtremes() {
		EvaluationGravite evaluation = evaluateur.evaluer(blocageMassif(), 1_000, apres(180));

		assertEquals(100, evaluation.score());
	}

	@Test
	void lesConfirmationsAugmententLeScore() {
		EvaluationGravite sans = evaluateur.evaluer(blocageDeQuatreSignalements(), 0, apres(60));
		EvaluationGravite avec = evaluateur.evaluer(blocageDeQuatreSignalements(), 5, apres(60));

		assertEquals(73, avec.score());
		assertTrue(avec.score() > sans.score());
	}

	@Test
	void unBlocageTermineEstMoinsGraveQuUnBlocageEnCours() {
		Blocage blocage = new Blocage(List.of(observation(1, 0), observation(2, 30)));

		EvaluationGravite enCours = evaluateur.evaluer(blocage, 0, apres(60));
		EvaluationGravite termine = evaluateur.evaluer(blocage, 0, apres(600));

		assertTrue(termine.score() < enCours.score());
		assertTrue(termine.raisons().stream().anyMatch(raison -> raison.contains("terminé")));
	}

	@Test
	void expliqueLeScoreParDesRaisons() {
		EvaluationGravite evaluation = evaluateur.evaluer(blocageDeQuatreSignalements(), 0, apres(60));

		assertTrue(evaluation.raisons().stream().anyMatch(raison -> raison.contains("4 personnes")));
		assertTrue(evaluation.raisons().stream().anyMatch(raison -> raison.contains("1 h 00")));
		assertTrue(evaluation.raisons().stream().anyMatch(raison -> raison.contains("en cours")));
	}

	@Test
	void refuseUnNombreDeConfirmationsNegatif() {
		assertThrows(IllegalArgumentException.class,
				() -> evaluateur.evaluer(blocageDeQuatreSignalements(), -1, apres(60)));
	}
}