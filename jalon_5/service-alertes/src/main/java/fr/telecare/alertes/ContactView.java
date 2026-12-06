package fr.telecare.alertes;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
record ContactView(Long id, Long beneficiaryId, String nom, String lien, String telephone, String email, boolean confiance) {}
