package fr.miageconnect.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "ressource_acces")
public class RessourceAcces {

    @EmbeddedId
    private RessourceAccesId id = new RessourceAccesId();

    @MapsId("ressourceId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ressource_id")
    private Ressource ressource;

    @MapsId("etudiantId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;

    @Column(name = "approuve_par_prof", nullable = false)
    private boolean approuveParProf;

    protected RessourceAcces() {
    }

    public RessourceAcces(Ressource ressource, Etudiant etudiant, boolean approuveParProf) {
        this.ressource = ressource;
        this.etudiant = etudiant;
        this.approuveParProf = approuveParProf;
    }

    public void approuver() {
        this.approuveParProf = true;
    }

    public RessourceAccesId getId() {
        return id;
    }

    public Ressource getRessource() {
        return ressource;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public boolean isApprouveParProf() {
        return approuveParProf;
    }
}
