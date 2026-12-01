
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
@Table(name = "espace_equipement")
public class EspaceEquipement {

    @EmbeddedId
    private EspaceEquipementId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("espaceId")
    @JoinColumn(name = "espace_id", nullable = false)
    private EspaceTravail espace;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("equipementId")
    @JoinColumn(name = "equipement_id", nullable = false)
    private Equipement equipement;

    @Column(nullable = false)
    private Integer quantite = 1;

    public EspaceEquipement() {
    }

    public EspaceEquipementId getId() { return id; }
    public void setId(EspaceEquipementId id) { this.id = id; }

    public EspaceTravail getEspace() { return espace; }
    public void setEspace(EspaceTravail espace) { this.espace = espace; }

    public Equipement getEquipement() { return equipement; }
    public void setEquipement(Equipement equipement) {
        this.equipement = equipement;
    }

    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) {
        this.quantite = quantite;
    }
}
