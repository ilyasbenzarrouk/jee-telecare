package fr.telecare.alertes;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="tc_protocols")
public class Protocol {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String type;
    public String etapes;
    public Integer niveauPriorite;

    @Version @com.fasterxml.jackson.annotation.JsonIgnore
    public Long version;
}
