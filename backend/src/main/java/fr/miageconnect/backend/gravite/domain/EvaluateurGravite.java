package fr.miageconnect.backend.gravite.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class EvaluateurGravite {

	private static final double POIDS_AUTEURS = 35;
	private static final double POIDS_DUREE = 30;
	private static final double POIDS_CONFIRMATIONS = 20;
	private static final double POIDS_EN_COURS = 15;

	private final ParametresGravite parametres;

	public EvaluateurGravite(ParametresGravite parametres) {
		this.parametres = Objects.requireNonNull(parametres, "Les paramètres sont obligatoires");
	}

	public EvaluationGravite evaluer(Blocage blocage, long confirmations, Instant maintenant) {
		Objects.requireNonNull(blocage, "Le blocage est obligatoire");
		Objects.requireNonNull(maintenant, "La date courante est obligatoire");
		if (confirmations < 0) {
			throw new IllegalArgumentException("Le nombre de confirmations ne peut pas être négatif");
		}

		List<String> raisons = new ArrayList<>();
		double score = 0;

		long auteurs = blocage.nombreAuteursDistincts();
		score += POIDS_AUTEURS * proportion(auteurs, parametres.auteursSaturation());
		raisons.add(auteurs == 1 ? "1 personne a signalé ce blocage"
				: auteurs + " personnes différentes ont signalé ce blocage");

		Duration duree = blocage.duree();
		score += POIDS_DUREE * proportion(duree.toSeconds(), parametres.dureeSaturation().toSeconds());
		if (!duree.isZero()) {
			raisons.add("Blocage signalé depuis " + formater(duree));
		}

		if (confirmations > 0) {
			score += POIDS_CONFIRMATIONS * proportion(confirmations, parametres.confirmationsSaturation());
			raisons.add(confirmations + (confirmations == 1 ? " confirmation" : " confirmations"));
		}

		if (blocage.estEnCours(maintenant, parametres.ecartMax())) {
			score += POIDS_EN_COURS;
			raisons.add("Blocage toujours en cours");
		} else {
			raisons.add("Aucun signalement récent : le blocage semble terminé");
		}

		int scoreFinal = (int) Math.round(Math.min(100.0, score));
		return new EvaluationGravite(scoreFinal, NiveauGravite.depuisScore(scoreFinal), raisons);
	}

	private static double proportion(double valeur, double saturation) {
		return Math.min(1.0, valeur / saturation);
	}

	private static String formater(Duration duree) {
		return String.format("%d h %02d", duree.toHours(), duree.toMinutesPart());
	}
}