package fr.telecare.beneficiaires;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="tc_beneficiaries")
public class Beneficiary {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String nom;
    public Integer age;
    public String adresse;
    public String pathologie;
    public String telephone;

    @Version @com.fasterxml.jackson.annotation.JsonIgnore
    public Long version;
}
