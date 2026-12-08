package fr.miageconnect.backend.dto;

import java.time.LocalTime;
import java.util.List;

public class RechercheEspaceRequest {

    private Double latitude;
    private Double longitude;

    private Double distanceMaxKm;

    private List<Long> equipementsRequis;

    private Integer jourSemaine;
    private LocalTime heureDebut;
    private LocalTime heureFin;

    private Integer niveauCalmeMin;

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getDistanceMaxKm() {
        return distanceMaxKm;
    }

    public void setDistanceMaxKm(Double distanceMaxKm) {
        this.distanceMaxKm = distanceMaxKm;
    }

    public List<Long> getEquipementsRequis() {
        return equipementsRequis;
    }

    public void setEquipementsRequis(List<Long> equipementsRequis) {
        this.equipementsRequis = equipementsRequis;
    }

    public Integer getJourSemaine() {
        return jourSemaine;
    }

    public void setJourSemaine(Integer jourSemaine) {
        this.jourSemaine = jourSemaine;
    }

    public LocalTime getHeureDebut() {
        return heureDebut;
    }

    public void setHeureDebut(LocalTime heureDebut) {
        this.heureDebut = heureDebut;
    }

    public LocalTime getHeureFin() {
        return heureFin;
    }

    public void setHeureFin(LocalTime heureFin) {
        this.heureFin = heureFin;
    }

    public Integer getNiveauCalmeMin() {
        return niveauCalmeMin;
    }

    public void setNiveauCalmeMin(Integer niveauCalmeMin) {
        this.niveauCalmeMin = niveauCalmeMin;
    }
}