package fr.miageconnect.backend.gravite.application;

import java.util.List;

public interface SignalementsUniversite {

	boolean universiteExiste(long universiteId);

	List<SignalementPublie> publiesPourUniversite(long universiteId);
}