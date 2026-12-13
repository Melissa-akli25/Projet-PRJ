package fr.miageconnect.backend.gravite.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class DetecteurBlocages {

	private final Duration ecartMax;

	public DetecteurBlocages(Duration ecartMax) {
		if (ecartMax == null || ecartMax.isZero() || ecartMax.isNegative()) {
			throw new IllegalArgumentException("L'écart maximal doit être strictement positif");
		}
		this.ecartMax = ecartMax;
	}

	public List<Blocage> regrouper(List<Observation> observations) {
		List<Observation> triees = observations.stream().sorted(Comparator.comparing(Observation::horodatage)).toList();

		List<Blocage> blocages = new ArrayList<>();
		List<Observation> courant = new ArrayList<>();
		Instant dernier = null;

		for (Observation observation : triees) {
			if (dernier != null && Duration.between(dernier, observation.horodatage()).compareTo(ecartMax) > 0) {
				blocages.add(new Blocage(courant));
				courant = new ArrayList<>();
			}
			courant.add(observation);
			dernier = observation.horodatage();
		}

		if (!courant.isEmpty()) {
			blocages.add(new Blocage(courant));
		}
		return blocages;
	}
}