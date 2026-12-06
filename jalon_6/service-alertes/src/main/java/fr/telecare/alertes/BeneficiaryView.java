package fr.telecare.alertes;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
record BeneficiaryView(Long id, String nom, Integer age, String adresse, String pathologie, String telephone) {}
