package fr.miageconnect.backend.gravite.domain;

import java.time.Duration;

public record ParametresGravite(Duration ecartMax, int auteursSaturation, Duration dureeSaturation,
		int confirmationsSaturation) {

	public ParametresGravite {
		if (ecartMax == null || ecartMax.isZero() || ecartMax.isNegative()) {
			throw new IllegalArgumentException("L'écart maximal doit être strictement positif");
		}
		if (dureeSaturation == null || dureeSaturation.isZero() || dureeSaturation.isNegative()) {
			throw new IllegalArgumentException("La durée de saturation doit être strictement positive");
		}
		if (auteursSaturation <= 0 || confirmationsSaturation <= 0) {
			throw new IllegalArgumentException("Les seuils de saturation doivent être strictement positifs");
		}
	}

	public static ParametresGravite parDefaut() {
		return new ParametresGravite(Duration.ofHours(1), 6, Duration.ofHours(2), 5);
	}
}