package fr.telecare.utilisateurs;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="tc_users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String nom;
    @Column(unique = true)
    public String email;
    public String role;
    public Boolean actif;

    @Version @com.fasterxml.jackson.annotation.JsonIgnore
    public Long version;
}
