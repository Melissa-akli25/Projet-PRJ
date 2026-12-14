package fr.miageconnect.backend.gravite.application;

import fr.miageconnect.backend.gravite.domain.Blocage;
import fr.miageconnect.backend.gravite.domain.EvaluationGravite;

public record BlocageEvalue(Blocage blocage, EvaluationGravite evaluation) {
}