package fr.telecare.beneficiaires;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="tc_contacts")
public class Contact {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(name="beneficiary_id")
    public Long beneficiaryId;
    public String nom;
    public String lien;
    public String telephone;
    public String email;
    public Boolean confiance;

    @Column(unique=true) @com.fasterxml.jackson.annotation.JsonIgnore
    Long trustedOwnerId;

    @Version @com.fasterxml.jackson.annotation.JsonIgnore
    public Long version;
}
