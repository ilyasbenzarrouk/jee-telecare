package fr.telecare.interventions;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="tc_interventions")
public class Intervention {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(unique = true, nullable = false)
    public Long alertId;
    public Long assistantId;
    public Instant heureArrivee;
    public String compteRendu;
    public String statut;
    @com.fasterxml.jackson.annotation.JsonIgnore
    public boolean aSynchroniser;

    @Version @com.fasterxml.jackson.annotation.JsonIgnore
    public Long version;
}
