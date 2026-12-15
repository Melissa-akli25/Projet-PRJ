
package fr.miageconnect.backend.entity;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class EspaceEquipementId implements Serializable {

    @Column(name = "espace_id")
    private Long espaceId;

    @Column(name = "equipement_id")
    private Long equipementId;

    public EspaceEquipementId() {
    }

    public EspaceEquipementId(Long espaceId, Long equipementId) {
        this.espaceId = espaceId;
        this.equipementId = equipementId;
    }

    public Long getEspaceId() { return espaceId; }
    public void setEspaceId(Long espaceId) { this.espaceId = espaceId; }

    public Long getEquipementId() { return equipementId; }
    public void setEquipementId(Long equipementId) {
        this.equipementId = equipementId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EspaceEquipementId)) return false;
        EspaceEquipementId that = (EspaceEquipementId) o;
        return Objects.equals(espaceId, that.espaceId)
                && Objects.equals(equipementId, that.equipementId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(espaceId, equipementId);
    }
}
