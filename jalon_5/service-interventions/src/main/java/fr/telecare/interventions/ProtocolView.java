package fr.telecare.interventions;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
record ProtocolView(Long id, String type, String etapes, Integer niveauPriorite) {}
