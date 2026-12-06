package fr.telecare.interventions;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
record UserView(Long id, String nom, String email, String role, boolean actif) {}
