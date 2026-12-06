package fr.telecare.astreintes;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="tc_shifts")
public class Shift {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long assistantId;
    public Instant debut;
    public Instant fin;

    @Version @com.fasterxml.jackson.annotation.JsonIgnore
    public Long version;
}
