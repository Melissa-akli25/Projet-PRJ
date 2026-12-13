package fr.miageconnect.backend.gravite.domain;

import java.util.List;

public record EvaluationGravite(int score, NiveauGravite niveau, List<String> raisons) {

	public EvaluationGravite {
		raisons = List.copyOf(raisons);
	}
}