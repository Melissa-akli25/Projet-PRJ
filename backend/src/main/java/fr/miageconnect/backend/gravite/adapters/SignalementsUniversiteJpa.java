package fr.miageconnect.backend.gravite.adapters;

import fr.miageconnect.backend.gravite.application.SignalementPublie;
import fr.miageconnect.backend.gravite.application.SignalementsUniversite;

import java.time.Clock;
import java.util.List;

public class SignalementsUniversiteJpa implements SignalementsUniversite {

	private final GraviteJpaRepository repository;
	private final Clock horloge;

	public SignalementsUniversiteJpa(GraviteJpaRepository repository, Clock horloge) {
		this.repository = repository;
		this.horloge = horloge;
	}

	@Override
	public boolean universiteExiste(long universiteId) {
		return repository.compterUniversites(universiteId) > 0;
	}

	@Override
	public List<SignalementPublie> publiesPourUniversite(long universiteId) {
		return repository.lignesPubliees(universiteId).stream()
				.map(ligne -> new SignalementPublie(ligne.auteurId(),
						ligne.datePublication().atZone(horloge.getZone()).toInstant(), ligne.confirmationsActives()))
				.toList();
	}
}