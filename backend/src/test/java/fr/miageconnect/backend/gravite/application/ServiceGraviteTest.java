package fr.miageconnect.backend.gravite.application;

import fr.miageconnect.backend.gravite.domain.DetecteurBlocages;
import fr.miageconnect.backend.gravite.domain.EvaluateurGravite;
import fr.miageconnect.backend.gravite.domain.NiveauGravite;
import fr.miageconnect.backend.gravite.domain.ParametresGravite;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ServiceGraviteTest {

	private static final long UNIVERSITE_ID = 1L;
	private static final Instant HUIT_HEURES = Instant.parse("2026-12-14T08:00:00Z");

	private final SignalementsUniversite source = mock(SignalementsUniversite.class);

	private ServiceGravite serviceA(String maintenant) {
		Clock horloge = Clock.fixed(Instant.parse(maintenant), ZoneOffset.UTC);
		return new ServiceGravite(source, new DetecteurBlocages(Duration.ofHours(1)),
				new EvaluateurGravite(ParametresGravite.parDefaut()), horloge);
	}

	private SignalementPublie signalement(long auteurId, int minutesApres8h, long confirmations) {
		return new SignalementPublie(auteurId, HUIT_HEURES.plus(Duration.ofMinutes(minutesApres8h)), confirmations);
	}

	@Test
	void evalue_un_blocage_signale_par_quatre_personnes_pendant_une_heure() {
		when(source.universiteExiste(UNIVERSITE_ID)).thenReturn(true);
		when(source.publiesPourUniversite(UNIVERSITE_ID)).thenReturn(
				List.of(signalement(1, 0, 0), signalement(2, 15, 0), signalement(3, 30, 0), signalement(4, 60, 0)));

		List<BlocageEvalue> resultat = serviceA("2026-12-14T09:10:00Z").evaluerUniversite(UNIVERSITE_ID);

		assertEquals(1, resultat.size());
		assertEquals(53, resultat.get(0).evaluation().score());
		assertEquals(NiveauGravite.ELEVE, resultat.get(0).evaluation().niveau());
	}

	@Test
	void separe_deux_blocages_eloignes_dans_le_temps() {
		when(source.universiteExiste(UNIVERSITE_ID)).thenReturn(true);
		when(source.publiesPourUniversite(UNIVERSITE_ID))
				.thenReturn(List.of(signalement(1, 0, 0), signalement(2, 180, 0)));

		List<BlocageEvalue> resultat = serviceA("2026-12-14T11:30:00Z").evaluerUniversite(UNIVERSITE_ID);

		assertEquals(2, resultat.size());
	}

	@Test
	void additionne_les_confirmations_des_signalements_du_blocage() {
		when(source.universiteExiste(UNIVERSITE_ID)).thenReturn(true);
		when(source.publiesPourUniversite(UNIVERSITE_ID))
				.thenReturn(List.of(signalement(1, 0, 2), signalement(2, 10, 3)));

		List<BlocageEvalue> resultat = serviceA("2026-12-14T08:30:00Z").evaluerUniversite(UNIVERSITE_ID);

		assertEquals(5, resultat.get(0).blocage().totalConfirmations());
	}

	@Test
	void renvoie_une_liste_vide_sans_signalement() {
		when(source.universiteExiste(UNIVERSITE_ID)).thenReturn(true);
		when(source.publiesPourUniversite(UNIVERSITE_ID)).thenReturn(List.of());

		assertTrue(serviceA("2026-12-14T09:00:00Z").evaluerUniversite(UNIVERSITE_ID).isEmpty());
	}

	@Test
	void refuse_une_universite_inconnue_sans_lire_les_signalements() {
		when(source.universiteExiste(99L)).thenReturn(false);

		assertThrows(UniversiteIntrouvableException.class,
				() -> serviceA("2026-12-14T09:00:00Z").evaluerUniversite(99L));
		verify(source, never()).publiesPourUniversite(anyLong());
	}
}