package fr.miageconnect.backend.gravite.adapters.web;

import fr.miageconnect.backend.gravite.application.BlocageEvalue;

import java.time.Instant;
import java.util.List;

public record BlocageDto(Instant debut, Instant derniereObservation, long dureeMinutes, long nombreSignalements,
		long nombreAuteurs, long confirmations, int score, String niveau, List<String> raisons) {

	public static BlocageDto depuis(BlocageEvalue evalue) {
		var blocage = evalue.blocage();
		var evaluation = evalue.evaluation();
		return new BlocageDto(blocage.debut(), blocage.derniereObservation(), blocage.duree().toMinutes(),
				blocage.nombreObservations(), blocage.nombreAuteursDistincts(), blocage.totalConfirmations(),
				evaluation.score(), evaluation.niveau().name(), evaluation.raisons());
	}
}