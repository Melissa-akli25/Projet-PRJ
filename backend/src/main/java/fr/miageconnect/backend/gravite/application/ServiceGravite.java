package fr.miageconnect.backend.gravite.application;

import fr.miageconnect.backend.gravite.domain.DetecteurBlocages;
import fr.miageconnect.backend.gravite.domain.EvaluateurGravite;
import fr.miageconnect.backend.gravite.domain.Observation;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

public class ServiceGravite {

	private final SignalementsUniversite source;
	private final DetecteurBlocages detecteur;
	private final EvaluateurGravite evaluateur;
	private final Clock horloge;

	public ServiceGravite(SignalementsUniversite source, DetecteurBlocages detecteur, EvaluateurGravite evaluateur,
			Clock horloge) {
		this.source = source;
		this.detecteur = detecteur;
		this.evaluateur = evaluateur;
		this.horloge = horloge;
	}

	public List<BlocageEvalue> evaluerUniversite(long universiteId) {
		if (!source.universiteExiste(universiteId)) {
			throw new UniversiteIntrouvableException(universiteId);
		}
		Instant maintenant = horloge.instant();
		List<Observation> observations = source.publiesPourUniversite(universiteId).stream()
				.map(s -> new Observation(s.auteurId(), s.publieLe(), s.confirmationsActives())).toList();
		return detecteur.regrouper(observations).stream()
				.map(b -> new BlocageEvalue(b, evaluateur.evaluer(b, b.totalConfirmations(), maintenant))).toList();
	}
}