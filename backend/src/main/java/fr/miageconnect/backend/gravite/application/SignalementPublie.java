package fr.miageconnect.backend.gravite.application;

import java.time.Instant;

public record SignalementPublie(long auteurId, Instant publieLe, long confirmationsActives) {
}