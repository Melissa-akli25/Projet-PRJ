package fr.miageconnect.backend.dto;

import java.util.List;

import fr.miageconnect.backend.entity.EspaceTravail;

public class RechercheEspaceResultat {

    private EspaceTravail espace;
    private double distanceKm;
    private double score;
    private List<String> raisons;

    public RechercheEspaceResultat(
            EspaceTravail espace,
            double distanceKm,
            double score,
            List<String> raisons) {

        this.espace = espace;
        this.distanceKm = distanceKm;
        this.score = score;
        this.raisons = raisons;
    }

    public EspaceTravail getEspace() {
        return espace;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getScore() {
        return score;
    }

    public List<String> getRaisons() {
        return raisons;
    }
}