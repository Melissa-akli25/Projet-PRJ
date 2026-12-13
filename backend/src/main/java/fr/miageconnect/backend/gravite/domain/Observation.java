package fr.miageconnect.backend.gravite.domain;

import java.time.Instant;
import java.util.Objects;

public record Observation(long auteurId, Instant horodatage, long confirmations) {

	public Observation {
		Objects.requireNonNull(horodatage, "L'horodatage est obligatoire");
		if (confirmations < 0) {
			throw new IllegalArgumentException("Le nombre de confirmations ne peut pas être négatif");
		}
	}

	public Observation(long auteurId, Instant horodatage) {
		this(auteurId, horodatage, 0);
	}
}