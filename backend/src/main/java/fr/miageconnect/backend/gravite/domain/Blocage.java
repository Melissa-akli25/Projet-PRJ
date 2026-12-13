package fr.miageconnect.backend.gravite.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public record Blocage(List<Observation> observations) {

	public Blocage {
		if (observations == null || observations.isEmpty()) {
			throw new IllegalArgumentException("Un blocage contient au moins une observation");
		}
		observations = List.copyOf(observations);
	}

	public Instant debut() {
		return observations.get(0).horodatage();
	}

	public Instant derniereObservation() {
		return observations.get(observations.size() - 1).horodatage();
	}

	public Duration duree() {
		return Duration.between(debut(), derniereObservation());
	}

	public int nombreObservations() {
		return observations.size();
	}

	public long nombreAuteursDistincts() {
		return observations.stream().map(Observation::auteurId).distinct().count();
	}

	public long totalConfirmations() {
		return observations.stream().mapToLong(Observation::confirmations).sum();
	}

	public boolean estEnCours(Instant maintenant, Duration ecartMax) {
		return Duration.between(derniereObservation(), maintenant).compareTo(ecartMax) <= 0;
	}
}