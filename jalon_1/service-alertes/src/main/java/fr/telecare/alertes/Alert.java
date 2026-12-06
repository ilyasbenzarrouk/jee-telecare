package fr.telecare.alertes;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="tc_alerts")
public class Alert {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long beneficiaryId;
    @Column(name="protocol_id")
    public Long protocolId;
    public String type;
    public Integer gravite;
    public Instant dateDeclenchement;
    public String statut;
    public String compteRendu;
    @com.fasterxml.jackson.annotation.JsonIgnore
    public String emailConfiance;

    @Version @com.fasterxml.jackson.annotation.JsonIgnore
    public Long version;
}
