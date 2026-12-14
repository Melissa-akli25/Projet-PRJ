package fr.miageconnect.backend.gravite.adapters;

import fr.miageconnect.backend.gravite.application.ServiceGravite;
import fr.miageconnect.backend.gravite.application.SignalementsUniversite;
import fr.miageconnect.backend.gravite.domain.DetecteurBlocages;
import fr.miageconnect.backend.gravite.domain.EvaluateurGravite;
import fr.miageconnect.backend.gravite.domain.ParametresGravite;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class GraviteConfiguration {

	private final Clock horloge = Clock.systemDefaultZone();

	@Bean
	SignalementsUniversite signalementsUniversite(GraviteJpaRepository repository) {
		return new SignalementsUniversiteJpa(repository, horloge);
	}

	@Bean
	ServiceGravite serviceGravite(SignalementsUniversite source) {
		ParametresGravite parametres = ParametresGravite.parDefaut();
		return new ServiceGravite(source, new DetecteurBlocages(parametres.ecartMax()),
				new EvaluateurGravite(parametres), horloge);
	}
}