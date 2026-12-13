package fr.miageconnect.backend.gravite.domain;

import java.time.Instant;
import java.util.Objects;

public record Observation(long auteurId, Instant horodatage) {

	public Observation {
		Objects.requireNonNull(horodatage, "L'horodatage est obligatoire");
	}
}